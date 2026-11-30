package com.senniaf.adopciones.service;

import com.senniaf.adopciones.model.DictamenIdoneidad;
import com.senniaf.adopciones.model.EstadoFamilia;
import com.senniaf.adopciones.model.EventoFamilia;
import com.senniaf.adopciones.model.EventoSistema;
import com.senniaf.adopciones.model.FamiliaSolicitante;
import com.senniaf.adopciones.model.Rol;
import com.senniaf.adopciones.model.TipoEvento;
import com.senniaf.adopciones.model.Usuario;
import com.senniaf.adopciones.repository.DictamenIdoneidadRepository;
import com.senniaf.adopciones.repository.EventoSistemaRepository;
import com.senniaf.adopciones.repository.FamiliaRepository;
import com.senniaf.adopciones.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * Sprint 10 · Registro y panel de las familias.
 *
 * Al enviar su solicitud desde la pagina de inicio, la familia crea su
 * acceso (correo y contrasena). Con el entra a "Mi proceso" y ve, en
 * palabras sencillas, en que etapa esta su solicitud, quien la atiende y
 * que sigue. Asi no tiene que llamar a la oficina para preguntar.
 *
 * Lo que la familia NUNCA ve: datos de menores, busquedas en las que haya
 * aparecido, su lugar en la lista de espera, la fundamentacion profesional
 * del dictamen ni los usuarios internos que trabajaron su caso.
 */
@Service
public class CuentaFamiliaService {

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final String CORREO = "^[^@\\s]+@[^@\\s]+\\.[^@\\s]{2,}$";

    private final FamiliaService familiaService;
    private final FamiliaRepository familias;
    private final UsuarioRepository usuarios;
    private final DictamenIdoneidadRepository dictamenes;
    private final EventoSistemaRepository eventosSistema;
    private final PasswordEncoder encoder;

    public CuentaFamiliaService(FamiliaService familiaService, FamiliaRepository familias,
                                UsuarioRepository usuarios, DictamenIdoneidadRepository dictamenes,
                                EventoSistemaRepository eventosSistema, PasswordEncoder encoder) {
        this.familiaService = familiaService;
        this.familias = familias;
        this.usuarios = usuarios;
        this.dictamenes = dictamenes;
        this.eventosSistema = eventosSistema;
        this.encoder = encoder;
    }

    // =====================================================================
    //  Registro con acceso
    // =====================================================================

    /** Si la solicitud publica trae contrasena, la familia pidio su acceso. */
    public boolean pideCuenta(Map<String, Object> datos) {
        return !texto(datos.get("clave")).isEmpty() || !texto(datos.get("clave_confirmacion")).isEmpty();
    }

    /** Campos del acceso con problemas: el correo es el usuario y la clave debe ser razonable. */
    public List<String> validarCuenta(Map<String, Object> datos) {
        List<String> malos = new ArrayList<>();
        String correo = texto(datos.get("correo"));
        if (correo.isEmpty() || !correo.matches(CORREO) || correo.length() > 120) malos.add("correo");
        String clave = texto(datos.get("clave"));
        if (clave.length() < 8 || clave.length() > 72
                || !clave.matches(".*[A-Za-zÁÉÍÓÚáéíóúÑñ].*") || !clave.matches(".*\\d.*")) {
            malos.add("clave");
        }
        if (!clave.equals(texto(datos.get("clave_confirmacion")))) malos.add("clave_confirmacion");
        return malos;
    }

    public boolean correoEnUso(Map<String, Object> datos) {
        return usuarios.findByUsername(usuarioDe(datos)).isPresent();
    }

    /** Crea la solicitud y su acceso en una sola transaccion: o quedan las dos, o ninguna. */
    @Transactional
    public FamiliaSolicitante crearConCuenta(Map<String, Object> datos) {
        FamiliaSolicitante f = familiaService.crear(datos, null);
        String usuario = usuarioDe(datos);
        usuarios.save(new Usuario(usuario, encoder.encode(texto(datos.get("clave"))), Rol.FAMILIA,
                f.getNombreFamilia()));
        f.setCuentaUsuario(usuario);
        familias.save(f);
        familiaService.registrar(f, TipoEvento.MODIFICACION,
                "Acceso en línea creado para que la familia siga su solicitud.", "Familia solicitante", "PUBLICO");
        // La auditoria del Administrador identifica la cuenta por la solicitud, no por el correo.
        eventosSistema.save(new EventoSistema("ALTA_USUARIO", "USUARIO", f.getNumeroSolicitud(),
                "AUTORREGISTRO", "PUBLICO"));
        return f;
    }

    private static String usuarioDe(Map<String, Object> datos) {
        return texto(datos.get("correo")).toLowerCase(Locale.ROOT);
    }

    // =====================================================================
    //  Panel "Mi proceso"
    // =====================================================================

    @Transactional(readOnly = true)
    public Optional<Map<String, Object>> miProceso(Usuario usuario) {
        return familias.findFirstByCuentaUsuario(usuario.getUsername()).map(this::panel);
    }

    private Map<String, Object> panel(FamiliaSolicitante f) {
        Optional<DictamenIdoneidad> dictamen = dictamenes.findFirstByFamiliaIdAndVigenteTrue(f.getId());
        EstadoFamilia estado = f.getEstado();
        boolean cerrada = estado == EstadoFamilia.CERRADA;
        boolean asignada = f.getTecnicoAsignado() != null && !f.getTecnicoAsignado().isBlank();
        boolean evaluando = estado == EstadoFamilia.EN_EVALUACION;
        boolean conResultado = estado == EstadoFamilia.IDONEA || estado == EstadoFamilia.NO_IDONEA
                || (cerrada && dictamen.isPresent());
        boolean idonea = dictamen.map(d -> d.getResultado().name().equals("IDONEA")).orElse(false);

        List<Map<String, Object>> pasos = new ArrayList<>();
        pasos.add(paso("Solicitud recibida", "hecho",
                "La recibimos el " + (f.getFechaCreacion() == null ? "" : f.getFechaCreacion().format(FECHA))
                        + " con el número " + f.getNumeroSolicitud() + "."));
        pasos.add(paso("Un técnico a cargo", asignada ? "hecho" : (cerrada ? "pendiente" : "actual"),
                asignada ? nombreTecnico(f) + " del Equipo Técnico atiende tu solicitud."
                        : "Tu solicitud está guardada; se asignará en cuanto haya un técnico disponible."));
        pasos.add(paso("Evaluación", conResultado ? "hecho" : (evaluando ? "actual" : "pendiente"),
                evaluando ? "El equipo realiza entrevistas, visitas y valoraciones. Te contactará para coordinarlas."
                        : conResultado ? "La evaluación de tu familia terminó."
                        : "Comienza cuando el técnico revise tu solicitud y te contacte."));
        String textoResultado;
        if (!conResultado) {
            textoResultado = "Al terminar la evaluación verás aquí el resultado.";
        } else if (idonea) {
            textoResultado = "Tu familia fue declarada idónea el "
                    + dictamen.get().getFechaIdoneidad().format(FECHA) + ".";
        } else {
            textoResultado = "Por ahora no es posible continuar con la solicitud. Tu técnico te explicará los motivos "
                    + "y las opciones que tienes.";
        }
        pasos.add(paso("Resultado de la evaluación", conResultado ? "hecho" : "pendiente", textoResultado));
        if (idonea && !cerrada) {
            long dias = ChronoUnit.DAYS.between(dictamen.get().getFechaIdoneidad(), LocalDate.now());
            pasos.add(paso("En lista de espera", "actual",
                    "Esperas desde hace " + dias + (dias == 1 ? " día" : " días") + ". Cuando el equipo identifique "
                            + "a un niño, niña o adolescente con quien tu familia pueda ser compatible, te contactará. "
                            + "La decisión siempre la toman personas, pensando primero en el menor."));
        } else {
            pasos.add(paso("En lista de espera", conResultado && !idonea ? "no-aplica" : "pendiente",
                    conResultado && !idonea ? "No aplica para esta solicitud."
                            : "Las familias idóneas esperan aquí a que el equipo proponga un encuentro."));
        }

        Map<String, Object> m = new LinkedHashMap<>();
        m.put("numeroSolicitud", f.getNumeroSolicitud());
        m.put("familia", f.getNombreFamilia());
        m.put("fechaRegistro", f.getFechaCreacion() == null ? "" : f.getFechaCreacion().format(FECHA));
        m.put("estado", estado.name());
        m.put("estadoEtiqueta", estado.getEtiqueta());
        m.put("cerrada", cerrada);
        m.put("tecnico", asignada ? nombreTecnico(f) : "");
        m.put("pasos", pasos);
        m.put("siguientePaso", siguiente(cerrada, asignada, evaluando, conResultado, idonea));

        Map<String, Object> datos = new LinkedHashMap<>();
        datos.put("modalidad", "acogimiento_familiar".equals(f.getModalidadSolicitada())
                ? "Acogimiento familiar" : "Adopción");
        datos.put("rangoEdad", f.getEdadMinima() + " a " + f.getEdadMaxima() + " años");
        datos.put("sexo", BusquedaFamiliasService.etiquetaSexoPreferencia(f.getSexoPreferencia()));
        datos.put("aceptaHermanos", "si".equals(f.getAceptaHermanos()) ? "Sí" : "No");
        datos.put("aceptaNecesidades", "si".equals(f.getAceptaNecesidades()) ? "Sí" : "No");
        datos.put("residencia", (texto(f.getDistritoResidencia()) + ", " + texto(f.getProvinciaResidencia())));
        datos.put("telefono", texto(f.getTelefono()));
        datos.put("correo", texto(f.getCorreo()));
        m.put("datos", datos);

        List<Map<String, Object>> historial = new ArrayList<>();
        for (EventoFamilia ev : familiaService.historial(f)) {
            String texto = paraLaFamilia(ev);
            if (texto == null) continue;
            Map<String, Object> h = new LinkedHashMap<>();
            h.put("fecha", ev.getFechaHora().format(FECHA_HORA));
            h.put("texto", texto);
            h.put("quien", quien(ev.getRol()));
            historial.add(h);
        }
        m.put("historial", historial);
        return m;
    }

    private String nombreTecnico(FamiliaSolicitante f) {
        return usuarios.findByUsername(f.getTecnicoAsignado())
                .map(Usuario::getNombreCompleto).orElse("Un técnico");
    }

    private static String siguiente(boolean cerrada, boolean asignada, boolean evaluando,
                                    boolean conResultado, boolean idonea) {
        if (cerrada) return "Tu solicitud está cerrada. Si crees que es un error o quieres retomarla, comunícate con el Equipo Técnico.";
        if (!asignada) return "No tienes que hacer nada por ahora: te avisaremos cuando un técnico tome tu solicitud.";
        if (!evaluando && !conResultado) return "Tu técnico revisará tu solicitud y te contactará para orientarte sobre los documentos y las entrevistas.";
        if (evaluando) return "Ten a mano los documentos que te pidan y asiste a las entrevistas y visitas que coordine tu técnico.";
        if (idonea) return "Mantén actualizados tus datos de contacto: el equipo te llamará cuando haya una propuesta.";
        return "Tu técnico se comunicará contigo para explicarte el resultado.";
    }

    /** Traduce el historial interno a lo que la familia necesita saber. Null = no se muestra. */
    private static String paraLaFamilia(EventoFamilia ev) {
        String d = ev.getDescripcion() == null ? "" : ev.getDescripcion();
        return switch (ev.getTipo()) {
            case CREACION -> "Recibimos tu solicitud.";
            case CAMBIO_ESTADO -> d.startsWith("Estado: ") ? "Tu solicitud cambió de estado: "
                    + d.substring(8).replace("->", "→") + "." : "Tu solicitud cambió de estado.";
            case DICTAMEN -> "Se registró el resultado de la evaluación de tu familia.";
            case MODIFICACION -> d.contains("asignada al Técnico") ? "Un técnico del equipo quedó a cargo de tu solicitud."
                    : d.startsWith("Acceso en línea") ? "Creaste tu acceso en línea."
                    : d.startsWith("Reapertura") || d.contains("reabr") ? "Tu solicitud fue reabierta."
                    : "Se actualizaron los datos de tu solicitud.";
            default -> null;   // consultas internas, documentos, busquedas: no son de la familia
        };
    }

    private static String quien(String rol) {
        if ("PUBLICO".equals(rol)) return "Tu familia";
        if ("SISTEMA".equals(rol)) return "Sistema";
        return "Equipo Técnico";
    }

    private static Map<String, Object> paso(String titulo, String estado, String texto) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("titulo", titulo);
        m.put("estado", estado);
        m.put("texto", texto);
        return m;
    }

    private static String texto(Object v) {
        return v == null ? "" : v.toString().trim();
    }
}
