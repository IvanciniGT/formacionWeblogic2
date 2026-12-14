package es.ivanosuna.curso;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.lang.management.ManagementFactory;
import java.lang.management.MemoryUsage;

// La portada es /index y entra como fichero de bienvenida (web.xml): con el patron "" WebLogic servia
// /curso pero daba 404 en /curso/, y desde /curso los enlaces relativos del menu apuntaban fuera de la aplicacion.
@WebServlet("/index")
public class Inicio extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        PrintWriter out = Pagina.abrir(resp, "Webapp del curso de WebLogic");
        MemoryUsage heap = ManagementFactory.getMemoryMXBean().getHeapMemoryUsage();
        out.println("<table>");
        fila(out, "Servidor (weblogic.Name)", Pagina.servidor());
        fila(out, "Maquina", Pagina.maquina());
        fila(out, "Java", System.getProperty("java.vendor") + " " + System.getProperty("java.version"));
        fila(out, "Heap usado / maximo", (heap.getUsed() >> 20) + " MB / " + (heap.getMax() >> 20) + " MB");
        fila(out, "Hilos vivos", String.valueOf(ManagementFactory.getThreadMXBean().getThreadCount()));
        fila(out, "Contexto", req.getContextPath());
        fila(out, "Version de la webapp", Inicio.class.getPackage().getImplementationVersion() == null
                ? "1.0" : Inicio.class.getPackage().getImplementationVersion());
        out.println("</table>");
        out.println("<ul><li><b>Sesion</b>: contador en sesion, para ver la replicacion y el failover.</li>"
                + "<li><b>Base de datos</b>: consulta por el origen de datos <code>jdbc/cursoDS</code>.</li>"
                + "<li><b>JMS</b>: envia y recibe por <code>jms/cursoCF</code> y <code>jms/cursoCola</code>.</li>"
                + "<li><b>Protegido</b>: solo para el rol <code>administrador-curso</code> (grupo <code>CursoAdmins</code>).</li>"
                + "<li><b>Averias</b>: hilo atascado, fuga de conexiones, memoria y CPU, para diagnosticar.</li></ul>");
        Pagina.cerrar(out);
    }

    private static void fila(PrintWriter out, String clave, String valor) {
        out.println("<tr><th>" + Pagina.escapar(clave) + "</th><td>" + Pagina.escapar(valor) + "</td></tr>");
    }
}
