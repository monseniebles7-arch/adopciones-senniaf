/* =====================================================================
   SENNIAF · mi-proceso.js  (Sprint 10 · panel de la familia)
   Pinta GET /api/familia/mi-proceso. Todo con textContent.
   ===================================================================== */
(() => {
  const sesion = Sesion.exigir(['FAMILIA']);
  if (!sesion) return;
  Sesion.pintarBarra();

  const $ = id => document.getElementById(id);
  const ICONO = { hecho: '✓', actual: '●', pendiente: '○', 'no-aplica': '–' };
  const ESTADO = { hecho: 'Completado', actual: 'En curso', pendiente: 'Pendiente', 'no-aplica': 'No aplica' };

  function el(etiqueta, texto, clase) {
    const e = document.createElement(etiqueta);
    if (texto !== undefined && texto !== null) e.textContent = texto;
    if (clase) e.className = clase;
    return e;
  }

  function error(msg) {
    $('banner-error-text').textContent = msg;
    $('banner-error').hidden = false;
  }

  function pintar(p) {
    $('p-numero').textContent = p.numeroSolicitud;
    $('p-fecha').textContent = p.fechaRegistro;
    $('p-familia').textContent = p.familia;
    $('p-estado').textContent = p.estadoEtiqueta;
    if (p.tecnico) {
      $('p-tecnico').textContent = 'Te acompaña: ' + p.tecnico + ', del Equipo Técnico.';
      $('p-tecnico').hidden = false;
    }
    $('p-siguiente').textContent = p.siguientePaso;

    const pasos = $('p-pasos');
    pasos.replaceChildren();
    p.pasos.forEach(paso => {
      const li = el('li', null, 'paso paso-' + paso.estado);
      li.appendChild(el('span', ICONO[paso.estado] || '○', 'paso-icono'));
      const cuerpo = el('div', null, 'paso-cuerpo');
      const titulo = el('p', paso.titulo, 'paso-titulo');
      titulo.appendChild(el('span', ESTADO[paso.estado] || '', 'paso-estado'));
      cuerpo.appendChild(titulo);
      cuerpo.appendChild(el('p', paso.texto, 'paso-texto'));
      li.appendChild(cuerpo);
      pasos.appendChild(li);
    });

    const d = p.datos || {};
    const dl = $('p-datos');
    dl.replaceChildren();
    [['Modalidad', d.modalidad], ['Edad que pueden recibir', d.rangoEdad], ['Sexo', d.sexo],
     ['Grupo de hermanos', d.aceptaHermanos], ['Necesidades especiales', d.aceptaNecesidades],
     ['Residencia', d.residencia], ['Teléfono', d.telefono], ['Correo', d.correo]]
      .forEach(([k, v]) => {
        if (!v) return;
        dl.appendChild(el('dt', k));
        dl.appendChild(el('dd', v));
      });

    const hist = $('p-historial');
    hist.replaceChildren();
    p.historial.forEach(h => {
      const li = document.createElement('li');
      li.appendChild(el('p', h.texto));
      li.appendChild(el('p', h.fecha + ' · ' + h.quien, 'firma'));
      hist.appendChild(li);
    });
    if (!p.historial.length) hist.appendChild(el('li', 'Aún no hay novedades.'));
  }

  (async () => {
    try {
      const r = await Sesion.pedir('/api/familia/mi-proceso');
      const datos = await r.json().catch(() => ({}));
      if (r.ok) pintar(datos);
      else error(datos.error || 'No se pudo cargar tu solicitud (' + r.status + ').');
    } catch (err) {
      if (err.message !== 'sesion') error('No se pudo conectar con el servidor.');
    }
  })();
})();
