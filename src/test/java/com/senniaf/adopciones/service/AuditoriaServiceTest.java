package com.senniaf.adopciones.service;

import com.senniaf.adopciones.model.EventoExpediente;
import com.senniaf.adopciones.model.EventoFamilia;
import com.senniaf.adopciones.model.EventoSistema;
import com.senniaf.adopciones.model.Expediente;
import com.senniaf.adopciones.model.FamiliaSolicitante;
import com.senniaf.adopciones.model.TipoEvento;
import com.senniaf.adopciones.repository.EventoExpedienteRepository;
import com.senniaf.adopciones.repository.EventoFamiliaRepository;
import com.senniaf.adopciones.repository.EventoSistemaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Sprint 10: la auditoria del Administrador tenia 10 % de cobertura. Estas
 * pruebas cubren como junta los tres historiales, los filtros, el orden y
 * la paginacion.
 */
class AuditoriaServiceTest {

    private AuditoriaService servicio;

    @BeforeEach
    void preparar() {
        EventoExpedienteRepository expedientes = mock(EventoExpedienteRepository.class);
        EventoFamiliaRepository familias = mock(EventoFamiliaRepository.class);
        EventoSistemaRepository sistema = mock(EventoSistemaRepository.class);

        Expediente e = new Expediente();
        e.setNumeroExpediente("EXP-2026-0001");
        FamiliaSolicitante f = new FamiliaSolicitante();
        f.setNumeroSolicitud("FAM-2026-0001");

        EventoExpediente ev1 = conFecha(new EventoExpediente(e, TipoEvento.CREACION, "Alta", "tecnico1", "TECNICO"),
                1L, LocalDateTime.of(2026, 11, 20, 9, 0));
        EventoExpediente ev2 = conFecha(new EventoExpediente(e, TipoEvento.BUSQUEDA_FAMILIAS, "Busqueda", "tecnico1", "TECNICO"),
                2L, LocalDateTime.of(2026, 11, 28, 10, 0));
        EventoFamilia ev3 = conFecha(new EventoFamilia(f, TipoEvento.DICTAMEN, "Idonea", "tecnico2", "TECNICO"),
                3L, LocalDateTime.of(2026, 11, 25, 15, 30));
        EventoSistema ev4 = conFecha(new EventoSistema("ALTA_USUARIO", "USUARIO", "juez2", "admin", "ADMINISTRADOR"),
                4L, LocalDateTime.of(2026, 11, 22, 8, 0));

        when(expedientes.findAll()).thenReturn(List.of(ev1, ev2));
        when(familias.findAll()).thenReturn(List.of(ev3));
        when(sistema.findAll()).thenReturn(List.of(ev4));
        servicio = new AuditoriaService(expedientes, familias, sistema);
    }

    private static <T> T conFecha(T evento, Long id, LocalDateTime fecha) {
        ReflectionTestUtils.setField(evento, "id", id);
        ReflectionTestUtils.setField(evento, "fechaHora", fecha);
        return evento;
    }

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> contenido(Map<String, Object> r) {
        return (List<Map<String, Object>>) r.get("contenido");
    }

    @Test
    @DisplayName("Junta expedientes, familias y sistema, del más reciente al más antiguo, con su acción en palabras")
    void juntaYOrdena() {
        Map<String, Object> r = servicio.buscar(null, null, null, null, null, 0, 25);
        assertEquals(4, r.get("total"));
        List<Map<String, Object>> filas = contenido(r);
        assertEquals("BUSQUEDA_FAMILIAS", filas.get(0).get("tipo"));
        assertEquals("Búsqueda de familias compatibles", filas.get(0).get("accion"));
        assertEquals("FAM-2026-0001", filas.get(1).get("referencia"));
        assertEquals("Creación de cuenta de usuario", filas.get(2).get("accion"));
        assertEquals("Creación del registro", filas.get(3).get("accion"));
    }

    @Test
    @DisplayName("Filtra por usuario (parcial, sin mayúsculas), tipo y entidad")
    void filtros() {
        assertEquals(2, servicio.buscar("TECNICO1", null, null, null, null, 0, 25).get("total"));
        assertEquals(1, servicio.buscar(null, "dictamen", null, null, null, 0, 25).get("total"));
        assertEquals(1, servicio.buscar(null, null, "usuario", null, null, 0, 25).get("total"));
        assertEquals(0, servicio.buscar("nadie", null, null, null, null, 0, 25).get("total"));
    }

    @Test
    @DisplayName("Filtra por rango de fechas, con los dos extremos incluidos")
    void rangoDeFechas() {
        Map<String, Object> r = servicio.buscar(null, null, null,
                LocalDate.of(2026, 11, 22), LocalDate.of(2026, 11, 25), 0, 25);
        assertEquals(2, r.get("total"));
    }

    @Test
    @DisplayName("Pagina el resultado y corrige páginas y tamaños fuera de rango")
    void paginacion() {
        Map<String, Object> r = servicio.buscar(null, null, null, null, null, 1, 3);
        assertEquals(2, r.get("totalPaginas"));
        assertEquals(1, contenido(r).size());

        Map<String, Object> raro = servicio.buscar(null, null, null, null, null, -4, 0);
        assertEquals(0, raro.get("pagina"));
        assertEquals(1, raro.get("tamano"));
        assertEquals(4, raro.get("totalPaginas"));

        assertEquals(0, contenido(servicio.buscar(null, null, null, null, null, 9, 25)).size());
    }
}
