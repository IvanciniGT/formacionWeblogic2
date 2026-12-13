package es.ivanosuna.curso;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import javax.sql.DataSource;

/**
 * Averias provocadas para el modulo de diagnostico. Cada una deja un rastro distinto en WebLogic:
 * hilo atascado (STUCK y el estado del servidor), fuga de conexiones (pool agotado y, si se activa, el
 * "inactive connection timeout" con su traza), memoria (heap y GC) y CPU.
 */
@WebServlet("/averias")
public class Averias extends HttpServlet {

    // static a proposito: es la "fuga". Sobrevive a las peticiones y solo se va al liberar o al reiniciar.
    private static final List<byte[]> RETENIDO = new ArrayList<>();
    private static final List<Connection> CONEXIONES_SIN_CERRAR = new ArrayList<>();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String tipo = Pagina.parametro(req, "tipo", "");
        if (tipo.equals("hilo")) {
            // Se responde DESPUES: el hilo queda ocupado y WebLogic lo marca STUCK pasado StuckThreadMaxTime (600 s por defecto).
            int segundos = Integer.parseInt(Pagina.parametro(req, "segundos", "660"));
            dormir(segundos);
        }
        PrintWriter out = Pagina.abrir(resp, "Averias provocadas");
        try {
            if (tipo.equals("hilo")) {
                out.println("<p class=\"ok\">El hilo ha vuelto tras dormir.</p>");
            } else if (tipo.equals("conexiones")) {
                fugaDeConexiones(req, out);
            } else if (tipo.equals("devolver")) {
                devolverConexiones(out);
            } else if (tipo.equals("memoria")) {
                retenerMemoria(req, out);
            } else if (tipo.equals("liberar")) {
                synchronized (RETENIDO) {
                    RETENIDO.clear();
                }
                out.println("<p class=\"ok\">Memoria retenida liberada; el GC la recogera.</p>");
            } else if (tipo.equals("cpu")) {
                quemarCpu(req, out);
            }
        } catch (Exception e) {
            Pagina.error(out, e);
        }
        long retenidoMb;
        synchronized (RETENIDO) {
            retenidoMb = RETENIDO.size();
        }
        int abiertas;
        synchronized (CONEXIONES_SIN_CERRAR) {
            abiertas = CONEXIONES_SIN_CERRAR.size();
        }
        out.println("<p>Retenido en este servidor: <b>" + retenidoMb + " MB</b> &middot; conexiones sin cerrar: <b>" + abiertas + "</b></p>");
        out.println("<ul>"
                + "<li><a href=\"averias?tipo=hilo&segundos=660\">Hilo atascado</a> (la pagina tarda 11 min en volver; abrela en otra pestana)</li>"
                + "<li><a href=\"averias?tipo=conexiones&n=5\">Fuga de conexiones</a> (5 conexiones del pool que nunca se devuelven) "
                + "&middot; <a href=\"averias?tipo=devolver\">devolverlas</a></li>"
                + "<li><a href=\"averias?tipo=memoria&mb=50\">Retener 50 MB</a> &middot; <a href=\"averias?tipo=liberar\">liberar</a></li>"
                + "<li><a href=\"averias?tipo=cpu&segundos=30\">CPU al 100 % en un nucleo durante 30 s</a></li>"
                + "</ul>");
        Pagina.cerrar(out);
    }

    private static void fugaDeConexiones(HttpServletRequest req, PrintWriter out) throws Exception {
        int n = Integer.parseInt(Pagina.parametro(req, "n", "5"));
        DataSource ds = BaseDatos.buscar(Pagina.parametro(req, "jndi", BaseDatos.JNDI_POR_DEFECTO));
        for (int i = 0; i < n; i++) {
            Connection c = ds.getConnection();
            synchronized (CONEXIONES_SIN_CERRAR) {
                CONEXIONES_SIN_CERRAR.add(c);
            }
        }
        out.println("<p class=\"ok\">" + n + " conexiones sacadas del pool y no devueltas.</p>");
    }

    private static void devolverConexiones(PrintWriter out) {
        int cerradas = 0;
        synchronized (CONEXIONES_SIN_CERRAR) {
            for (Connection c : CONEXIONES_SIN_CERRAR) {
                try {
                    c.close();
                    cerradas++;
                } catch (Exception e) {
                    // Si WebLogic ya la reclamo por inactividad, cerrarla falla: es justo lo que se queria ver.
                }
            }
            CONEXIONES_SIN_CERRAR.clear();
        }
        out.println("<p class=\"ok\">Devueltas al pool: " + cerradas + ".</p>");
    }

    private static void retenerMemoria(HttpServletRequest req, PrintWriter out) {
        int mb = Integer.parseInt(Pagina.parametro(req, "mb", "50"));
        synchronized (RETENIDO) {
            for (int i = 0; i < mb; i++) {
                RETENIDO.add(new byte[1024 * 1024]);
            }
        }
        out.println("<p class=\"ok\">Retenidos " + mb + " MB mas.</p>");
    }

    private static void quemarCpu(HttpServletRequest req, PrintWriter out) {
        int segundos = Integer.parseInt(Pagina.parametro(req, "segundos", "30"));
        long fin = System.nanoTime() + TimeUnit.SECONDS.toNanos(segundos);
        double x = 0;
        while (System.nanoTime() < fin) {
            x += Math.sqrt(x + 1);
        }
        out.println("<p class=\"ok\">CPU quemada " + segundos + " s (" + (long) x + ").</p>");
    }

    private static void dormir(int segundos) {
        try {
            Thread.sleep(TimeUnit.SECONDS.toMillis(segundos));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
