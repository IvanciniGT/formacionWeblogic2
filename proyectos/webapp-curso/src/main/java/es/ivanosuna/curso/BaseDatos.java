package es.ivanosuna.curso;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.Statement;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;

/** Busca el origen de datos por JNDI, como haria una aplicacion real: el nombre lo configura el administrador, no el codigo. */
@WebServlet("/bd")
public class BaseDatos extends HttpServlet {

    static final String JNDI_POR_DEFECTO = "jdbc/cursoDS";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String jndi = Pagina.parametro(req, "jndi", JNDI_POR_DEFECTO);
        PrintWriter out = Pagina.abrir(resp, "Base de datos");
        out.println("<form><label>Nombre JNDI <input name=\"jndi\" value=\"" + Pagina.escapar(jndi) + "\"></label> "
                + "<button>Probar</button></form>");
        long inicio = System.nanoTime();
        try {
            DataSource ds = buscar(jndi);
            long tras_buscar = System.nanoTime();
            try (Connection con = ds.getConnection()) {
                long tras_conectar = System.nanoTime();
                DatabaseMetaData meta = con.getMetaData();
                out.println("<p class=\"ok\">Conexion obtenida del pool en " + (tras_conectar - tras_buscar) / 1_000_000 + " ms.</p>");
                out.println("<table>");
                out.println("<tr><th>Base</th><td>" + Pagina.escapar(meta.getDatabaseProductVersion()) + "</td></tr>");
                out.println("<tr><th>Driver</th><td>" + Pagina.escapar(meta.getDriverName() + " " + meta.getDriverVersion()) + "</td></tr>");
                out.println("<tr><th>URL</th><td>" + Pagina.escapar(meta.getURL()) + "</td></tr>");
                out.println("<tr><th>Usuario</th><td>" + Pagina.escapar(meta.getUserName()) + "</td></tr>");
                try (Statement st = con.createStatement();
                     ResultSet rs = st.executeQuery("SELECT SYS_CONTEXT('USERENV','SID'), SYSTIMESTAMP FROM DUAL")) {
                    if (rs.next()) {
                        // El SID de la sesion de base de datos: si se repite entre recargas, el pool esta reutilizando la conexion.
                        out.println("<tr><th>SID de la sesion en la base</th><td>" + rs.getString(1) + "</td></tr>");
                        out.println("<tr><th>Hora de la base</th><td>" + rs.getString(2) + "</td></tr>");
                    }
                }
                out.println("</table>");
            }
        } catch (Exception e) {
            Pagina.error(out, e);
            out.println("<p>Comprueba que el origen de datos existe con ese nombre JNDI y que esta <b>destinado</b> "
                    + "(targeted) al servidor que ha contestado, " + Pagina.escapar(Pagina.servidor()) + ".</p>");
        }
        out.println("<p>Tiempo total: " + (System.nanoTime() - inicio) / 1_000_000 + " ms</p>");
        Pagina.cerrar(out);
    }

    static DataSource buscar(String jndi) throws NamingException {
        return (DataSource) new InitialContext().lookup(jndi);
    }
}
