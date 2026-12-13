package es.ivanosuna.curso;

import jakarta.jms.ConnectionFactory;
import jakarta.jms.JMSContext;
import jakarta.jms.JMSConsumer;
import jakarta.jms.Message;
import jakarta.jms.Queue;
import jakarta.jms.QueueBrowser;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Collections;
import javax.naming.InitialContext;

/** Envia, cuenta y consume mensajes. Con una cola distribuida se ve en que miembro cae cada mensaje. */
@WebServlet("/jms")
public class Mensajeria extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String fabrica = Pagina.parametro(req, "fabrica", "jms/cursoCF");
        String cola = Pagina.parametro(req, "cola", "jms/cursoCola");
        String accion = Pagina.parametro(req, "accion", "ver");
        PrintWriter out = Pagina.abrir(resp, "JMS");
        out.println("<form><label>Fabrica <input name=\"fabrica\" value=\"" + Pagina.escapar(fabrica) + "\"></label> "
                + "<label>Cola <input name=\"cola\" value=\"" + Pagina.escapar(cola) + "\"></label> "
                + "<button name=\"accion\" value=\"enviar\">Enviar 1</button> "
                + "<button name=\"accion\" value=\"enviar10\">Enviar 10</button> "
                + "<button name=\"accion\" value=\"recibir\">Recibir 1</button> "
                + "<button name=\"accion\" value=\"ver\">Ver pendientes</button></form>");
        try {
            InitialContext ctx = new InitialContext();
            ConnectionFactory cf = (ConnectionFactory) ctx.lookup(fabrica);
            Queue destino = (Queue) ctx.lookup(cola);
            try (JMSContext jms = cf.createContext()) {
                if (accion.equals("enviar")) {
                    enviar(jms, destino, 1, out);
                } else if (accion.equals("enviar10")) {
                    enviar(jms, destino, 10, out);
                } else if (accion.equals("recibir")) {
                    recibir(jms, destino, out);
                }
                try (QueueBrowser navegador = jms.createBrowser(destino)) {
                    int pendientes = Collections.list(navegador.getEnumeration()).size();
                    out.println("<p>Pendientes en <code>" + Pagina.escapar(destino.getQueueName()) + "</code> vistos desde "
                            + Pagina.escapar(Pagina.servidor()) + ": <b>" + pendientes + "</b></p>");
                }
            }
        } catch (Exception e) {
            Pagina.error(out, e);
        }
        Pagina.cerrar(out);
    }

    private static void enviar(JMSContext jms, Queue destino, int cuantos, PrintWriter out) {
        for (int i = 0; i < cuantos; i++) {
            jms.createProducer().send(destino, "Mensaje enviado desde " + Pagina.servidor() + " a las " + java.time.LocalTime.now());
        }
        out.println("<p class=\"ok\">Enviados " + cuantos + ".</p>");
    }

    private static void recibir(JMSContext jms, Queue destino, PrintWriter out) throws Exception {
        try (JMSConsumer consumidor = jms.createConsumer(destino)) {
            Message m = consumidor.receive(2000);
            out.println(m == null ? "<p>No habia ningun mensaje (esperado 2 s).</p>"
                    : "<p class=\"ok\">Recibido: " + Pagina.escapar(m.getBody(String.class)) + "</p>");
        }
    }
}
