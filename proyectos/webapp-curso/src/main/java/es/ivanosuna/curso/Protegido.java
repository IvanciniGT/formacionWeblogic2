package es.ivanosuna.curso;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;

/** La restriccion esta en web.xml y el rol se asigna al grupo en weblogic.xml: el codigo solo pregunta. */
@WebServlet("/protegido")
public class Protegido extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        PrintWriter out = Pagina.abrir(resp, "Zona protegida");
        out.println("<table>");
        out.println("<tr><th>Usuario</th><td>" + Pagina.escapar(req.getRemoteUser()) + "</td></tr>");
        out.println("<tr><th>Principal</th><td>" + Pagina.escapar(String.valueOf(req.getUserPrincipal())) + "</td></tr>");
        out.println("<tr><th>¿Rol administrador-curso?</th><td>" + req.isUserInRole("administrador-curso") + "</td></tr>");
        out.println("<tr><th>¿Rol consulta-curso?</th><td>" + req.isUserInRole("consulta-curso") + "</td></tr>");
        out.println("<tr><th>Autenticacion</th><td>" + Pagina.escapar(req.getAuthType()) + "</td></tr>");
        out.println("<tr><th>¿Conexion segura?</th><td>" + req.isSecure() + "</td></tr>");
        out.println("</table>");
        Pagina.cerrar(out);
    }
}
