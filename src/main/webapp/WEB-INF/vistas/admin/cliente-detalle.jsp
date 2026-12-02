<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="titulo" value="Cliente ${cliente.id}"/>
<c:set var="menu" value="clientes"/>
<%@ include file="/WEB-INF/vistas/comun/encabezado.jspf" %>
<c:url var="urlEditar" value="/admin/clientes/editar"><c:param name="id" value="${cliente.id}"/></c:url>
<c:url var="urlNuevoVehiculo" value="/admin/vehiculos/nuevo"><c:param name="cliente" value="${cliente.id}"/></c:url>

<div class="encabezado-pagina">
    <div>
        <div class="migas"><a href="${ctx}/admin/clientes">Clientes</a> / ${cliente.id}</div>
        <h1><c:out value="${cliente.nombreCompleto}"/></h1>
        <p class="subtitulo">Cliente desde el ${cliente.fechaRegistroTexto}.</p>
    </div>
    <div class="acciones">
        <a class="boton" href="${urlEditar}">Editar datos</a>
        <a class="boton boton-primario" href="${urlNuevoVehiculo}">+ Agregar vehículo</a>
    </div>
</div>

<div class="rejilla-ficha">
    <section class="tarjeta">
        <h2>Datos del cliente</h2>
        <p class="id-grande">${cliente.id}</p>
        <dl class="datos">
            <dt>Nombre</dt><dd><c:out value="${cliente.nombreCompleto}"/></dd>
            <dt>Dirección</dt><dd><c:out value="${cliente.direccion}"/></dd>
            <dt>Código postal</dt><dd><c:out value="${cliente.codigoPostal}"/></dd>
            <dt>Celular</dt><dd>${cliente.telefonoCelularTexto}</dd>
            <dt>Emergencias</dt><dd>${cliente.telefonoEmergenciaTexto}</dd>
        </dl>
    </section>

    <section class="tarjeta">
        <div class="tarjeta-titulo">
            <h2>Garaje virtual (${cliente.cantidadVehiculos})</h2>
            <span class="chip-estructura">Lista enlazada</span>
        </div>
        <c:choose>
            <c:when test="${empty vehiculos}">
                <p class="vacio">Este cliente todavía no tiene vehículos. Usa «Agregar vehículo».</p>
            </c:when>
            <c:otherwise>
                <div class="garaje">
                    <c:forEach var="vehiculo" items="${vehiculos}">
                        <c:url var="urlVehiculo" value="/admin/vehiculos/ver"><c:param name="placas" value="${vehiculo.placas}"/></c:url>
                        <c:url var="urlCheckin" value="/admin/checkin"><c:param name="placas" value="${vehiculo.placas}"/></c:url>
                        <article class="auto">
                            <span class="placas"><c:out value="${vehiculo.placas}"/></span>
                            <h3><c:out value="${vehiculo.descripcion}"/></h3>
                            <p class="texto-suave"><c:out value="${vehiculo.color}"/> · <c:out value="${vehiculo.transmision}"/></p>
                            <p class="texto-suave">
                                Visitas registradas: ${vehiculo.cantidadVisitas}
                                <c:if test="${vehiculo.enTaller}">
                                    · <span class="insignia insignia-${vehiculo.ultimaOrden.estado.claseCss}">En el taller (${vehiculo.ultimaOrden.folio})</span>
                                </c:if>
                            </p>
                            <div class="auto-acciones">
                                <a class="boton" href="${urlVehiculo}">Ver expediente</a>
                                <c:if test="${not vehiculo.enTaller}">
                                    <a class="boton boton-primario" href="${urlCheckin}">Registrar ingreso</a>
                                </c:if>
                            </div>
                        </article>
                    </c:forEach>
                </div>
            </c:otherwise>
        </c:choose>
    </section>
</div>

<%@ include file="/WEB-INF/vistas/comun/pie.jspf" %>
