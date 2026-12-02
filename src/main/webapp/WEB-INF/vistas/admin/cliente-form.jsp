<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="titulo" value="${esEdicion ? 'Editar cliente' : 'Nuevo cliente'}"/>
<c:set var="menu" value="clientes"/>
<%@ include file="/WEB-INF/vistas/comun/encabezado.jspf" %>
<c:url var="urlCancelar" value="${esEdicion ? '/admin/clientes/ver' : '/admin/clientes'}">
    <c:if test="${esEdicion}"><c:param name="id" value="${cliente.id}"/></c:if>
</c:url>

<div class="encabezado-pagina">
    <div>
        <div class="migas"><a href="${ctx}/admin/clientes">Clientes</a> / ${esEdicion ? 'Editar' : 'Nuevo'}</div>
        <h1>${esEdicion ? 'Editar datos del cliente' : 'Registrar cliente nuevo'}</h1>
        <p class="subtitulo">
            <c:choose>
                <c:when test="${esEdicion}">ID del cliente: <strong class="mono"><c:out value="${cliente.id}"/></strong> (no cambia).</c:when>
                <c:otherwise>Al guardar, el sistema le asigna automáticamente un ID único (por ejemplo CLI-0005).</c:otherwise>
            </c:choose>
        </p>
    </div>
</div>

<form class="tarjeta formulario" method="post" action="${ctx}/admin/clientes/${esEdicion ? 'editar' : 'nuevo'}">
    <c:if test="${esEdicion}"><input type="hidden" name="id" value="${fn:escapeXml(cliente.id)}"></c:if>
    <div class="formulario-2">
        <label class="campo campo-completo">Nombre completo <span class="obligatorio">*</span>
            <input name="nombreCompleto" value="${fn:escapeXml(cliente.nombreCompleto)}" required maxlength="100"
                   placeholder="Nombre(s) y apellidos" autocomplete="off">
        </label>
        <label class="campo campo-completo">Dirección <span class="obligatorio">*</span>
            <input name="direccion" value="${fn:escapeXml(cliente.direccion)}" required maxlength="200"
                   placeholder="Calle, número, colonia y municipio" autocomplete="off">
        </label>
        <label class="campo">Código postal <span class="obligatorio">*</span>
            <input name="codigoPostal" value="${fn:escapeXml(cliente.codigoPostal)}" required maxlength="5"
                   inputmode="numeric" pattern="[0-9]{5}" placeholder="Ej. 62000" autocomplete="off">
            <span class="ayuda">5 dígitos.</span>
        </label>
        <label class="campo">Teléfono celular <span class="obligatorio">*</span>
            <input name="telefonoCelular" value="${fn:escapeXml(cliente.telefonoCelular)}" required maxlength="20"
                   inputmode="tel" placeholder="10 dígitos" autocomplete="off">
        </label>
        <label class="campo">Número de contacto para emergencias <span class="obligatorio">*</span>
            <input name="telefonoEmergencia" value="${fn:escapeXml(cliente.telefonoEmergencia)}" required maxlength="20"
                   inputmode="tel" placeholder="10 dígitos" autocomplete="off">
            <span class="ayuda">Teléfono secundario para localizar al cliente (distinto a su celular).</span>
        </label>
    </div>
    <div class="acciones">
        <button class="boton boton-primario" type="submit">${esEdicion ? 'Guardar cambios' : 'Registrar cliente'}</button>
        <a class="boton" href="${urlCancelar}">Cancelar</a>
    </div>
</form>

<%@ include file="/WEB-INF/vistas/comun/pie.jspf" %>
