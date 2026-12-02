<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="titulo" value="Clientes"/>
<c:set var="menu" value="clientes"/>
<%@ include file="/WEB-INF/vistas/comun/encabezado.jspf" %>

<div class="encabezado-pagina">
    <div>
        <h1>Clientes</h1>
        <p class="subtitulo">Cartera de clientes del taller.</p>
    </div>
    <div class="acciones">
        <a class="boton boton-primario" href="${ctx}/admin/clientes/nuevo">+ Nuevo cliente</a>
    </div>
</div>

<section class="tarjeta">
    <div class="tarjeta-titulo">
        <h2>Lista de clientes (${fn:length(clientes)})</h2>
        <span class="chip-estructura">Lista enlazada · Merge Sort (A-Z)</span>
    </div>
    <form class="filtro" method="get" action="${ctx}/admin/clientes" role="search">
        <input type="search" name="q" value="${fn:escapeXml(q)}" placeholder="Filtrar por nombre, ID o celular" aria-label="Filtrar clientes">
        <button class="boton" type="submit">Filtrar</button>
        <c:if test="${not empty q}"><a class="boton" href="${ctx}/admin/clientes">Quitar filtro</a></c:if>
    </form>

    <c:choose>
        <c:when test="${empty clientes and not empty q}">
            <p class="vacio">No encontramos clientes, vehículos ni órdenes con «<c:out value="${q}"/>».</p>
        </c:when>
        <c:when test="${empty clientes}">
            <p class="vacio">Aún no hay clientes registrados.</p>
        </c:when>
        <c:otherwise>
            <div class="tabla-contenedor">
                <table class="tabla">
                    <thead>
                    <tr><th>ID</th><th>Nombre completo</th><th>Celular</th><th class="num">Vehículos</th><th>Cliente desde</th><th></th></tr>
                    </thead>
                    <tbody>
                    <c:forEach var="cliente" items="${clientes}">
                        <c:url var="urlCliente" value="/admin/clientes/ver"><c:param name="id" value="${cliente.id}"/></c:url>
                        <tr>
                            <td class="mono"><a href="${urlCliente}">${cliente.id}</a></td>
                            <td><c:out value="${cliente.nombreCompleto}"/></td>
                            <td>${cliente.telefonoCelularTexto}</td>
                            <td class="num">${cliente.cantidadVehiculos}</td>
                            <td>${cliente.fechaRegistroTexto}</td>
                            <td><a class="boton" href="${urlCliente}">Ver expediente</a></td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</section>

<%@ include file="/WEB-INF/vistas/comun/pie.jspf" %>
