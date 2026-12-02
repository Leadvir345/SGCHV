<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="titulo" value="Check-in ${vehiculo.placas}"/>
<c:set var="menu" value="clientes"/>
<%@ include file="/WEB-INF/vistas/comun/encabezado.jspf" %>
<c:url var="urlVehiculo" value="/admin/vehiculos/ver"><c:param name="placas" value="${vehiculo.placas}"/></c:url>
<c:url var="urlCliente" value="/admin/clientes/ver"><c:param name="id" value="${dueno.id}"/></c:url>

<div class="encabezado-pagina">
    <div>
        <div class="migas">
            <a href="${ctx}/admin/clientes">Clientes</a> / <a href="${urlCliente}">${dueno.id}</a> /
            <a href="${urlVehiculo}"><c:out value="${vehiculo.placas}"/></a> / Hoja de ingreso
        </div>
        <h1>Hoja de ingreso (check-in)</h1>
        <p class="subtitulo">
            <strong><c:out value="${vehiculo.descripcion}"/></strong> · <span class="placas placas-chica"><c:out value="${vehiculo.placas}"/></span>
            · Propietario: <c:out value="${dueno.nombreCompleto}"/> (${dueno.id})
        </p>
    </div>
</div>

<form method="post" action="${ctx}/admin/checkin" class="formulario">
    <input type="hidden" name="placas" value="${fn:escapeXml(vehiculo.placas)}">

    <fieldset>
        <legend>1. Datos de llegada</legend>
        <div class="formulario-2">
            <label class="campo">Kilometraje actual (odómetro) <span class="obligatorio">*</span>
                <input type="number" name="kilometraje" value="${fn:escapeXml(param.kilometraje)}" required min="0" max="2000000" step="1" placeholder="Ej. 52340">
                <c:if test="${not empty ultima}">
                    <span class="ayuda">Visita anterior (${ultima.folio}, ${ultima.hojaIngreso.fechaIngresoTexto}): ${ultima.hojaIngreso.kilometrajeTexto}</span>
                </c:if>
            </label>
            <div class="campo">
                <span>Nivel de combustible <span class="obligatorio">*</span></span>
                <div class="combustible-opciones" role="radiogroup" aria-label="Nivel de combustible">
                    <c:forEach var="nivel" items="${NIVELES_COMBUSTIBLE}" varStatus="posNivel">
                        <label>
                            <input type="radio" name="combustible" value="${posNivel.index}" required ${hoja.nivelCombustible eq posNivel.index ? 'checked' : ''}>
                            <span>${nivel}</span>
                        </label>
                    </c:forEach>
                </div>
            </div>
        </div>
    </fieldset>

    <fieldset>
        <legend>2. Falla o servicio que solicita el cliente</legend>
        <label class="campo">Descripción de la falla reportada <span class="obligatorio">*</span>
            <textarea name="fallaReportada" required maxlength="1000" placeholder="Ej. Ruido al frenar en las llantas delanteras desde hace una semana.">${fn:escapeXml(param.fallaReportada)}</textarea>
        </label>
    </fieldset>

    <div class="rejilla-2">
        <fieldset>
            <legend>3. Inspección de sistemas</legend>
            <ul class="lista-revision">
                <c:forEach var="sistema" items="${SISTEMAS}" varStatus="posSistema">
                    <li class="fila-revision">
                        <span>${sistema}</span>
                        <span class="segmentado" role="radiogroup" aria-label="${sistema}">
                            <label>
                                <input type="radio" name="sistema_${posSistema.index}" value="si" ${hoja.sistemasFuncionan[posSistema.index] ? 'checked' : ''}>
                                <span>Funciona</span>
                            </label>
                            <label>
                                <input type="radio" name="sistema_${posSistema.index}" value="no" class="opcion-falla" ${hoja.sistemasFuncionan[posSistema.index] ? '' : 'checked'}>
                                <span>No funciona</span>
                            </label>
                        </span>
                    </li>
                </c:forEach>
            </ul>
        </fieldset>

        <fieldset>
            <legend>4. Testigos encendidos en el tablero</legend>
            <p class="ayuda">Marca solo los testigos que se queden encendidos con el motor en marcha.</p>
            <div class="casillas">
                <c:forEach var="testigo" items="${TESTIGOS}" varStatus="posTestigo">
                    <label class="casilla">
                        <input type="checkbox" name="testigo_${posTestigo.index}" value="1" ${hoja.testigosEncendidos[posTestigo.index] ? 'checked' : ''}>
                        ${testigo}
                    </label>
                </c:forEach>
            </div>
        </fieldset>
    </div>

    <fieldset>
        <legend>5. Carrocería y exteriores</legend>
        <p class="ayuda">Elige un tipo de daño y haz clic en la zona del auto. Si vuelves a hacer clic con el mismo tipo, se quita la marca.</p>
        <div class="herramientas" role="radiogroup" aria-label="Tipo de daño a marcar">
            <c:forEach var="tipoDano" items="${TIPOS_DANO}" varStatus="posTipo">
                <c:if test="${posTipo.index gt 0}">
                    <label>
                        <input type="radio" name="herramienta" value="${posTipo.index}" ${posTipo.index eq 1 ? 'checked' : ''}>
                        <span><span class="muestra dano-${posTipo.index}"></span>${tipoDano}</span>
                    </label>
                </c:if>
            </c:forEach>
        </div>

        <div class="rejilla-diagrama">
            <div>
                <c:set var="danosDiagrama" value="${hoja.danosCarroceria}"/>
                <c:set var="diagramaEditable" value="${true}"/>
                <%@ include file="/WEB-INF/vistas/comun/diagrama.jspf" %>
            </div>
            <div>
                <h4>Zonas con daño: <span id="contadorDanos">${hoja.cantidadDanos}</span></h4>
                <details class="detalle-zonas" ${hoja.cantidadDanos gt 0 ? 'open' : ''}>
                    <summary>Ver o editar los daños como lista</summary>
                    <div class="zonas-lista">
                        <c:forEach var="zona" items="${ZONAS_CARROCERIA}" varStatus="posZona">
                            <label class="campo">${zona}
                                <select name="dano_${posZona.index}" id="dano_${posZona.index}" class="select-dano" data-zona="${posZona.index}">
                                    <c:forEach var="tipoDano" items="${TIPOS_DANO}" varStatus="posTipo">
                                        <option value="${posTipo.index}" ${hoja.danosCarroceria[posZona.index] eq posTipo.index ? 'selected' : ''}>${tipoDano}</option>
                                    </c:forEach>
                                </select>
                            </label>
                        </c:forEach>
                    </div>
                </details>

                <h4>Estado de los neumáticos</h4>
                <div class="formulario-2">
                    <c:forEach var="llanta" items="${NEUMATICOS}" varStatus="posLlanta">
                        <label class="campo">${llanta}
                            <select name="neumatico_${posLlanta.index}">
                                <c:forEach var="estadoLlanta" items="${ESTADOS_NEUMATICO}" varStatus="posEstado">
                                    <option value="${posEstado.index}" ${hoja.estadoNeumaticos[posLlanta.index] eq posEstado.index ? 'selected' : ''}>${estadoLlanta}</option>
                                </c:forEach>
                            </select>
                        </label>
                    </c:forEach>
                </div>

                <h4>Observaciones</h4>
                <label class="campo">Otros golpes o fallas preexistentes, objetos de valor, etc.
                    <textarea name="observaciones" maxlength="1000" placeholder="Ej. El cliente deja una silla para bebé en el asiento trasero.">${fn:escapeXml(param.observaciones)}</textarea>
                </label>
            </div>
        </div>
    </fieldset>

    <div class="acciones">
        <button class="boton boton-primario boton-grande" type="submit">Registrar ingreso y enviar a la cola</button>
        <a class="boton boton-grande" href="${urlVehiculo}">Cancelar</a>
    </div>
</form>

<script src="${ctx}/js/checkin.js"></script>
<%@ include file="/WEB-INF/vistas/comun/pie.jspf" %>
