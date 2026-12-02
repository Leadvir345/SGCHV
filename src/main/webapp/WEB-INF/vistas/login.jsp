<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Iniciar sesión · SGCHV</title>
    <link rel="stylesheet" href="${ctx}/css/estilos.css">
</head>
<body class="pagina-login">
<main class="login">
    <section class="login-presentacion">
        <span class="marca-logo grande">SG</span>
        <h1>SGCHV</h1>
        <p>Sistema de Gestión y Control de Historial Vehicular</p>
        <ul>
            <li>Expediente de cada cliente con su garaje virtual.</li>
            <li>Hoja de ingreso (check-in) en cada visita.</li>
            <li>Fila de órdenes de trabajo para los mecánicos.</li>
            <li>Historial completo de servicios por vehículo.</li>
        </ul>
    </section>

    <section class="login-tarjeta">
        <h2>Iniciar sesión</h2>
        <p class="texto-suave">Entra con tu usuario del taller.</p>

        <c:if test="${param.salio eq '1'}">
            <div class="alerta alerta-exito" role="status">Cerraste sesión correctamente.</div>
        </c:if>
        <c:if test="${not empty error}">
            <div class="alerta alerta-error" role="alert"><c:out value="${error}"/></div>
        </c:if>

        <form method="post" action="${ctx}/login" class="formulario">
            <label class="campo">Usuario
                <input name="usuario" value="${fn:escapeXml(usuarioEscrito)}" required autofocus autocomplete="username">
            </label>
            <label class="campo">Contraseña
                <input type="password" name="contrasena" required autocomplete="current-password">
            </label>
            <button class="boton boton-primario boton-grande boton-bloque" type="submit">Entrar</button>
        </form>

        <details class="usuarios-prueba">
            <summary>Usuarios de prueba (MVP)</summary>
            <table class="tabla">
                <thead><tr><th>Usuario</th><th>Contraseña</th><th>Perfil</th></tr></thead>
                <tbody>
                <c:forEach var="demo" items="${usuariosDemo}">
                    <tr>
                        <td class="mono">${demo.usuario}</td>
                        <td class="mono">${demo.contrasena}</td>
                        <td>${demo.puesto}</td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </details>
    </section>
</main>
</body>
</html>
