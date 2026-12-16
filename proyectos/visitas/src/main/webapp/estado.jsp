<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/comun.jspf" %>
<%
    java.util.Map<String, String> datos = new java.util.LinkedHashMap<>();
    String error = null;
    datos.put("Servidor de WebLogic", servidor);
    datos.put("Nombre JNDI que pide la aplicación", JNDI);

    try {
        DataSource origen = origenDeDatos();
        // La clase delata quién da la conexión: no es el driver, es el pool de WebLogic.
        datos.put("Clase del origen de datos", origen.getClass().getName());
        long antes = System.nanoTime();
        try (Connection conexion = origen.getConnection()) {
            datos.put("Tiempo en obtener la conexión", ((System.nanoTime() - antes) / 1000) + " µs");
            DatabaseMetaData meta = conexion.getMetaData();
            datos.put("Base de datos", meta.getDatabaseProductName() + " " + meta.getDatabaseProductVersion());
            datos.put("Driver", meta.getDriverName() + " " + meta.getDriverVersion());
            datos.put("URL", meta.getURL());
            datos.put("Usuario", meta.getUserName());
            datos.put("Clase de la conexión", conexion.getClass().getName());
            try (Statement s = conexion.createStatement();
                 ResultSet r = s.executeQuery("SELECT pg_backend_pid(), count(*) FROM pg_stat_activity WHERE usename = current_user")) {
                r.next();
                // En PostgreSQL, como en Oracle, cada conexión es un proceso del servidor.
                datos.put("Proceso de PostgreSQL que atiende esta conexión", r.getString(1));
                datos.put("Conexiones abiertas ahora con este usuario", r.getString(2));
            }
        }
    } catch (Exception e) {
        application.log("No se puede usar el origen de datos " + JNDI, e);
        error = e.getClass().getName() + ": " + e.getMessage();
    }
%>
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <title>Visitas: estado de la conexión</title>
  <style>
    body { font-family: sans-serif; max-width: 46em; margin: 2em auto; padding: 0 1em; }
    table { border-collapse: collapse; width: 100%; }
    th, td { border-bottom: 1px solid #ccc; padding: .4em .6em; text-align: left; vertical-align: top; }
    .error { background: #fde8e8; border: 1px solid #c00; padding: 1em; }
  </style>
</head>
<body>
  <h1>Estado de la conexión</h1>
  <table>
<% for (java.util.Map.Entry<String, String> d : datos.entrySet()) { %>
    <tr><th><%= limpio(d.getKey()) %></th><td><%= limpio(d.getValue()) %></td></tr>
<% } %>
  </table>
<% if (error != null) { %>
  <div class="error"><p><code><%= limpio(error) %></code></p></div>
<% } %>
  <p><a href="<%= request.getContextPath() %>/">Volver al libro de visitas</a></p>
</body>
</html>
