package com.senniaf.adopciones.service;

import com.senniaf.adopciones.model.BusquedaFamiliasRegistro;
import com.senniaf.adopciones.model.DictamenIdoneidad;
import com.senniaf.adopciones.model.EstadoExpediente;
import com.senniaf.adopciones.model.EstadoFamilia;
import com.senniaf.adopciones.model.EstadoJuridico;
import com.senniaf.adopciones.model.Expediente;
import com.senniaf.adopciones.model.FamiliaSolicitante;
import com.senniaf.adopciones.model.ResultadoIdoneidad;
import com.senniaf.adopciones.model.TipoEvento;
import com.senniaf.adopciones.model.Usuario;
import com.senniaf.adopciones.repository.BusquedaFamiliasRegistroRepository;
import com.senniaf.adopciones.repository.DictamenIdoneidadRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * Busqueda de familias compatibles con un menor (HU-08).
 *
 * HU-08.1 (Sprint 9) · por edad:
 *   1. Solo para un menor Declarado adoptable y con el expediente abierto.
 *   2. Solo familias de la lista de espera: dictamen vigente Idonea y
 *      solicitud no cerrada (HU-06.3).
 *   3. La edad del menor debe estar dentro del rango que acepta la familia.
 *      Una familia sin rango declarado no se puede comparar y se cuenta aparte.
 *
 * HU-08.2 (Sprint 10) · refinar por sexo, hermanos y necesidades:
 *   4. Sexo: pasa la familia que acepta cualquier sexo o la que prefiere el
 *      del menor.
 *   5. Hermanos: si el menor tiene hermanos, solo las familias que aceptan
 *      un grupo de hermanos (principio de no separarlos).
 *   6. Necesidades: si el menor tiene necesidades especiales, solo las
 *      familias que dijeron poder atenderlas.
 *   Cada filtro viene encendido y el Equipo Tecnico puede apagarlo (por
 *   ejemplo, si el juzgado ya resolvio que los hermanos no iran juntos).
 *   Lo que se apago queda escrito en el registro de la busqueda.
 *
 * HU-08.3 · orden y razon de cada coincidencia:
 *   7. Orden por defecto: el de la lista de espera (quien espera desde hace
 *      mas tiempo va primero). Alternativa: cercania de edad, para ver
 *      primero a las familias cuyo rango esta centrado en la edad del menor.
 *   8. Cada familia trae, en palabras, por que coincide.
 *
 * HU-08.4 · cada busqueda queda registrada con sus criterios, su orden, su
 * autor y su resultado, en el historial del expediente y en la auditoria.
 *
 * HU-08.5 · ficha resumida de la familia candidata: lo necesario para
 * proponerla, sin documentos de identidad, ingresos ni direccion exacta.
 *
 * El sistema NO asigna familias: muestra, explica y deja rastro. La decision
 * de a quien proponer la toma el Equipo Tecnico.
 */
@Service
public class BusquedaFamiliasService {

    /** El controlador traduce cada motivo a su codigo HTTP: 404 o 409. */
    public enum Motivo { NO_ENCONTRADO, CONFLICTO }

    public static class BusquedaRechazada extends RuntimeException {
        private final Motivo motivo;

        public BusquedaRechazada(Motivo motivo, String mensaje) {
            super(mensaje);
            this.motivo = motivo;
        }

        public Motivo getMotivo() { return motivo; }
    }

    /** HU-08.3: como se ordenan los resultados. */
    public enum Orden {
        ESPERA("Orden de la lista de espera: primero la familia que espera desde hace más tiempo."),
        CERCANIA("Cercanía de edad: primero las familias cuyo rango de edad está más centrado en la edad del menor.");

        private final String explicacion;

        Orden(String explicacion) { this.explicacion = explicacion; }

        public String getExplicacion() { return explicacion; }

        public static Orden de(String valor) {
            if (valor == null || valor.isBlank()) return ESPERA;
            try {
                return Orden.valueOf(valor.trim().toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException ex) {
                return ESPERA;
            }
        }
    }

    /** HU-08.2: que filtros aplica esta busqueda. Todos encendidos por defecto. */
    public record Criterios(boolean sexo, boolean hermanos, boolean necesidades, Orden orden) {
        public static Criterios completos() {
            return new Criterios(true, true, true, Orden.ESPERA);
        }
    }

    private static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final ExpedienteService expedientes;
    private final DictamenIdoneidadRepository dictamenes;
    private final BusquedaFamiliasRegistroRepository registros;
    private final FamiliaService familias;

    public BusquedaFamiliasService(ExpedienteService expedientes, DictamenIdoneidadRepository dictamenes,
                                   BusquedaFamiliasRegistroRepository registros, FamiliaService familias) {
        this.expedientes = expedientes;
        this.dictamenes = dictamenes;
        this.registros = registros;
        this.familias = familias;
    }

    // =====================================================================
    //  HU-08.1 a HU-08.4: buscar, explicar, ordenar y registrar
    // =====================================================================

    /** Compatibilidad con el Sprint 9: la busqueda con todos los filtros. */
    @Transactional
    public Map<String, Object> porEdad(String numeroExpediente) {
        return buscar(numeroExpediente, Criterios.completos(), null);
    }

    @Transactional
    public Map<String, Object> buscar(String numeroExpediente, Criterios criterios, Usuario usuario) {
        Expediente e = menorBuscable(numeroExpediente);
        LocalDate hoy = LocalDate.now();
        int edad = Period.between(e.getFechaNacimiento(), hoy).getYears();
        Perfil menor = Perfil.de(e, edad);

        List<DictamenIdoneidad> enEspera =
                dictamenes.listaDeEspera(ResultadoIdoneidad.IDONEA, EstadoFamilia.CERRADA);

        Map<String, Integer> descartadas = new LinkedHashMap<>();
        descartadas.put("edad", 0);
        descartadas.put("sexo", 0);
        descartadas.put("hermanos", 0);
        descartadas.put("necesidades", 0);
        int sinRango = 0;

        List<Map<String, Object>> compatibles = new ArrayList<>();
        for (int i = 0; i < enEspera.size(); i++) {
            DictamenIdoneidad d = enEspera.get(i);
            Evaluacion ev = evaluar(menor, d.getFamilia(), criterios);
            if (ev.sinRango()) { sinRango++; continue; }
            if (ev.descartadaPor() != null) {
                descartadas.merge(ev.descartadaPor(), 1, Integer::sum);
                continue;
            }
            FamiliaSolicitante f = d.getFamilia();
            long dias = ChronoUnit.DAYS.between(d.getFechaIdoneidad(), hoy);

            List<String> razones = new ArrayList<>(ev.razones());
            razones.add("Idónea desde el " + d.getFechaIdoneidad() + ": " + dias
                    + (dias == 1 ? " día" : " días") + " en la lista de espera (lugar " + (i + 1) + ").");

            Map<String, Object> m = new LinkedHashMap<>();
            m.put("posicionListaEspera", i + 1);
            m.put("numeroSolicitud", f.getNumeroSolicitud());
            m.put("familia", f.getNombreFamilia());
            m.put("edadMinima", f.getEdadMinima());
            m.put("edadMaxima", f.getEdadMaxima());
            m.put("rangoEdad", f.getEdadMinima() + " a " + f.getEdadMaxima() + " años");
            m.put("sexoPreferencia", etiquetaSexoPreferencia(f.getSexoPreferencia()));
            m.put("aceptaHermanos", "si".equals(f.getAceptaHermanos()));
            m.put("aceptaNecesidades", "si".equals(f.getAceptaNecesidades()));
            m.put("fechaIdoneidad", d.getFechaIdoneidad().toString());
            m.put("diasEnEspera", dias);
            m.put("distanciaEdad", distanciaAlCentro(edad, f.getEdadMinima(), f.getEdadMaxima()));
            m.put("razones", razones);
            compatibles.add(m);
        }

        if (criterios.orden() == Orden.CERCANIA) {
            compatibles.sort(Comparator
                    .comparingDouble((Map<String, Object> m) -> (Double) m.get("distanciaEdad"))
                    .thenComparingInt(m -> (Integer) m.get("edadMaxima") - (Integer) m.get("edadMinima"))
                    .thenComparingInt(m -> (Integer) m.get("posicionListaEspera")));
        }
        for (int i = 0; i < compatibles.size(); i++) {
            compatibles.get(i).put("lugar", i + 1);
        }

        List<String> aplicados = criteriosAplicados(menor, criterios);
        List<String> avisos = avisos(menor, criterios);

        // HU-08.4: queda registrada, con lo que se busco y lo que se encontro.
        String resultados = String.join(",", compatibles.stream()
                .map(m -> (String) m.get("numeroSolicitud")).toList());
        String textoCriterios = String.join(" · ", aplicados);
        String quien = usuario == null ? "SISTEMA" : usuario.getUsername();
        String rol = usuario == null ? "SISTEMA" : usuario.getRol().name();
        BusquedaFamiliasRegistro registro = registros.save(new BusquedaFamiliasRegistro(
                e, edad, recortar(textoCriterios, 400), criterios.orden().name(), enEspera.size(),
                compatibles.size(), recortar(resultados, 4000), quien, rol));
        expedientes.registrar(e, TipoEvento.BUSQUEDA_FAMILIAS,
                "Búsqueda de familias compatibles (" + textoCriterios + "; orden: "
                        + criterios.orden().name().toLowerCase(Locale.ROOT) + "): "
                        + compatibles.size() + " de " + enEspera.size() + " familias en espera"
                        + (resultados.isEmpty() ? "." : ": " + resultados.replace(",", ", ") + "."),
                quien, rol);

        Map<String, Object> respuesta = new LinkedHashMap<>();
        respuesta.put("numeroExpediente", e.getNumeroExpediente());
        respuesta.put("menor", e.getNombreCompleto());
        respuesta.put("edad", edad);
        respuesta.put("criterio", "Familias idóneas compatibles con un menor de " + edad
                + (edad == 1 ? " año" : " años"));
        respuesta.put("criteriosAplicados", aplicados);
        respuesta.put("avisos", avisos);
        respuesta.put("filtros", Map.of("sexo", criterios.sexo(), "hermanos", criterios.hermanos(),
                "necesidades", criterios.necesidades()));
        respuesta.put("orden", criterios.orden().name());
        respuesta.put("ordenExplicacion", criterios.orden().getExplicacion());
        respuesta.put("familiasEnEspera", enEspera.size());
        respuesta.put("sinRangoDeEdad", sinRango);
        respuesta.put("descartadas", descartadas);
        respuesta.put("total", compatibles.size());
        respuesta.put("familias", compatibles);
        respuesta.put("busquedaId", registro.getId());
        respuesta.put("fechaHora", registro.getFechaHora().format(FECHA_HORA));
        return respuesta;
    }

    /** HU-08.4: las busquedas anteriores de este menor. */
    @Transactional(readOnly = true)
    public Map<String, Object> historial(String numeroExpediente) {
        Expediente e = expedientes.porNumero(numeroExpediente)
                .orElseThrow(() -> new BusquedaRechazada(Motivo.NO_ENCONTRADO,
                        "No existe un expediente con el número " + numeroExpediente));
        List<Map<String, Object>> lista = new ArrayList<>();
        for (BusquedaFamiliasRegistro r : registros.findByExpedienteIdOrderByFechaHoraDescIdDesc(e.getId())) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", r.getId());
            m.put("fechaHora", r.getFechaHora().format(FECHA_HORA));
            m.put("usuario", r.getUsuario());
            m.put("rol", r.getRol());
            m.put("edadMenor", r.getEdadMenor());
            m.put("criterios", r.getCriterios());
            m.put("orden", r.getOrden());
            m.put("familiasEnEspera", r.getFamiliasEnEspera());
            m.put("totalCompatibles", r.getTotalCompatibles());
            m.put("resultados", r.getResultados() == null || r.getResultados().isBlank()
                    ? List.of() : Arrays.asList(r.getResultados().split(",")));
            lista.add(m);
        }
        Map<String, Object> respuesta = new LinkedHashMap<>();
        respuesta.put("numeroExpediente", e.getNumeroExpediente());
        respuesta.put("total", lista.size());
        respuesta.put("busquedas", lista);
        return respuesta;
    }

    // =====================================================================
    //  HU-08.5: ficha resumida de la familia candidata
    // =====================================================================

    @Transactional
    public Map<String, Object> ficha(String numeroExpediente, String numeroSolicitud,
                                     Criterios criterios, Usuario usuario) {
        Expediente e = menorBuscable(numeroExpediente);
        int edad = Period.between(e.getFechaNacimiento(), LocalDate.now()).getYears();
        Perfil menor = Perfil.de(e, edad);

        FamiliaSolicitante f = familias.porNumero(numeroSolicitud)
                .orElseThrow(() -> new BusquedaRechazada(Motivo.NO_ENCONTRADO,
                        "No existe una solicitud con el número " + numeroSolicitud));

        List<DictamenIdoneidad> enEspera =
                dictamenes.listaDeEspera(ResultadoIdoneidad.IDONEA, EstadoFamilia.CERRADA);
        int posicion = -1;
        DictamenIdoneidad dictamen = null;
        for (int i = 0; i < enEspera.size(); i++) {
            if (enEspera.get(i).getFamilia().getId().equals(f.getId())) {
                posicion = i + 1;
                dictamen = enEspera.get(i);
                break;
            }
        }
        if (dictamen == null) {
            throw new BusquedaRechazada(Motivo.CONFLICTO,
                    "La familia " + numeroSolicitud + " no está en la lista de espera: necesita un dictamen "
                            + "vigente Idónea y una solicitud abierta.");
        }
        Evaluacion ev = evaluar(menor, f, criterios);
        if (ev.sinRango()) {
            throw new BusquedaRechazada(Motivo.CONFLICTO,
                    "La familia " + numeroSolicitud + " no declaró el rango de edad que acepta.");
        }
        if (ev.descartadaPor() != null) {
            throw new BusquedaRechazada(Motivo.CONFLICTO,
                    "La familia " + numeroSolicitud + " no es compatible con este menor: " + ev.motivoDescarte());
        }

        long dias = ChronoUnit.DAYS.between(dictamen.getFechaIdoneidad(), LocalDate.now());
        List<String> razones = new ArrayList<>(ev.razones());
        razones.add("Idónea desde el " + dictamen.getFechaIdoneidad() + ": " + dias
                + (dias == 1 ? " día" : " días") + " en la lista de espera (lugar " + posicion + ").");

        Map<String, Object> m = new LinkedHashMap<>();
        m.put("numeroSolicitud", f.getNumeroSolicitud());
        m.put("familia", f.getNombreFamilia());
        m.put("modalidad", nn(f.getModalidadSolicitada()));

        List<Map<String, Object>> integrantes = new ArrayList<>();
        integrantes.add(integrante(f.getNombreCompleto(), f.getFechaNacimiento(), f.getOcupacion()));
        if ("si".equals(f.getTieneSegundo())) {
            integrantes.add(integrante(
                    (nn(f.getSegundoNombres()) + " " + nn(f.getSegundoApellidos())).trim(),
                    f.getSegundoFechaNacimiento(), f.getSegundoOcupacion()));
        }
        m.put("integrantes", integrantes);
        m.put("estadoCivil", nn(f.getEstadoCivil()));
        m.put("aniosConvivencia", f.getAniosConvivencia());

        Map<String, Object> hogar = new LinkedHashMap<>();
        hogar.put("provincia", nn(f.getProvinciaResidencia()));
        hogar.put("distrito", nn(f.getDistritoResidencia()));
        hogar.put("tipoVivienda", nn(f.getTipoVivienda()));
        hogar.put("habitaciones", f.getHabitaciones());
        hogar.put("personasHogar", f.getPersonasHogar());
        hogar.put("hijos", "si".equals(f.getTieneHijos()) ? f.getHijosCantidad() : Integer.valueOf(0));
        m.put("hogar", hogar);

        Map<String, Object> disponibilidad = new LinkedHashMap<>();
        disponibilidad.put("rangoEdad", f.getEdadMinima() + " a " + f.getEdadMaxima() + " años");
        disponibilidad.put("sexo", etiquetaSexoPreferencia(f.getSexoPreferencia()));
        disponibilidad.put("aceptaHermanos", "si".equals(f.getAceptaHermanos()));
        disponibilidad.put("aceptaNecesidades", "si".equals(f.getAceptaNecesidades()));
        disponibilidad.put("detalleNecesidades", nn(f.getDetalleAceptacion()));
        m.put("disponibilidad", disponibilidad);
        m.put("motivacion", nn(f.getMotivacion()));

        Map<String, Object> dict = new LinkedHashMap<>();
        dict.put("resultado", "Idónea");
        dict.put("fechaIdoneidad", dictamen.getFechaIdoneidad().toString());
        dict.put("emitidoPor", dictamen.getEmitidoPor());
        dict.put("fundamento", dictamen.getObservacion());
        m.put("dictamen", dict);
        m.put("posicionListaEspera", posicion);
        m.put("diasEnEspera", dias);
        m.put("tecnicoAsignado", nn(f.getTecnicoAsignado()));
        m.put("razones", razones);
        m.put("aviso", "Ficha resumida para proponer a la familia. No incluye documentos de identidad, "
                + "ingresos ni dirección exacta: para eso está la ficha completa de la solicitud.");

        String quien = usuario == null ? "SISTEMA" : usuario.getUsername();
        String rol = usuario == null ? "SISTEMA" : usuario.getRol().name();
        expedientes.registrar(e, TipoEvento.CONSULTA,
                "Consulta de la ficha resumida de la familia candidata " + f.getNumeroSolicitud() + ".", quien, rol);
        familias.registrar(f, TipoEvento.CONSULTA,
                "Consulta de la ficha resumida como familia candidata.", quien, rol);
        return m;
    }

    // =====================================================================
    //  Reglas
    // =====================================================================

    /** Comprueba que el menor existe, esta Declarado adoptable y su expediente abierto. */
    private Expediente menorBuscable(String numeroExpediente) {
        Expediente e = expedientes.porNumero(numeroExpediente)
                .orElseThrow(() -> new BusquedaRechazada(Motivo.NO_ENCONTRADO,
                        "No existe un expediente con el número " + numeroExpediente));
        if (e.getEstado() == EstadoExpediente.CERRADO) {
            throw new BusquedaRechazada(Motivo.CONFLICTO,
                    "El expediente está cerrado: el Equipo Técnico debe reabrirlo antes de buscar familias.");
        }
        if (e.getEstadoJuridico() != EstadoJuridico.DECLARADO_ADOPTABLE) {
            throw new BusquedaRechazada(Motivo.CONFLICTO,
                    "La búsqueda de familias solo se habilita para un menor Declarado adoptable. Etapa actual: "
                    + e.getEstadoJuridico().getEtiqueta() + ".");
        }
        if (e.getFechaNacimiento() == null) {
            throw new BusquedaRechazada(Motivo.CONFLICTO,
                    "El expediente no tiene fecha de nacimiento: sin la edad del menor no se puede buscar.");
        }
        return e;
    }

    /** Lo que importa del menor para comparar, ya normalizado. */
    private record Perfil(int edad, String sexo, boolean tieneHermanos, Integer hermanosCantidad,
                          String necesidades) {
        static Perfil de(Expediente e, int edad) {
            String sexo = e.getSexo() == null ? "" : e.getSexo().trim().toUpperCase(Locale.ROOT);
            String necesidades = e.getNecesidadesEspeciales() == null ? "" : e.getNecesidadesEspeciales().trim();
            return new Perfil(edad, sexo, "si".equals(e.getHermanos()), e.getHermanosCantidad(), necesidades);
        }

        boolean sexoConocido() { return "F".equals(sexo) || "M".equals(sexo); }
        boolean conNecesidades() { return "si".equals(necesidades); }
    }

    /** Resultado de comparar una familia con el menor. */
    private record Evaluacion(boolean sinRango, String descartadaPor, String motivoDescarte, List<String> razones) {
        static Evaluacion sinRangoDeclarado() { return new Evaluacion(true, null, null, List.of()); }
        static Evaluacion descartada(String filtro, String motivo) {
            return new Evaluacion(false, filtro, motivo, List.of());
        }
    }

    private Evaluacion evaluar(Perfil menor, FamiliaSolicitante f, Criterios c) {
        Integer min = f.getEdadMinima();
        Integer max = f.getEdadMaxima();
        if (min == null || max == null) return Evaluacion.sinRangoDeclarado();

        List<String> razones = new ArrayList<>();
        if (menor.edad() < min || menor.edad() > max) {
            return Evaluacion.descartada("edad", "acepta de " + min + " a " + max
                    + " años y el menor tiene " + menor.edad() + ".");
        }
        razones.add("Acepta de " + min + " a " + max + " años y el menor tiene " + menor.edad() + ".");

        if (c.sexo() && menor.sexoConocido()) {
            String pref = f.getSexoPreferencia() == null ? "" : f.getSexoPreferencia().trim();
            if (pref.isEmpty() || "indistinto".equalsIgnoreCase(pref)) {
                razones.add("Acepta niña o niño por igual.");
            } else if (pref.equalsIgnoreCase(menor.sexo())) {
                razones.add("Prefiere " + ("F".equals(menor.sexo()) ? "una niña" : "un niño") + ", como este menor.");
            } else {
                return Evaluacion.descartada("sexo", "prefiere " + etiquetaSexoPreferencia(pref).toLowerCase(Locale.ROOT) + ".");
            }
        }

        if (c.hermanos() && menor.tieneHermanos()) {
            if ("si".equals(f.getAceptaHermanos())) {
                Integer n = menor.hermanosCantidad();
                razones.add("Acepta un grupo de hermanos" + (n == null ? "" : " (el menor tiene " + n
                        + (n == 1 ? " hermano" : " hermanos") + ")") + ".");
            } else {
                return Evaluacion.descartada("hermanos", "no acepta un grupo de hermanos y el menor tiene hermanos.");
            }
        }

        if (c.necesidades() && menor.conNecesidades()) {
            if ("si".equals(f.getAceptaNecesidades())) {
                String detalle = nn(f.getDetalleAceptacion()).trim();
                razones.add("Puede atender necesidades especiales" + (detalle.isEmpty() ? "." : ": " + recortar(detalle, 140)
                        + (detalle.endsWith(".") ? "" : ".")));
            } else {
                return Evaluacion.descartada("necesidades",
                        "no indicó poder atender necesidades especiales y el menor las tiene.");
            }
        }
        return new Evaluacion(false, null, null, razones);
    }

    private static List<String> criteriosAplicados(Perfil menor, Criterios c) {
        List<String> aplicados = new ArrayList<>();
        aplicados.add("Edad: " + menor.edad() + (menor.edad() == 1 ? " año" : " años"));
        if (c.sexo() && menor.sexoConocido()) {
            aplicados.add("Sexo: " + ("F".equals(menor.sexo()) ? "niña" : "niño"));
        }
        if (c.hermanos() && menor.tieneHermanos()) aplicados.add("Con hermanos");
        if (c.necesidades() && menor.conNecesidades()) aplicados.add("Con necesidades especiales");
        return aplicados;
    }

    private static List<String> avisos(Perfil menor, Criterios c) {
        List<String> avisos = new ArrayList<>();
        if (!c.sexo()) avisos.add("Filtro de sexo apagado por el Equipo Técnico.");
        else if (!menor.sexoConocido()) avisos.add("El expediente no registra el sexo del menor: no se filtró por sexo.");
        if (!c.hermanos() && menor.tieneHermanos()) {
            avisos.add("Filtro de hermanos apagado: aparecen también familias que no aceptan un grupo de hermanos.");
        }
        if (!c.necesidades() && menor.conNecesidades()) {
            avisos.add("Filtro de necesidades apagado: aparecen también familias que no indicaron poder atenderlas.");
        }
        if ("no_evaluado".equals(menor.necesidades())) {
            avisos.add("Las necesidades especiales del menor aún no se han evaluado: confirmarlas antes de proponer.");
        }
        return avisos;
    }

    private static double distanciaAlCentro(int edad, Integer min, Integer max) {
        return Math.abs(edad - (min + max) / 2.0);
    }

    static String etiquetaSexoPreferencia(String valor) {
        if (valor == null || valor.isBlank() || "indistinto".equalsIgnoreCase(valor)) return "Indistinto";
        return "F".equalsIgnoreCase(valor) ? "Niña" : "M".equalsIgnoreCase(valor) ? "Niño" : valor;
    }

    private static Map<String, Object> integrante(String nombre, LocalDate nacimiento, String ocupacion) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("nombre", nombre);
        m.put("edad", nacimiento == null ? "" : Period.between(nacimiento, LocalDate.now()).getYears() + " años");
        m.put("ocupacion", nn(ocupacion));
        return m;
    }

    private static String recortar(String texto, int max) {
        if (texto == null) return "";
        return texto.length() <= max ? texto : texto.substring(0, max - 1) + "…";
    }

    private static String nn(Object v) {
        return v == null ? "" : v.toString();
    }

    /** Para quien quiera saber si una familia esta en la lista de espera sin buscar. */
    public Optional<Integer> posicionEnEspera(FamiliaSolicitante f) {
        List<DictamenIdoneidad> enEspera =
                dictamenes.listaDeEspera(ResultadoIdoneidad.IDONEA, EstadoFamilia.CERRADA);
        for (int i = 0; i < enEspera.size(); i++) {
            if (enEspera.get(i).getFamilia().getId().equals(f.getId())) return Optional.of(i + 1);
        }
        return Optional.empty();
    }
}
