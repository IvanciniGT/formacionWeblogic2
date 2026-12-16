<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/comun.jspf" %>
<%
    request.setCharacterEncoding("UTF-8");
    String error = null;
    java.util.List<String[]> filas = new java.util.ArrayList<>();
    int total = 0;

    try (Connection conexion = origenDeDatos().getConnection()) {

        // La tabla la crea la propia aplicación: así el laboratorio no depende
        // de que alguien haya lanzado antes un script en la base de datos.
        try (Statement s = conexion.createStatement()) {
            s.execute("CREATE TABLE IF NOT EXISTS visitas ("
                    + " id SERIAL PRIMARY KEY,"
                    + " nombre VARCHAR(80) NOT NULL,"
                    + " servidor VARCHAR(40) NOT NULL,"
                    + " momento TIMESTAMP NOT NULL DEFAULT now())");
        }

        String nombre = request.getParameter("nombre");
        if ("POST".equals(request.getMethod()) && nombre != null && !nombre.isBlank()) {
            // Sentencia preparada: es la que aprovecha la caché de sentencias del pool.
            try (PreparedStatement ps = conexion.prepareStatement(
                    "INSERT INTO visitas (nombre, servidor) VALUES (?, ?)")) {
                ps.setString(1, nombre.trim());
                ps.setString(2, servidor);
                ps.executeUpdate();
            }
            application.log("Visita registrada: «" + nombre.trim() + "» en " + servidor);
            // Redirigir tras el POST: si no, recargar la página repetiría la inserción.
            response.sendRedirect(request.getContextPath() + "/");
            return;
        }

        try (Statement s = conexion.createStatement()) {
            try (ResultSet r = s.executeQuery("SELECT count(*) FROM visitas")) {
                r.next();
                total = r.getInt(1);
            }
            try (ResultSet r = s.executeQuery(
                    "SELECT id, nombre, servidor, to_char(momento, 'DD/MM HH24:MI:SS') FROM visitas ORDER BY id DESC LIMIT 20")) {
                while (r.next()) {
                    filas.add(new String[] { r.getString(1), r.getString(2), r.getString(3), r.getString(4) });
                }
            }
        }
    } catch (Exception e) {
        // Con la excepción: así la traza completa queda en el log del servidor,
        // que es donde tiene que ir a mirar el administrador.
        application.log("No se puede usar el origen de datos " + JNDI, e);
        error = e.getClass().getName() + ": " + e.getMessage();
    }
%>
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <title>Visitas</title>
  <style>
    body { font-family: sans-serif; max-width: 46em; margin: 2em auto; padding: 0 1em; }
    table { border-collapse: collapse; width: 100%; }
    th, td { border-bottom: 1px solid #ccc; padding: .4em .6em; text-align: left; }
    .error { background: #fde8e8; border: 1px solid #c00; padding: 1em; }
    .pie { color: #666; margin-top: 2em; }
    input[type=text] { padding: .4em; width: 16em; }
    button { padding: .4em 1em; }
  </style>
</head>
<body>
  <h1>Libro de visitas</h1>
  <p>Te atiende el servidor <strong><%= limpio(servidor) %></strong>.</p>

<% if (error != null) { %>
  <div class="error">
    <p><strong>La aplicación está desplegada, pero no llega a la base de datos.</strong></p>
    <p><code><%= limpio(error) %></code></p>
    <p>Busca el origen de datos <code><%= JNDI %></code> en la consola y mira el log del servidor <%= limpio(servidor) %>.</p>
  </div>
<% } else { %>
  <form method="post" action="<%= request.getContextPath() %>/">
    <input type="text" name="nombre" maxlength="80" placeholder="Tu nombre" required>
    <button type="submit">Firmar</button>
  </form>

  <h2>Últimas firmas (<%= total %> en total)</h2>
  <table>
    <tr><th>#</th><th>Nombre</th><th>Servidor</th><th>Momento</th></tr>
<%   for (String[] f : filas) { %>
    <tr><td><%= f[0] %></td><td><%= limpio(f[1]) %></td><td><%= limpio(f[2]) %></td><td><%= f[3] %></td></tr>
<%   } %>
  </table>
<% } %>

  <p class="pie"><a href="<%= request.getContextPath() %>/estado.jsp">Estado de la conexión</a></p>
</body>
</html>
