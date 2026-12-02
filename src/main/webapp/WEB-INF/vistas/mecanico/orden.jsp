<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="titulo" value="Orden ${orden.folio}"/>
<c:set var="menu" value="mecanico"/>
<%@ include file="/WEB-INF/vistas/comun/encabezado.jspf" %>

<div class="encabezado-pagina">
    <div>
        <div class="migas"><a href="${ctx}/mecanico/inicio">Mi tablero</a> / ${orden.folio}</div>
        <h1>Orden ${orden.folio} <span class="insignia insignia-${orden.estado.claseCss}">${orden.estado.etiqueta}</span></h1>
        <p class="nota-solo-lectura">Vista de consulta: no puedes modificar los datos del cliente, del vehículo ni el check-in.</p>
    </div>
</div>

<section class="tarjeta destacado">
    <h2>Falla reportada por el cliente</h2>
    <p class="falla-reportada"><c:out value="${orden.fallaReportada}"/></p>
    <c:if test="${orden.enProceso}">
        <p class="texto-suave">La está atendiendo <c:out value="${orden.nombreMecanico}"/> desde el ${orden.fechaInicioTexto}.</p>
    </c:if>
</section>

<c:if test="${esSuya}">
    <section class="tarjeta destacado" id="terminar">
        <div class="tarjeta-titulo">
            <h2>Terminar orden</h2>
            <span class="texto-suave">Lo que escribas quedará en el historial del vehículo.</span>
        </div>
        <form method="post" action="${ctx}/mecanico/orden" class="formulario">
            <input type="hidden" name="folio" value="${orden.folio}">
            <label class="campo">Trabajo realizado <span class="obligatorio">*</span>
                <textarea name="trabajoRealizado" required minlength="10" maxlength="2000"
                          placeholder="Describe las reparaciones, las piezas cambiadas y tus recomendaciones.">${fn:escapeXml(trabajoEscrito)}</textarea>
            </label>
            <div class="acciones">
                <button class="boton boton-primario boton-grande" type="submit">Marcar como terminada</button>
            </div>
        </form>
    </section>
</c:if>

<c:if test="${orden.terminada}">
    <section class="tarjeta">
        <h3>Trabajo realizado</h3>
        <p class="texto-largo"><c:out value="${orden.trabajoRealizado}"/></p>
        <p class="texto-suave">Mecánico: <c:out value="${orden.nombreMecanico}"/> · Terminó: ${orden.fechaTerminoTexto}</p>
    </section>
</c:if>

<section class="tarjeta">
    <h3>Datos técnicos del vehículo</h3>
    <dl class="datos">
        <dt>Vehículo</dt><dd><c:out value="${orden.vehiculo.descripcion}"/></dd>
        <dt>Placas</dt><dd><span class="placas placas-chica"><c:out value="${orden.vehiculo.placas}"/></span></dd>
        <dt>Transmisión</dt><dd><c:out value="${orden.vehiculo.transmision}"/></dd>
        <dt>Motor</dt><dd><c:out value="${orden.vehiculo.tipoMotor}"/></dd>
        <dt>Color</dt><dd><c:out value="${orden.vehiculo.color}"/></dd>
        <dt>VIN</dt><dd class="mono">${orden.vehiculo.vin}</dd>
    </dl>
</section>

<%@ include file="/WEB-INF/vistas/comun/hoja-ingreso.jspf" %>

<section class="tarjeta">
    <div class="tarjeta-titulo">
        <h2>Historial de mantenimientos anteriores</h2>
        <span class="chip-estructura">Pila · debajo de esta orden</span>
    </div>
    <c:set var="marcarTope" value="${false}"/>
    <%@ include file="/WEB-INF/vistas/comun/historial.jspf" %>
</section>

<%@ include file="/WEB-INF/vistas/comun/pie.jspf" %>
