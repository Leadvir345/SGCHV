<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="titulo" value="Expediente ${vehiculo.placas}"/>
<c:set var="menu" value="clientes"/>
<%@ include file="/WEB-INF/vistas/comun/encabezado.jspf" %>
<c:url var="urlCliente" value="/admin/clientes/ver"><c:param name="id" value="${dueno.id}"/></c:url>
<c:url var="urlCheckin" value="/admin/checkin"><c:param name="placas" value="${vehiculo.placas}"/></c:url>
<c:set var="ultima" value="${vehiculo.ultimaOrden}"/>

<div class="encabezado-pagina">
    <div>
        <div class="migas">
            <a href="${ctx}/admin/clientes">Clientes</a> / <a href="${urlCliente}">${dueno.id}</a> / <c:out value="${vehiculo.placas}"/>
        </div>
        <h1><c:out value="${vehiculo.descripcion}"/> <span class="placas"><c:out value="${vehiculo.placas}"/></span></h1>
        <p class="subtitulo">Expediente clínico del vehículo: datos técnicos e historial completo de servicios.</p>
    </div>
    <div class="acciones">
        <a class="boton" href="${urlCliente}">Ver propietario</a>
        <c:choose>
            <c:when test="${vehiculo.enTaller}">
                <span class="insignia insignia-${ultima.estado.claseCss}">En el taller con la orden ${ultima.folio}</span>
            </c:when>
            <c:otherwise>
                <a class="boton boton-primario" href="${urlCheckin}">Registrar ingreso (check-in)</a>
            </c:otherwise>
        </c:choose>
    </div>
</div>

<div class="rejilla-3">
    <section class="tarjeta">
        <h3>Datos técnicos</h3>
        <dl class="datos">
            <dt>Marca</dt><dd><c:out value="${vehiculo.marca}"/></dd>
            <dt>Modelo</dt><dd><c:out value="${vehiculo.modelo}"/></dd>
            <dt>Año</dt><dd>${vehiculo.anio}</dd>
            <dt>Transmisión</dt><dd><c:out value="${vehiculo.transmision}"/></dd>
            <dt>Motor</dt><dd><c:out value="${vehiculo.tipoMotor}"/></dd>
            <dt>Color</dt><dd><c:out value="${vehiculo.color}"/></dd>
            <dt>VIN</dt><dd class="mono">${vehiculo.vin}</dd>
        </dl>
    </section>

    <section class="tarjeta">
        <h3>Propietario</h3>
        <dl class="datos">
            <dt>ID</dt><dd><a class="mono" href="${urlCliente}">${dueno.id}</a></dd>
            <dt>Nombre</dt><dd><c:out value="${dueno.nombreCompleto}"/></dd>
            <dt>Celular</dt><dd>${dueno.telefonoCelularTexto}</dd>
            <dt>Emergencias</dt><dd>${dueno.telefonoEmergenciaTexto}</dd>
        </dl>
    </section>

    <section class="tarjeta">
        <div class="tarjeta-titulo">
            <h3>Resumen</h3>
            <span class="chip-estructura">verTope()</span>
        </div>
        <c:choose>
            <c:when test="${empty ultima}">
                <p class="vacio">Este vehículo todavía no tiene visitas registradas.</p>
            </c:when>
            <c:otherwise>
                <c:url var="urlUltima" value="/admin/ordenes/ver"><c:param name="folio" value="${ultima.folio}"/></c:url>
                <dl class="datos">
                    <dt>Visitas</dt><dd>${vehiculo.cantidadVisitas}</dd>
                    <dt>Última visita</dt><dd><a href="${urlUltima}">${ultima.folio}</a> · ${ultima.hojaIngreso.fechaIngresoTexto}</dd>
                    <dt>Último km</dt><dd>${ultima.hojaIngreso.kilometrajeTexto}</dd>
                    <dt>Estado</dt><dd><span class="insignia insignia-${ultima.estado.claseCss}">${ultima.estado.etiqueta}</span></dd>
                </dl>
            </c:otherwise>
        </c:choose>
    </section>
</div>

<section class="tarjeta">
    <div class="tarjeta-titulo">
        <h2>Historial de servicios (bitácora)</h2>
        <span class="chip-estructura">Pila · del tope al fondo</span>
    </div>
    <c:set var="marcarTope" value="${true}"/>
    <%@ include file="/WEB-INF/vistas/comun/historial.jspf" %>
</section>

<%@ include file="/WEB-INF/vistas/comun/pie.jspf" %>
