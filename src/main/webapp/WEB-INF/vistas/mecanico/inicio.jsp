<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="titulo" value="Mi tablero"/>
<c:set var="menu" value="mecanico"/>
<%@ include file="/WEB-INF/vistas/comun/encabezado.jspf" %>

<div class="encabezado-pagina">
    <div>
        <h1>Mi tablero</h1>
        <p class="subtitulo">Hola, <c:out value="${sessionScope.usuario.nombre}"/>. Aquí ves tu trabajo actual y la fila de espera.</p>
    </div>
</div>

<c:choose>
    <c:when test="${not empty ordenActual}">
        <c:url var="urlActual" value="/mecanico/orden"><c:param name="folio" value="${ordenActual.folio}"/></c:url>
        <section class="tarjeta destacado">
            <div class="tarjeta-titulo">
                <h2>Tu orden en proceso: ${ordenActual.folio}</h2>
                <span class="insignia insignia-proceso">En proceso</span>
            </div>
            <p><strong><c:out value="${ordenActual.vehiculo.descripcion}"/></strong> · <span class="placas placas-chica"><c:out value="${ordenActual.vehiculo.placas}"/></span></p>
            <p class="falla-reportada"><c:out value="${ordenActual.fallaReportada}"/></p>
            <p class="texto-suave">La tomaste el ${ordenActual.fechaInicioTexto}. Termínala para poder tomar la siguiente.</p>
            <a class="boton boton-primario boton-grande" href="${urlActual}">Ver detalle y terminar</a>
        </section>
    </c:when>
    <c:otherwise>
        <section class="tarjeta destacado">
            <div class="tarjeta-titulo">
                <h2>Siguiente en la fila</h2>
                <span class="chip-estructura">verFrente() de la cola</span>
            </div>
            <c:choose>
                <c:when test="${empty siguiente}">
                    <p class="vacio">No hay órdenes en espera por ahora.</p>
                </c:when>
                <c:otherwise>
                    <p><strong>${siguiente.folio}</strong> · <c:out value="${siguiente.vehiculo.descripcion}"/> · <span class="placas placas-chica"><c:out value="${siguiente.vehiculo.placas}"/></span></p>
                    <p class="falla-reportada"><c:out value="${siguiente.fallaReportada}"/></p>
                    <p class="texto-suave">Llegó el ${siguiente.hojaIngreso.fechaIngresoTexto}. Es la orden que lleva más tiempo esperando.</p>
                    <form method="post" action="${ctx}/mecanico/tomar">
                        <button class="boton boton-primario boton-grande" type="submit">Tomar siguiente orden</button>
                    </form>
                </c:otherwise>
            </c:choose>
        </section>
    </c:otherwise>
</c:choose>

<section class="tarjeta">
    <div class="tarjeta-titulo">
        <h2>Cola de espera (${fn:length(cola)})</h2>
        <span class="chip-estructura">Cola · FIFO</span>
    </div>
    <%@ include file="/WEB-INF/vistas/comun/cola.jspf" %>
</section>

<section class="tarjeta">
    <div class="tarjeta-titulo">
        <h2>Mis órdenes terminadas (${fn:length(terminadas)})</h2>
    </div>
    <c:choose>
        <c:when test="${empty terminadas}">
            <p class="vacio">Aún no has terminado órdenes.</p>
        </c:when>
        <c:otherwise>
            <div class="tabla-contenedor">
                <table class="tabla">
                    <thead><tr><th>Folio</th><th>Vehículo</th><th>Trabajo realizado</th><th>Terminó</th></tr></thead>
                    <tbody>
                    <c:forEach var="orden" items="${terminadas}">
                        <c:url var="urlOrden" value="/mecanico/orden"><c:param name="folio" value="${orden.folio}"/></c:url>
                        <tr>
                            <td class="mono"><a href="${urlOrden}">${orden.folio}</a></td>
                            <td><c:out value="${orden.vehiculo.descripcion}"/><br><span class="placas placas-chica"><c:out value="${orden.vehiculo.placas}"/></span></td>
                            <td><span class="recortar"><c:out value="${orden.trabajoRealizado}"/></span></td>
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
