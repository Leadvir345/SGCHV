<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="titulo" value="Orden ${orden.folio}"/>
<c:set var="menu" value="ordenes"/>
<%@ include file="/WEB-INF/vistas/comun/encabezado.jspf" %>
<c:url var="urlVehiculo" value="/admin/vehiculos/ver"><c:param name="placas" value="${orden.vehiculo.placas}"/></c:url>
<c:url var="urlCliente" value="/admin/clientes/ver"><c:param name="id" value="${dueno.id}"/></c:url>

<div class="solo-impresion">
    <p><strong>SGCHV · Hoja de ingreso y orden de trabajo ${orden.folio}</strong></p>
</div>

<div class="encabezado-pagina">
    <div>
        <div class="migas"><a href="${ctx}/admin/ordenes">Órdenes</a> / ${orden.folio}</div>
        <h1>Orden de trabajo ${orden.folio} <span class="insignia insignia-${orden.estado.claseCss}">${orden.estado.etiqueta}</span></h1>
        <p class="subtitulo">
            <c:choose>
                <c:when test="${orden.pendiente}">En la cola de espera: posición ${posicionEnCola} de ${tamanioCola}.</c:when>
                <c:when test="${orden.enProceso}">La está atendiendo <c:out value="${orden.nombreMecanico}"/> desde el ${orden.fechaInicioTexto}.</c:when>
                <c:otherwise>Terminada el ${orden.fechaTerminoTexto} por <c:out value="${orden.nombreMecanico}"/>.</c:otherwise>
            </c:choose>
        </p>
    </div>
    <div class="acciones">
        <button class="boton" type="button" onclick="window.print()">Imprimir hoja</button>
        <a class="boton boton-azul" href="${urlVehiculo}">Expediente del vehículo</a>
    </div>
</div>

<div class="rejilla-2">
    <section class="tarjeta">
        <h3>Cliente</h3>
        <dl class="datos">
            <dt>ID</dt><dd><a class="mono" href="${urlCliente}">${dueno.id}</a></dd>
            <dt>Nombre</dt><dd><c:out value="${dueno.nombreCompleto}"/></dd>
            <dt>Celular</dt><dd>${dueno.telefonoCelularTexto}</dd>
            <dt>Emergencias</dt><dd>${dueno.telefonoEmergenciaTexto}</dd>
        </dl>
    </section>
    <section class="tarjeta">
        <h3>Vehículo</h3>
        <dl class="datos">
            <dt>Vehículo</dt><dd><c:out value="${orden.vehiculo.descripcion}"/></dd>
            <dt>Placas</dt><dd><span class="placas placas-chica"><c:out value="${orden.vehiculo.placas}"/></span></dd>
            <dt>VIN</dt><dd class="mono">${orden.vehiculo.vin}</dd>
            <dt>Color</dt><dd><c:out value="${orden.vehiculo.color}"/></dd>
            <dt>Transmisión</dt><dd><c:out value="${orden.vehiculo.transmision}"/></dd>
            <dt>Motor</dt><dd><c:out value="${orden.vehiculo.tipoMotor}"/></dd>
        </dl>
    </section>
</div>

<section class="tarjeta">
    <h3>Falla reportada por el cliente</h3>
    <p class="falla-reportada"><c:out value="${orden.fallaReportada}"/></p>
</section>

<%@ include file="/WEB-INF/vistas/comun/hoja-ingreso.jspf" %>

<section class="tarjeta">
    <h3>Trabajo realizado</h3>
    <c:choose>
        <c:when test="${orden.terminada}">
            <p class="texto-largo"><c:out value="${orden.trabajoRealizado}"/></p>
            <p class="texto-suave">Mecánico: <c:out value="${orden.nombreMecanico}"/> · Inicio: ${orden.fechaInicioTexto} · Término: ${orden.fechaTerminoTexto}</p>
        </c:when>
        <c:otherwise>
            <p class="vacio">Pendiente: lo escribe el mecánico cuando termina la orden.</p>
        </c:otherwise>
    </c:choose>
</section>

<div class="solo-impresion">
    <div class="firmas">
        <div class="firma">Firma del cliente<br>Estoy de acuerdo con el estado de ingreso descrito</div>
        <div class="firma">Recibió: <c:out value="${orden.hojaIngreso.registradoPor}"/></div>
    </div>
</div>

<%@ include file="/WEB-INF/vistas/comun/pie.jspf" %>
