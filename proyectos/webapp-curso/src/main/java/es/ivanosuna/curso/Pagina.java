package es.ivanosuna.curso;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Cabecera y pie comunes. Cada pagina dice QUE servidor la ha servido: es lo que se mira al probar el balanceo y el failover. */
final class Pagina {

    private Pagina() {
    }

    static String servidor() {
        // weblogic.Name lo pone WebLogic al arrancar cada servidor; fuera de WebLogic no existe.
        return System.getProperty("weblogic.Name", "(fuera de WebLogic)");
    }

    static String maquina() {
        try {
            return InetAddress.getLocalHost().getHostName();
        } catch (IOException e) {
            return "(desconocida)";
        }
    }

    static PrintWriter abrir(HttpServletResponse resp, String titulo) throws IOException {
        resp.setContentType("text/html;charset=UTF-8");
        // Sin cache: si el navegador o un proxy guardasen la pagina, el failover pareceria no haber ocurrido.
        resp.setHeader("Cache-Control", "no-store");
        PrintWriter out = resp.getWriter();
        out.println("<!DOCTYPE html><html lang=\"es\"><head><meta charset=\"utf-8\"><title>" + escapar(titulo) + "</title>");
        out.println("<style>body{font-family:sans-serif;margin:2em;max-width:60em}"
                + ".servidor{background:#1b3a5c;color:#fff;padding:.6em 1em;border-radius:4px}"
                + "table{border-collapse:collapse}td,th{border:1px solid #ccc;padding:.3em .6em;text-align:left}"
                + ".error{color:#a00}.ok{color:#070}nav a{margin-right:1em}</style></head><body>");
        out.println("<div class=\"servidor\">Servidor <b>" + escapar(servidor()) + "</b> &middot; maquina "
                + escapar(maquina()) + " &middot; " + LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_TIME) + "</div>");
        out.println("<nav><p><a href=\"index\">Inicio</a><a href=\"sesion\">Sesion</a><a href=\"bd\">Base de datos</a>"
                + "<a href=\"jms\">JMS</a><a href=\"protegido\">Protegido</a><a href=\"averias\">Averias</a></p></nav>");
        out.println("<h1>" + escapar(titulo) + "</h1>");
        return out;
    }

    static void cerrar(PrintWriter out) {
        out.println("</body></html>");
    }

    static void error(PrintWriter out, Throwable t) {
        out.println("<p class=\"error\"><b>" + escapar(t.getClass().getName()) + "</b>: " + escapar(String.valueOf(t.getMessage())) + "</p>");
        Throwable causa = t.getCause();
        while (causa != null) {
            out.println("<p class=\"error\">causado por <b>" + escapar(causa.getClass().getName()) + "</b>: "
                    + escapar(String.valueOf(causa.getMessage())) + "</p>");
            causa = causa.getCause();
        }
    }

    static String parametro(HttpServletRequest req, String nombre, String porDefecto) {
        String valor = req.getParameter(nombre);
        return valor == null || valor.trim().isEmpty() ? porDefecto : valor;
    }

    static String escapar(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
}
