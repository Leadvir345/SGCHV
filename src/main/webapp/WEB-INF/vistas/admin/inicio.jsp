<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="titulo" value="Inicio"/>
<c:set var="menu" value="inicio"/>
<%@ include file="/WEB-INF/vistas/comun/encabezado.jspf" %>

<div class="encabezado-pagina">
    <div>
        <h1>Panel de recepción</h1>
        <p class="subtitulo">Así está el taller en este momento.</p>
    </div>
    <div class="acciones">
        <a class="boton" href="${ctx}/admin/ordenes">Ver órdenes</a>
        <a class="boton boton-primario" href="${ctx}/admin/clientes/nuevo">+ Nuevo cliente</a>
    </div>
</div>

<section class="kpis" aria-label="Indicadores del taller">
    <div class="kpi"><span class="kpi-valor">${totalClientes}</span><span class="kpi-etiqueta">Clientes registrados</span></div>
    <div class="kpi"><span class="kpi-valor">${totalVehiculos}</span><span class="kpi-etiqueta">Vehículos registrados</span></div>
    <div class="kpi kpi-acento"><span class="kpi-valor">${fn:length(cola)}</span><span class="kpi-etiqueta">En cola de espera</span></div>
    <div class="kpi"><span class="kpi-valor">${fn:length(enProceso)}</span><span class="kpi-etiqueta">En proceso</span></div>
    <div class="kpi"><span class="kpi-valor">${totalTerminadas}</span><span class="kpi-etiqueta">Órdenes terminadas</span></div>
</section>

<section class="tarjeta">
    <div class="tarjeta-titulo">
        <h2>Consultar expediente</h2>
        <span class="chip-estructura">Búsqueda binaria (ID) y lineal</span>
    </div>
    <form class="buscador-grande" action="${ctx}/admin/buscar" method="get" role="search">
        <input type="search" name="q" required aria-label="Buscar expediente"
               placeholder="ID de cliente (CLI-0001 o solo 1), placas (PRM-123-A) o folio (OT-0007)">
        <button class="boton boton-azul" type="submit">Buscar</button>
    </form>
</section>

<section class="tarjeta">
    <div class="tarjeta-titulo">
        <h2>Cola de espera del taller</h2>
        <span class="chip-estructura">Cola · FIFO</span>
    </div>
    <%@ include file="/WEB-INF/vistas/comun/cola.jspf" %>
</section>

<div class="rejilla-2">
    <section class="tarjeta">
        <div class="tarjeta-titulo"><h2>En proceso</h2></div>
        <c:choose>
            <c:when test="${empty enProceso}">
                <p class="vacio">Ningún mecánico está trabajando una orden en este momento.</p>
            </c:when>
            <c:otherwise>
                <div class="tabla-contenedor">
                    <table class="tabla">
                        <thead><tr><th>Folio</th><th>Vehículo</th><th>Mecánico</th><th>Desde</th></tr></thead>
                        <tbody>
                        <c:forEach var="orden" items="${enProceso}">
                            <c:url var="urlOrden" value="/admin/ordenes/ver"><c:param name="folio" value="${orden.folio}"/></c:url>
                            <tr>
                                <td class="mono"><a href="${urlOrden}">${orden.folio}</a></td>
                                <td><c:out value="${orden.vehiculo.descripcion}"/></td>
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
            <h2>Últimos ingresos</h2>
            <span class="chip-estructura">Pila auxiliar</span>
        </div>
        <c:choose>
            <c:when test="${empty ultimasOrdenes}">
                <p class="vacio">Aún no hay órdenes registradas.</p>
            </c:when>
            <c:otherwise>
                <div class="tabla-contenedor">
                    <table class="tabla">
                        <thead><tr><th>Folio</th><th>Vehículo</th><th>Ingreso</th><th>Estado</th></tr></thead>
                        <tbody>
                        <c:forEach var="orden" items="${ultimasOrdenes}">
                            <c:url var="urlOrden" value="/admin/ordenes/ver"><c:param name="folio" value="${orden.folio}"/></c:url>
                            <tr>
                                <td class="mono"><a href="${urlOrden}">${orden.folio}</a></td>
                                <td><c:out value="${orden.vehiculo.descripcion}"/></td>
                                <td>${orden.hojaIngreso.fechaIngresoTexto}</td>
                                <td><span class="insignia insignia-${orden.estado.claseCss}">${orden.estado.etiqueta}</span></td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
    </section>
</div>

<%@ include file="/WEB-INF/vistas/comun/pie.jspf" %>
