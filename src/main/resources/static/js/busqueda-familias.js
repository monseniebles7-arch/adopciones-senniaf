/* =====================================================================
   SENNIAF · busqueda-familias.js  (Sprint 9 · HU-08.1, Sprint 10 · HU-08.2 a HU-08.5)

   En la ficha de un menor Declarado adoptable, el Equipo Técnico busca
   familias idóneas compatibles:
     GET /api/tecnico/expedientes/{n}/familias-compatibles?sexo=&hermanos=&necesidades=&orden=
     GET /api/tecnico/expedientes/{n}/familias-compatibles/{solicitud}   (ficha resumida)
     GET /api/tecnico/expedientes/{n}/busquedas                          (historial)

   Las reglas las aplica el servidor; aquí solo se pinta. Todo con
   textContent: nada de lo que llega del servidor se interpreta como HTML.
   ===================================================================== */
(() => {
  const $ = id => document.getElementById(id);
  const numero = new URLSearchParams(location.search).get('n');
  const base = '/api/tecnico/expedientes/' + encodeURIComponent(numero);

  function el(etiqueta, texto, clase) {
    const e = document.createElement(etiqueta);
    if (texto !== undefined && texto !== null) e.textContent = texto;
    if (clase) e.className = clase;
    return e;
  }

  function filtros() {
    return new URLSearchParams({
      sexo: $('f-sexo').checked,
      hermanos: $('f-hermanos').checked,
      necesidades: $('f-necesidades').checked,
      orden: $('f-orden').value
    });
  }

  function resumen(texto) {
    const p = $('busqueda-resumen');
    p.textContent = texto;
    p.hidden = false;
  }

  function lista(items, clase) {
    const ul = el('ul', null, clase);
    items.forEach(t => ul.appendChild(el('li', t)));
    return ul;
  }

  function pintar(datos) {
    const filas = $('busqueda-filas');
    filas.replaceChildren();
    $('ficha-candidata').hidden = true;

    const d = datos.descartadas || {};
    let texto = 'Criterios: ' + (datos.criteriosAplicados || []).join(' · ') + '. ' +
      (datos.total === 0 ? 'Ninguna familia coincide'
        : datos.total + (datos.total === 1 ? ' familia compatible' : ' familias compatibles')) +
      ' de ' + datos.familiasEnEspera + ' en la lista de espera.';
    const fuera = [];
    if (d.edad) fuera.push(d.edad + ' por edad');
    if (d.sexo) fuera.push(d.sexo + ' por sexo');
    if (d.hermanos) fuera.push(d.hermanos + ' por hermanos');
    if (d.necesidades) fuera.push(d.necesidades + ' por necesidades');
    if (datos.sinRangoDeEdad) fuera.push(datos.sinRangoDeEdad + ' sin rango de edad declarado');
    if (fuera.length) texto += ' No coinciden: ' + fuera.join(', ') + '.';
    texto += ' ' + datos.ordenExplicacion;
    resumen(texto);

    const avisos = $('busqueda-avisos');
    avisos.replaceChildren();
    (datos.avisos || []).forEach(a => avisos.appendChild(el('li', a)));
    avisos.hidden = !(datos.avisos && datos.avisos.length);

    datos.familias.forEach(f => {
      const tr = document.createElement('tr');
      tr.appendChild(el('td', String(f.lugar)));

      const tdFam = document.createElement('td');
      tdFam.appendChild(el('span', f.familia, 'familia-nombre'));
      tdFam.appendChild(el('span', f.numeroSolicitud + ' · acepta ' + f.rangoEdad, 'familia-sub'));
      tr.appendChild(tdFam);

      const tdRazones = document.createElement('td');
      tdRazones.appendChild(lista(f.razones || [], 'razones'));
      tr.appendChild(tdRazones);

      const tdAcc = document.createElement('td');
      const ver = el('button', 'Ver ficha', 'btn btn-secondary btn-chico');
      ver.type = 'button';
      ver.addEventListener('click', () => abrirFicha(f.numeroSolicitud));
      tdAcc.appendChild(ver);
      tr.appendChild(tdAcc);
      filas.appendChild(tr);
    });
    $('busqueda-tabla').hidden = datos.total === 0;
  }

  // ------------------------------------------------------------ HU-08.5
  function seccion(titulo, contenido) {
    const s = document.createElement('section');
    s.appendChild(el('h4', titulo));
    s.appendChild(contenido);
    return s;
  }

  function datosLista(pares) {
    const dl = document.createElement('dl');
    pares.forEach(([k, v]) => {
      if (v === undefined || v === null || v === '') return;
      dl.appendChild(el('dt', k));
      dl.appendChild(el('dd', String(v)));
    });
    return dl;
  }

  function siNo(v) { return v ? 'Sí' : 'No'; }

  const VIVIENDA = { propia: 'Propia', alquilada: 'Alquilada', familiar: 'Cedida por un familiar', otra: 'Otra' };
  const CIVIL = { soltero: 'Soltero(a)', casado: 'Casado(a)', union_de_hecho: 'Unión de hecho',
    divorciado: 'Divorciado(a)', viudo: 'Viudo(a)' };

  function pintarFicha(f) {
    $('ficha-titulo').textContent = f.familia + ' · ' + f.numeroSolicitud;
    const cuerpo = $('ficha-cuerpo');
    cuerpo.replaceChildren();

    cuerpo.appendChild(seccion('Por qué es candidata', lista(f.razones || [], 'razones')));

    const integrantes = (f.integrantes || []).map(i => [i.nombre, [i.edad, i.ocupacion].filter(Boolean).join(' · ')]);
    integrantes.push(['Estado civil', CIVIL[f.estadoCivil] || f.estadoCivil]);
    if (f.aniosConvivencia !== null && f.aniosConvivencia !== undefined && f.aniosConvivencia !== '') {
      integrantes.push(['Años de convivencia', f.aniosConvivencia]);
    }
    cuerpo.appendChild(seccion('Quiénes son', datosLista(integrantes)));

    const h = f.hogar || {};
    cuerpo.appendChild(seccion('Su hogar', datosLista([
      ['Residencia', [h.distrito, h.provincia].filter(Boolean).join(', ')],
      ['Vivienda', VIVIENDA[h.tipoVivienda] || h.tipoVivienda],
      ['Habitaciones', h.habitaciones],
      ['Personas en el hogar', h.personasHogar],
      ['Hijos', h.hijos]
    ])));

    const disp = f.disponibilidad || {};
    cuerpo.appendChild(seccion('A quién puede recibir', datosLista([
      ['Edad', disp.rangoEdad],
      ['Sexo', disp.sexo],
      ['Grupo de hermanos', siNo(disp.aceptaHermanos)],
      ['Necesidades especiales', siNo(disp.aceptaNecesidades)],
      ['Apoyos que puede dar', disp.detalleNecesidades]
    ])));

    cuerpo.appendChild(seccion('Su motivación', el('p', f.motivacion || '—')));

    const dic = f.dictamen || {};
    cuerpo.appendChild(seccion('Dictamen de idoneidad', datosLista([
      ['Resultado', dic.resultado],
      ['Idónea desde', dic.fechaIdoneidad + ' (' + (f.diasEnEspera === 1 ? '1 día' : f.diasEnEspera + ' días') + ', lugar ' + f.posicionListaEspera + ')'],
      ['Emitido por', dic.emitidoPor],
      ['Fundamento', dic.fundamento],
      ['Técnico a cargo', f.tecnicoAsignado]
    ])));

    $('ficha-aviso').textContent = f.aviso || '';
    $('ficha-completa').href = 'familia_detalle.html?n=' + encodeURIComponent(f.numeroSolicitud);
    const ficha = $('ficha-candidata');
    ficha.hidden = false;
    ficha.focus({ preventScroll: true });
    ficha.scrollIntoView({ block: 'start', behavior: 'smooth' });
  }

  async function abrirFicha(solicitud) {
    const q = filtros();
    q.delete('orden');
    try {
      const r = await Sesion.pedir(base + '/familias-compatibles/' + encodeURIComponent(solicitud) + '?' + q);
      const datos = await r.json().catch(() => ({}));
      if (r.ok) pintarFicha(datos);
      else resumen(datos.error || 'No se pudo abrir la ficha (' + r.status + ').');
    } catch (err) {
      if (err.message !== 'sesion') resumen('No se pudo conectar con el servidor.');
    }
  }

  // ------------------------------------------------------------ HU-08.4
  async function cargarHistorial() {
    try {
      const r = await Sesion.pedir(base + '/busquedas');
      if (!r.ok) return;
      const datos = await r.json();
      const ol = $('lista-busquedas');
      ol.replaceChildren();
      datos.busquedas.forEach(b => {
        const li = document.createElement('li');
        li.appendChild(el('span', b.criterios + ' · orden ' + (b.orden === 'CERCANIA' ? 'cercanía de edad' : 'lista de espera') +
          ': ' + b.totalCompatibles + ' de ' + b.familiasEnEspera + ' familias' +
          (b.resultados.length ? ' (' + b.resultados.join(', ') + ')' : '') + '.'));
        li.appendChild(el('span', b.fechaHora + ' · ' + b.usuario, 'firma'));
        ol.appendChild(li);
      });
      $('busquedas-vacio').hidden = datos.total > 0;
    } catch (err) { /* el historial es complementario: la búsqueda sigue funcionando */ }
  }

  $('btn-buscar-familias').addEventListener('click', async () => {
    const boton = $('btn-buscar-familias');
    boton.disabled = true;
    boton.textContent = 'Buscando…';
    try {
      const r = await Sesion.pedir(base + '/familias-compatibles?' + filtros());
      const datos = await r.json().catch(() => ({}));
      if (r.ok) { pintar(datos); cargarHistorial(); }
      else {
        $('busqueda-tabla').hidden = true;
        $('busqueda-avisos').hidden = true;
        resumen(datos.error || 'No se pudo hacer la búsqueda (' + r.status + ').');
      }
    } catch (err) {
      if (err.message !== 'sesion') resumen('No se pudo conectar con el servidor.');
    } finally {
      boton.disabled = false;
      boton.textContent = 'Buscar familias compatibles';
    }
  });

  $('btn-cerrar-ficha').addEventListener('click', () => { $('ficha-candidata').hidden = true; });
  $('btn-imprimir-ficha').addEventListener('click', () => window.print());

  document.addEventListener('expediente:cargado', ev => {
    const e = ev.detail;
    const sesion = Sesion.datos();
    const visible = !!(sesion && sesion.rol === 'TECNICO' &&
      e.estadoJuridico === 'DECLARADO_ADOPTABLE' && e.estado !== 'CERRADO');
    $('bloque-busqueda').hidden = !visible;
    if (visible) cargarHistorial();
  });
})();
