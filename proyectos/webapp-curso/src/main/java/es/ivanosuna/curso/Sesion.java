package es.ivanosuna.curso;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Date;
import java.util.List;

/**
 * El contador sigue contando si el servidor que lo tenia se cae: esa es la prueba de que la sesion se replico.
 * Si vuelve a 1 tras parar un servidor, la sesion se perdio.
 */
@WebServlet("/sesion")
public class Sesion extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (req.getParameter("cerrar") != null) {
            HttpSession vieja = req.getSession(false);
            if (vieja != null) {
                vieja.invalidate();
            }
            resp.sendRedirect("sesion");
            return;
        }
        HttpSession sesion = req.getSession(true);
        Contador contador = (Contador) sesion.getAttribute("contador");
        if (contador == null) {
            contador = new Contador();
        }
        contador.sumar(Pagina.servidor());
        // setAttribute en cada visita, no solo la primera: WebLogic replica cuando se llama a setAttribute,
        // y modificar el objeto sin volver a ponerlo dejaria la copia del secundario con el valor viejo.
        sesion.setAttribute("contador", contador);

        PrintWriter out = Pagina.abrir(resp, "Sesion replicada");
        out.println("<p style=\"font-size:3em;margin:.2em 0\">" + contador.getVisitas() + "</p>");
        out.println("<table>");
        out.println("<tr><th>Id de sesion</th><td><code>" + Pagina.escapar(sesion.getId()) + "</code></td></tr>");
        out.println("<tr><th>Creada</th><td>" + new Date(sesion.getCreationTime()) + "</td></tr>");
        out.println("<tr><th>Caduca tras</th><td>" + sesion.getMaxInactiveInterval() + " s sin uso</td></tr>");
        out.println("</table>");
        out.println("<p>El id de sesion de WebLogic lleva detras, separados por <code>!</code>, los identificadores "
                + "del servidor primario y del secundario: es lo que usa el proxy para saber adonde mandar la peticion.</p>");
        List<String> servidores = contador.getServidores();
        out.println("<h2>Ultimas visitas</h2><ol>");
        for (int i = Math.max(0, servidores.size() - 15); i < servidores.size(); i++) {
            out.println("<li>" + Pagina.escapar(servidores.get(i)) + "</li>");
        }
        out.println("</ol><p><a href=\"sesion\">Recargar</a> &middot; <a href=\"sesion?cerrar=1\">Cerrar la sesion</a></p>");
        Pagina.cerrar(out);
    }
}
