<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="codigo" value="${pageContext.errorData.statusCode}"/>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Error ${codigo} · SGCHV</title>
    <link rel="stylesheet" href="${ctx}/css/estilos.css">
</head>
<body>
<main class="contenido pagina-error">
    <div class="tarjeta">
        <p class="codigo-error">${codigo}</p>
        <c:choose>
            <c:when test="${codigo eq 403}">
                <h1>No tienes permiso para ver esto</h1>
                <p class="texto-suave"><c:out value="${requestScope['jakarta.servlet.error.message']}"/></p>
            </c:when>
            <c:when test="${codigo eq 404}">
                <h1>No encontramos lo que buscas</h1>
                <p class="texto-suave"><c:out value="${requestScope['jakarta.servlet.error.message']}"/></p>
            </c:when>
            <c:otherwise>
                <h1>Ocurrió un error inesperado</h1>
                <p class="texto-suave">Intenta de nuevo. Si el problema sigue, revisa la consola de Tomcat.</p>
            </c:otherwise>
        </c:choose>
        <a class="boton boton-primario" href="${ctx}/">Volver al inicio</a>
    </div>
</main>
</body>
</html>
