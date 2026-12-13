package es.ivanosuna.curso;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/** Para las sondas del balanceador: texto corto, sin sesion, para no crear una sesion por cada comprobacion. */
@WebServlet("/salud")
public class Salud extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("text/plain;charset=UTF-8");
        resp.getWriter().println("ok " + Pagina.servidor());
    }
}
