// Check-in: diagrama de carrocería interactivo.
// Al dar clic en una zona se cambia su <select name="dano_N">, que es lo que se envía al servidor.

var diagrama = document.querySelector('.diagrama-editable');

// Tipo de daño elegido en los botones de herramienta (1 = Rayón viene marcado por defecto)
function herramientaActual() {
    return document.querySelector('input[name="herramienta"]:checked').value;
}

// Cambia el color de la zona: le quita la clase dano-N que tenía y le pone la nueva
function pintarZona(indice, codigo) {
    var zona = diagrama.querySelector('.zona[data-zona="' + indice + '"]');
    for (var i = 0; i <= 4; i++) { // hay 5 tipos de daño: dano-0 a dano-4
        zona.classList.remove('dano-' + i);
    }
    zona.classList.add('dano-' + codigo);
}

// Cuenta cuántas zonas tienen daño y lo muestra en "Zonas con daño"
function actualizarContador() {
    var total = 0;
    var selects = document.querySelectorAll('.select-dano');
    for (var i = 0; i < selects.length; i++) {
        if (selects[i].value !== '0') {
            total++;
        }
    }
    document.getElementById('contadorDanos').textContent = total;
}

// Marca el daño elegido; si la zona ya tenía ese mismo daño, lo quita
function marcarZona(zona) {
    var indice = zona.getAttribute('data-zona');
    var select = document.getElementById('dano_' + indice);
    var herramienta = herramientaActual();
    if (select.value === herramienta) {
        select.value = '0';         // ya tenía ese daño: se quita la marca
    } else {
        select.value = herramienta; // se marca el daño elegido
    }
    pintarZona(indice, select.value);
    actualizarContador();
}

// Prepara una zona del dibujo para que responda al clic y al teclado (Enter o espacio)
function prepararZona(zona) {
    zona.setAttribute('tabindex', '0');   // se puede llegar a ella con la tecla Tab
    zona.setAttribute('role', 'button');  // los lectores de pantalla la anuncian como botón
    zona.addEventListener('click', function () {
        marcarZona(zona);
    });
    zona.addEventListener('keydown', function (evento) {
        if (evento.key === 'Enter' || evento.key === ' ') {
            evento.preventDefault(); // evita que la página se desplace con la barra espaciadora
            marcarZona(zona);
        }
    });
}

// Prepara una lista desplegable: si se cambia un daño desde la lista, también se actualiza el dibujo
function prepararSelect(select) {
    select.addEventListener('change', function () {
        pintarZona(select.getAttribute('data-zona'), select.value);
        actualizarContador();
    });
}

// Se recorren todas las zonas del dibujo.
// Nota: se usa la función prepararZona para que cada clic recuerde SU propia zona.
var zonas = diagrama.querySelectorAll('.zona');
for (var i = 0; i < zonas.length; i++) {
    prepararZona(zonas[i]);
}

// Se recorren todas las listas desplegables de daños
var listasDano = document.querySelectorAll('.select-dano');
for (var j = 0; j < listasDano.length; j++) {
    prepararSelect(listasDano[j]);
}
