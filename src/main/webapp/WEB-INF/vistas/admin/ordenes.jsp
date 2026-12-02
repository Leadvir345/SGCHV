<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="titulo" value="Órdenes de trabajo"/>
<c:set var="menu" value="ordenes"/>
<%@ include file="/WEB-INF/vistas/comun/encabezado.jspf" %>

<div class="encabezado-pagina">
    <div>
        <h1>Órdenes de trabajo</h1>
        <p class="subtitulo">Los mecánicos atienden las órdenes en el mismo orden en que llegaron los autos.</p>
    </div>
</div>

<section class="tarjeta">
    <div class="tarjeta-titulo">
        <h2>Cola de espera (${fn:length(cola)})</h2>
        <span class="chip-estructura">Cola · FIFO</span>
    </div>
    <%@ include file="/WEB-INF/vistas/comun/cola.jspf" %>
</section>

<section class="tarjeta">
    <div class="tarjeta-titulo">
        <h2>En proceso (${fn:length(enProceso)})</h2>
    </div>
    <c:choose>
        <c:when test="${empty enProceso}">
            <p class="vacio">Ningún mecánico está trabajando una orden en este momento.</p>
        </c:when>
        <c:otherwise>
            <div class="tabla-contenedor">
                <table class="tabla">
                    <thead><tr><th>Folio</th><th>Vehículo</th><th>Placas</th><th>Falla reportada</th><th>Mecánico</th><th>La tomó</th></tr></thead>
                    <tbody>
                    <c:forEach var="orden" items="${enProceso}">
                        <c:url var="urlOrden" value="/admin/ordenes/ver"><c:param name="folio" value="${orden.folio}"/></c:url>
                        <tr>
                            <td class="mono"><a href="${urlOrden}">${orden.folio}</a></td>
                            <td><c:out value="${orden.vehiculo.descripcion}"/></td>
                            <td><span class="placas placas-chica"><c:out value="${orden.vehiculo.placas}"/></span></td>
                            <td><span class="recortar"><c:out value="${orden.fallaReportada}"/></span></td>
                            <td><c:out value="${orden.nombreMecanico}"/></td>
                            <td>${orden.fechaInicioTexto}</td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</section>

<section class="tarjeta">
    <div class="tarjeta-titulo">
        <h2>Terminadas (${fn:length(terminadas)})</h2>
        <span class="chip-estructura">Pila auxiliar · más recientes primero</span>
    </div>
    <c:choose>
        <c:when test="${empty terminadas}">
            <p class="vacio">Todavía no hay órdenes terminadas.</p>
        </c:when>
        <c:otherwise>
            <div class="tabla-contenedor">
                <table class="tabla">
                    <thead><tr><th>Folio</th><th>Vehículo</th><th>Trabajo realizado</th><th>Mecánico</th><th>Terminó</th></tr></thead>
                    <tbody>
                    <c:forEach var="orden" items="${terminadas}">
                        <c:url var="urlOrden" value="/admin/ordenes/ver"><c:param name="folio" value="${orden.folio}"/></c:url>
                        <tr>
                            <td class="mono"><a href="${urlOrden}">${orden.folio}</a></td>
                            <td><c:out value="${orden.vehiculo.descripcion}"/><br><span class="placas placas-chica"><c:out value="${orden.vehiculo.placas}"/></span></td>
                            <td><span class="recortar"><c:out value="${orden.trabajoRealizado}"/></span></td>
                            <td><c:out value="${orden.nombreMecanico}"/></td>
                            <td>${orden.fechaTerminoTexto}</td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</section>

<%@ include file="/WEB-INF/vistas/comun/pie.jspf" %>
