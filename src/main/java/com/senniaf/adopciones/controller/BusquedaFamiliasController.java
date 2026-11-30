package com.senniaf.adopciones.controller;

import com.senniaf.adopciones.model.Usuario;
import com.senniaf.adopciones.service.BusquedaFamiliasService;
import com.senniaf.adopciones.service.BusquedaFamiliasService.BusquedaRechazada;
import com.senniaf.adopciones.service.BusquedaFamiliasService.Criterios;
import com.senniaf.adopciones.service.BusquedaFamiliasService.Orden;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.function.Supplier;

/**
 * HU-08 (Sprints 9 y 10): familias compatibles con un menor.
 *
 * Bajo /api/tecnico/**: solo el Equipo Tecnico. El Juez, el Administrador y
 * las familias reciben 403 (SecurityConfig).
 */
@RestController
public class BusquedaFamiliasController {

    private final BusquedaFamiliasService busqueda;

    public BusquedaFamiliasController(BusquedaFamiliasService busqueda) {
        this.busqueda = busqueda;
    }

    /**
     * HU-08.1 a HU-08.4. Los filtros vienen encendidos; ?hermanos=false los
     * apaga uno por uno. ?orden=cercania cambia el orden.
     *
     *   200  {criteriosAplicados, avisos, descartadas, total, familias[{razones...}], busquedaId}
     *   404  no existe el expediente
     *   409  el menor no esta Declarado adoptable o el expediente esta cerrado
     */
    @GetMapping("/api/tecnico/expedientes/{numero}/familias-compatibles")
    public ResponseEntity<Map<String, Object>> buscar(@PathVariable String numero,
                                                      @RequestParam(defaultValue = "true") boolean sexo,
                                                      @RequestParam(defaultValue = "true") boolean hermanos,
                                                      @RequestParam(defaultValue = "true") boolean necesidades,
                                                      @RequestParam(required = false) String orden,
                                                      @AuthenticationPrincipal Usuario usuario) {
        Criterios c = new Criterios(sexo, hermanos, necesidades, Orden.de(orden));
        return responder(() -> busqueda.buscar(numero, c, usuario));
    }

    /** HU-08.4: historial de busquedas del menor. */
    @GetMapping("/api/tecnico/expedientes/{numero}/busquedas")
    public ResponseEntity<Map<String, Object>> historial(@PathVariable String numero) {
        return responder(() -> busqueda.historial(numero));
    }

    /**
     * HU-08.5: ficha resumida de una familia candidata para este menor.
     *   409  si la familia no esta en espera o no es compatible con los filtros pedidos
     */
    @GetMapping("/api/tecnico/expedientes/{numero}/familias-compatibles/{solicitud}")
    public ResponseEntity<Map<String, Object>> ficha(@PathVariable String numero,
                                                     @PathVariable String solicitud,
                                                     @RequestParam(defaultValue = "true") boolean sexo,
                                                     @RequestParam(defaultValue = "true") boolean hermanos,
                                                     @RequestParam(defaultValue = "true") boolean necesidades,
                                                     @AuthenticationPrincipal Usuario usuario) {
        Criterios c = new Criterios(sexo, hermanos, necesidades, Orden.ESPERA);
        return responder(() -> busqueda.ficha(numero, solicitud, c, usuario));
    }

    private ResponseEntity<Map<String, Object>> responder(Supplier<Map<String, Object>> accion) {
        try {
            return ResponseEntity.ok(accion.get());
        } catch (BusquedaRechazada ex) {
            HttpStatus codigo = ex.getMotivo() == BusquedaFamiliasService.Motivo.NO_ENCONTRADO
                    ? HttpStatus.NOT_FOUND : HttpStatus.CONFLICT;
            return ResponseEntity.status(codigo).body(Map.of("error", ex.getMessage()));
        }
    }
}
