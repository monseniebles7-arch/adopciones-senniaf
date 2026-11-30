package com.senniaf.adopciones.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.senniaf.adopciones.dto.LoginRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Pruebas de la API del Sprint 10 (cierre del MVP):
 *   HU-08.2 Refinar la busqueda por sexo, hermanos y necesidades.
 *   HU-08.3 Orden de los resultados y razon de cada coincidencia.
 *   HU-08.4 Registro de cada busqueda.
 *   HU-08.5 Ficha resumida de la familia candidata.
 *   Registro y panel de las familias ("Mi proceso").
 *
 * Base propia y limite de envios alto: el autorregistro se usa varias veces
 * y no debe chocar con el limite por conexion que prueban otras clases.
 */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:pruebas_sprint10;DB_CLOSE_DELAY=-1",
        "app.documentos.ruta=./target/documentos-prueba",
        "app.solicitudes.tiempo-minimo-segundos=1",
        "app.solicitudes.limite-envios=100"
})
@AutoConfigureMockMvc
class Sprint10ApiIntegrationTest {

    private static final AtomicInteger SECUENCIA = new AtomicInteger(1);
    private static final String OBSERVACION = "Audiencia ante el Juzgado de Niñez y Adolescencia de Panamá.";
    private static final String CLAVE_FAMILIA = "Familia2026";

    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper json;

    // ---------------------------------------------------------- utilidades

    private String token(String usuario, String clave) throws Exception {
        String cuerpo = mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(new LoginRequest(usuario, clave))))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        return "Bearer " + json.readTree(cuerpo).get("token").asText();
    }

    private String admin() throws Exception { return token("admin", "Admin123!"); }
    private String tecnico() throws Exception { return token("tecnico1", "Tecnico123!"); }
    private String juez() throws Exception { return token("juez1", "Juez123!"); }

    private ResultActions json(String metodo, String ruta, String token, Object cuerpo) throws Exception {
        var peticion = switch (metodo) {
            case "POST" -> post(ruta);
            case "PATCH" -> patch(ruta);
            default -> get(ruta);
        };
        if (token != null) peticion.header("Authorization", token);
        if (cuerpo != null) {
            peticion.contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(cuerpo));
        }
        return mvc.perform(peticion);
    }

    private JsonNode leer(ResultActions r) throws Exception {
        return json.readTree(r.andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8));
    }

    /** Menor Declarado adoptable con el perfil indicado. */
    private String menorAdoptable(int anios, String sexo, String hermanos, Integer cuantos,
                                  String necesidades) throws Exception {
        LocalDate nacimiento = LocalDate.now().minusYears(anios).minusMonths(2);
        Map<String, Object> d = new HashMap<>();
        d.put("nombres", "Menor");
        d.put("apellidos", "Sprint Diez");
        d.put("sexo", sexo);
        d.put("fecha_nacimiento", nacimiento.toString());
        d.put("tipo_documento", "certificado_nacimiento");
        d.put("numero_documento", "10-100-" + SECUENCIA.getAndIncrement());
        d.put("provincia_nacimiento", "Panamá");
        d.put("distrito_nacimiento", "Panamá");
        d.put("fecha_ingreso", nacimiento.plusMonths(1).toString());
        d.put("modalidad_acogida", "centro_acogimiento");
        d.put("autoridad_remitente", "juzgado_ninez");
        d.put("motivo_ingreso", "negligencia");
        d.put("hermanos", hermanos);
        if (cuantos != null) d.put("hermanos_cantidad", cuantos);
        d.put("necesidades_especiales", necesidades);
        if ("si".equals(necesidades)) d.put("detalle_necesidades", "Terapia de lenguaje semanal.");
        d.put("declaracion_autorizacion", true);
        d.put("declaracion_trazabilidad", true);
        String numero = leer(json("POST", "/api/tecnico/expedientes", tecnico(), d)
                .andExpect(status().isCreated())).get("numeroExpediente").asText();

        json("PATCH", "/api/juez/expedientes/" + numero + "/estado-juridico", juez(),
                Map.of("etapa", "EN_PROCESO_JUDICIAL", "observacion", OBSERVACION))
                .andExpect(status().isOk());
        MockMultipartFile pdf = new MockMultipartFile("archivo", "resolucion.pdf", "application/pdf",
                "%PDF-1.4 resolucion de prueba".getBytes(StandardCharsets.US_ASCII));
        mvc.perform(multipart("/api/juez/expedientes/" + numero + "/declaracion-adoptabilidad")
                        .file(pdf)
                        .param("observacion", OBSERVACION)
                        .param("resolucion_numero", "RES-" + numero)
                        .param("resolucion_fecha", LocalDate.now().minusDays(3).toString())
                        .param("resolucion_juzgado", "Juzgado Primero de Ninez y Adolescencia de Panama")
                        .header("Authorization", juez()))
                .andExpect(status().isOk());
        return numero;
    }

    private Map<String, Object> datosFamilia(int min, int max, String sexo, String hermanos, String necesidades) {
        Map<String, Object> d = new HashMap<>();
        d.put("nombres", "Familia");
        d.put("apellidos", "Diez " + SECUENCIA.get());
        d.put("tipo_documento", "cedula");
        d.put("numero_documento", "10-800-" + SECUENCIA.getAndIncrement());
        d.put("fecha_nacimiento", "1983-06-20");
        d.put("ocupacion", "Enfermera");
        d.put("telefono", "6111-2222");
        d.put("tiene_segundo", "no");
        d.put("estado_civil", "casado");
        d.put("provincia_residencia", "Panamá");
        d.put("distrito_residencia", "San Miguelito");
        d.put("direccion", "Calle privada de prueba, casa 10");
        d.put("tipo_vivienda", "propia");
        d.put("habitaciones", 3);
        d.put("personas_hogar", 2);
        d.put("tiene_hijos", "no");
        d.put("ingreso_rango", "1000_2000");
        d.put("fuente_ingreso", "empleo");
        d.put("modalidad_solicitada", "adopcion");
        d.put("edad_minima", min);
        d.put("edad_maxima", max);
        d.put("sexo_preferencia", sexo);
        d.put("acepta_hermanos", hermanos);
        d.put("acepta_necesidades", necesidades);
        if ("si".equals(necesidades)) d.put("detalle_aceptacion", "Podemos acompañar terapias semanales.");
        d.put("motivacion", "Queremos dar un hogar estable y amoroso.");
        d.put("declaracion_veracidad", true);
        d.put("declaracion_requisitos", true);
        d.put("declaracion_trazabilidad", true);
        return d;
    }

    /** Familia registrada por el Tecnico y declarada idonea. */
    private String familiaIdonea(int min, int max, String sexo, String hermanos, String necesidades) throws Exception {
        String t = tecnico();
        String numero = leer(json("POST", "/api/tecnico/familias", t, datosFamilia(min, max, sexo, hermanos, necesidades))
                .andExpect(status().isCreated())).get("numeroSolicitud").asText();
        dictaminar(numero, t);
        return numero;
    }

    private void dictaminar(String numero, String t) throws Exception {
        json("PATCH", "/api/tecnico/familias/" + numero + "/estado", t, Map.of("estado", "EN_EVALUACION"))
                .andExpect(status().isOk());
        json("POST", "/api/tecnico/familias/" + numero + "/dictamen", t,
                Map.of("resultado", "IDONEA",
                       "observacion", "Evaluación psicosocial y socioeconómica completa del hogar."))
                .andExpect(status().isCreated());
    }

    private List<String> numeros(JsonNode respuesta) {
        List<String> lista = new ArrayList<>();
        respuesta.get("familias").forEach(f -> lista.add(f.get("numeroSolicitud").asText()));
        return lista;
    }

    private String buscar(String numero, String consulta) {
        return "/api/tecnico/expedientes/" + numero + "/familias-compatibles" + (consulta == null ? "" : "?" + consulta);
    }

    /** Envia una solicitud publica con acceso y devuelve el correo usado. */
    private String registrarFamiliaConAcceso(Map<String, Object> extra) throws Exception {
        String tokenForm = json.readTree(mvc.perform(get("/api/solicitudes/familias/token"))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8)).get("token").asText();
        String correo = "familia" + SECUENCIA.getAndIncrement() + "@correo.test";
        Map<String, Object> d = datosFamilia(3, 9, "indistinto", "si", "no");
        d.put("correo", correo);
        d.put("clave", CLAVE_FAMILIA);
        d.put("clave_confirmacion", CLAVE_FAMILIA);
        d.put("website", "");
        d.put("form_token", tokenForm);
        d.putAll(extra);
        Thread.sleep(1100);
        json("POST", "/api/solicitudes/familias", null, d)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accesoCreado").value(true));
        return correo;
    }

    // ------------------------------------------------------------- HU-08.2

    @Test
    @DisplayName("HU-08.2: el sexo filtra a la familia que prefiere el otro; indistinto y coincidente pasan")
    void filtroPorSexo() throws Exception {
        String menor = menorAdoptable(6, "F", "no", null, "no");
        String prefiereNina = familiaIdonea(4, 8, "F", "si", "no");
        String indistinta = familiaIdonea(4, 8, "indistinto", "si", "no");
        String prefiereNino = familiaIdonea(4, 8, "M", "si", "no");

        JsonNode r = leer(json("GET", buscar(menor, null), tecnico(), null).andExpect(status().isOk()));
        List<String> encontradas = numeros(r);
        assertTrue(encontradas.containsAll(List.of(prefiereNina, indistinta)), encontradas.toString());
        assertFalse(encontradas.contains(prefiereNino), encontradas.toString());
        assertTrue(r.get("descartadas").get("sexo").asInt() >= 1);

        // Apagado, el filtro deja pasar a todas y lo avisa.
        JsonNode sinFiltro = leer(json("GET", buscar(menor, "sexo=false"), tecnico(), null));
        assertTrue(numeros(sinFiltro).contains(prefiereNino));
        assertTrue(sinFiltro.get("avisos").toString().contains("sexo"));
    }

    @Test
    @DisplayName("HU-08.2: un menor con hermanos solo encuentra familias que aceptan grupos de hermanos")
    void filtroPorHermanos() throws Exception {
        String menor = menorAdoptable(9, "M", "si", 2, "no");
        String acepta = familiaIdonea(8, 12, "indistinto", "si", "no");
        String noAcepta = familiaIdonea(8, 12, "indistinto", "no", "no");

        JsonNode r = leer(json("GET", buscar(menor, null), tecnico(), null).andExpect(status().isOk()));
        assertTrue(numeros(r).contains(acepta));
        assertFalse(numeros(r).contains(noAcepta));
        assertTrue(r.get("criteriosAplicados").toString().contains("Con hermanos"));

        JsonNode apagado = leer(json("GET", buscar(menor, "hermanos=false"), tecnico(), null));
        assertTrue(numeros(apagado).contains(noAcepta));
        assertTrue(apagado.get("avisos").toString().contains("hermanos"));
    }

    @Test
    @DisplayName("HU-08.2: un menor con necesidades especiales solo encuentra familias que pueden atenderlas")
    void filtroPorNecesidades() throws Exception {
        String menor = menorAdoptable(11, "F", "no", null, "si");
        String puede = familiaIdonea(10, 13, "indistinto", "no", "si");
        String noPuede = familiaIdonea(10, 13, "indistinto", "no", "no");

        JsonNode r = leer(json("GET", buscar(menor, null), tecnico(), null).andExpect(status().isOk()));
        assertTrue(numeros(r).contains(puede));
        assertFalse(numeros(r).contains(noPuede));
    }

    // ------------------------------------------------------------- HU-08.3

    @Test
    @DisplayName("HU-08.3: cada coincidencia explica por qué, y el orden por cercanía de edad cambia el orden")
    void razonesYOrden() throws Exception {
        String menor = menorAdoptable(14, "M", "no", null, "no");
        String amplia = familiaIdonea(5, 17, "indistinto", "no", "no");   // idonea primero, centro 11
        String centrada = familiaIdonea(13, 15, "M", "no", "no");          // centro 14

        JsonNode espera = leer(json("GET", buscar(menor, null), tecnico(), null).andExpect(status().isOk()));
        List<String> ordenEspera = numeros(espera);
        assertTrue(ordenEspera.indexOf(amplia) < ordenEspera.indexOf(centrada), ordenEspera.toString());

        JsonNode cercania = leer(json("GET", buscar(menor, "orden=cercania"), tecnico(), null));
        List<String> ordenCercania = numeros(cercania);
        assertTrue(ordenCercania.indexOf(centrada) < ordenCercania.indexOf(amplia), ordenCercania.toString());
        assertEquals("CERCANIA", cercania.get("orden").asText());

        JsonNode primera = cercania.get("familias").get(ordenCercania.indexOf(centrada));
        String razones = primera.get("razones").toString();
        assertTrue(razones.contains("Acepta de 13 a 15"), razones);
        assertTrue(razones.contains("como este menor"), razones);
        assertTrue(razones.contains("lista de espera"), razones);
    }

    // ------------------------------------------------------------- HU-08.4

    @Test
    @DisplayName("HU-08.4: cada búsqueda queda registrada con criterios, autor y resultado, también en el historial y la auditoría")
    void busquedaRegistrada() throws Exception {
        String menor = menorAdoptable(5, "F", "no", null, "no");
        String familia = familiaIdonea(4, 6, "indistinto", "si", "no");

        json("GET", buscar(menor, null), tecnico(), null).andExpect(status().isOk());
        json("GET", buscar(menor, "orden=cercania&sexo=false"), tecnico(), null).andExpect(status().isOk());

        JsonNode h = leer(json("GET", "/api/tecnico/expedientes/" + menor + "/busquedas", tecnico(), null)
                .andExpect(status().isOk()));
        assertEquals(2, h.get("total").asInt());
        JsonNode ultima = h.get("busquedas").get(0);
        assertEquals("CERCANIA", ultima.get("orden").asText());
        assertEquals("tecnico1", ultima.get("usuario").asText());
        assertTrue(ultima.get("resultados").toString().contains(familia));
        assertTrue(h.get("busquedas").get(1).get("criterios").asText().contains("Sexo: niña"));

        json("GET", "/api/expedientes/" + menor + "/historial", tecnico(), null)
                .andExpect(jsonPath("$[*].tipo", hasItem("BUSQUEDA_FAMILIAS")));
        json("GET", "/api/admin/auditoria?tipo=BUSQUEDA_FAMILIAS", admin(), null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.contenido[*].referencia", hasItem(menor)))
                .andExpect(jsonPath("$.contenido[0].accion").value("Búsqueda de familias compatibles"));
    }

    @Test
    @DisplayName("HU-08.4: el historial de búsquedas es solo del Equipo Técnico (Juez y Administrador: 403)")
    void historialBusquedasPermisos() throws Exception {
        String menor = menorAdoptable(5, "M", "no", null, "no");
        json("GET", "/api/tecnico/expedientes/" + menor + "/busquedas", juez(), null).andExpect(status().isForbidden());
        json("GET", "/api/tecnico/expedientes/" + menor + "/busquedas", admin(), null).andExpect(status().isForbidden());
        json("GET", "/api/tecnico/expedientes/EXP-NO-EXISTE/busquedas", tecnico(), null).andExpect(status().isNotFound());
    }

    // ------------------------------------------------------------- HU-08.5

    @Test
    @DisplayName("HU-08.5: la ficha resumida trae lo necesario para proponer y nada de identidad, ingresos ni dirección")
    void fichaResumida() throws Exception {
        String menor = menorAdoptable(7, "F", "no", null, "no");
        String familia = familiaIdonea(5, 9, "indistinto", "si", "no");

        JsonNode f = leer(json("GET", buscar(menor, null).replace("?", "") + "/" + familia, tecnico(), null)
                .andExpect(status().isOk()));
        assertEquals(familia, f.get("numeroSolicitud").asText());
        assertEquals("Idónea", f.get("dictamen").get("resultado").asText());
        assertTrue(f.get("integrantes").get(0).get("edad").asText().endsWith("años"));
        assertEquals("San Miguelito", f.get("hogar").get("distrito").asText());
        assertTrue(f.get("razones").toString().contains("Acepta de 5 a 9"));
        String todo = f.toString();
        assertFalse(todo.contains("10-800-"), "No debe incluir el documento de identidad");
        assertFalse(todo.contains("1000_2000"), "No debe incluir el ingreso");
        assertFalse(todo.contains("Calle privada"), "No debe incluir la dirección exacta");
        assertFalse(todo.contains("6111-2222"), "No debe incluir el teléfono");

        json("GET", "/api/familias/" + familia + "/historial", tecnico(), null)
                .andExpect(jsonPath("$[*].descripcion", hasItem(containsString("familia candidata"))));
    }

    @Test
    @DisplayName("HU-08.5: la ficha de una familia que no es compatible o no está en espera responde 409; inexistente, 404")
    void fichaNoCompatible() throws Exception {
        String menor = menorAdoptable(16, "M", "no", null, "no");
        String fueraDeRango = familiaIdonea(0, 4, "indistinto", "si", "no");
        String sinDictamen = leer(json("POST", "/api/tecnico/familias", tecnico(),
                datosFamilia(15, 17, "indistinto", "si", "no"))).get("numeroSolicitud").asText();
        String base = "/api/tecnico/expedientes/" + menor + "/familias-compatibles/";

        json("GET", base + fueraDeRango, tecnico(), null)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error", containsString("no es compatible")));
        json("GET", base + sinDictamen, tecnico(), null)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error", containsString("lista de espera")));
        json("GET", base + "FAM-NO-EXISTE", tecnico(), null).andExpect(status().isNotFound());
        json("GET", base + fueraDeRango, juez(), null).andExpect(status().isForbidden());
    }

    // ------------------------------------------------- Panel de la familia

    @Test
    @DisplayName("Familias: se registran con acceso, entran con su correo y ven su propia solicitud")
    void registroYPanelDeLaFamilia() throws Exception {
        String correo = registrarFamiliaConAcceso(Map.of());

        String login = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(new LoginRequest(correo, CLAVE_FAMILIA))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rol").value("FAMILIA"))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        String t = "Bearer " + json.readTree(login).get("token").asText();

        JsonNode p = leer(json("GET", "/api/familia/mi-proceso", t, null).andExpect(status().isOk()));
        assertTrue(p.get("numeroSolicitud").asText().startsWith("FAM-"));
        assertEquals("REGISTRADA", p.get("estado").asText());
        assertEquals(5, p.get("pasos").size());
        assertEquals("hecho", p.get("pasos").get(0).get("estado").asText());
        assertEquals("hecho", p.get("pasos").get(1).get("estado").asText(), "Hay un técnico: queda asignada");
        assertTrue(p.get("tecnico").asText().length() > 0);
        assertFalse(p.toString().contains("tecnico1"), "La familia ve el nombre del técnico, no su usuario");
    }

    @Test
    @DisplayName("Familias: con dictamen Idónea el panel muestra la lista de espera sin su lugar ni la fundamentación")
    void panelConDictamen() throws Exception {
        String correo = registrarFamiliaConAcceso(Map.of());
        String t = token(correo, CLAVE_FAMILIA);
        String numero = leer(json("GET", "/api/familia/mi-proceso", t, null)).get("numeroSolicitud").asText();
        // La consulta del Tecnico deja una linea interna que la familia no debe ver.
        json("GET", "/api/familias/" + numero, tecnico(), null).andExpect(status().isOk());
        dictaminar(numero, tecnico());

        JsonNode p = leer(json("GET", "/api/familia/mi-proceso", t, null).andExpect(status().isOk()));
        assertEquals("IDONEA", p.get("estado").asText());
        JsonNode espera = p.get("pasos").get(4);
        assertEquals("actual", espera.get("estado").asText());
        assertFalse(espera.get("texto").asText().contains("lugar"));
        String todo = p.toString();
        assertFalse(todo.contains("Evaluación psicosocial"), "La fundamentación profesional no se muestra");
        assertFalse(todo.toLowerCase().contains("consulta"), "Las consultas internas no se muestran");
        assertTrue(p.get("historial").toString().contains("resultado de la evaluación"));
    }

    @Test
    @DisplayName("Familias: solo ven su panel; fichas, expedientes y búsquedas responden 403, y el personal no entra al panel")
    void permisosDeLaFamilia() throws Exception {
        String correo = registrarFamiliaConAcceso(Map.of());
        String t = token(correo, CLAVE_FAMILIA);

        json("GET", "/api/familias", t, null).andExpect(status().isForbidden());
        json("GET", "/api/expedientes", t, null).andExpect(status().isForbidden());
        json("GET", "/api/familias/lista-espera", t, null).andExpect(status().isForbidden());
        json("GET", "/api/tecnico/expedientes/EXP-2026-0001/familias-compatibles", t, null).andExpect(status().isForbidden());
        json("GET", "/api/admin/auditoria", t, null).andExpect(status().isForbidden());
        json("GET", "/api/familia/mi-proceso", tecnico(), null).andExpect(status().isForbidden());
        json("GET", "/api/familia/mi-proceso", null, null).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Familias: contraseña débil o distinta responde 400; un correo con acceso ya creado, 409")
    void validacionDelAcceso() throws Exception {
        String tokenForm = json.readTree(mvc.perform(get("/api/solicitudes/familias/token"))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8)).get("token").asText();
        Map<String, Object> d = datosFamilia(3, 9, "indistinto", "si", "no");
        d.put("correo", "debil" + SECUENCIA.getAndIncrement() + "@correo.test");
        d.put("clave", "corta");
        d.put("clave_confirmacion", "otra");
        d.put("website", "");
        d.put("form_token", tokenForm);
        Thread.sleep(1100);
        json("POST", "/api/solicitudes/familias", null, d)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos", hasItems("clave", "clave_confirmacion")));

        String correo = registrarFamiliaConAcceso(Map.of());
        String tokenForm2 = json.readTree(mvc.perform(get("/api/solicitudes/familias/token"))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8)).get("token").asText();
        Map<String, Object> repetida = datosFamilia(3, 9, "indistinto", "si", "no");
        repetida.put("correo", correo.toUpperCase());
        repetida.put("clave", CLAVE_FAMILIA);
        repetida.put("clave_confirmacion", CLAVE_FAMILIA);
        repetida.put("website", "");
        repetida.put("form_token", tokenForm2);
        Thread.sleep(1100);
        json("POST", "/api/solicitudes/familias", null, repetida)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.campos", hasItem("correo")));
    }

    @Test
    @DisplayName("Familias: el Administrador no puede crear cuentas de familia desde Crear usuario")
    void administradorNoCreaFamilias() throws Exception {
        json("POST", "/api/admin/usuarios", admin(), Map.of(
                "username", "familia.manual", "password", "Clave123!", "rol", "FAMILIA",
                "nombreCompleto", "Familia manual", "habilitado", true))
                .andExpect(status().isBadRequest());
        json("GET", "/api/admin/usuarios", admin(), null)
                .andExpect(jsonPath("$[*].username", not(hasItem("familia.manual"))));
    }

    @Test
    @DisplayName("Seguridad: la consola H2 ya no es pública")
    void consolaH2Cerrada() throws Exception {
        mvc.perform(get("/h2-console/")).andExpect(status().isUnauthorized());
    }
}
