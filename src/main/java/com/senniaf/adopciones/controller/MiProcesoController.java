package com.senniaf.adopciones.controller;

import com.senniaf.adopciones.model.Usuario;
import com.senniaf.adopciones.service.CuentaFamiliaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Sprint 10 · panel de la familia. Bajo /api/familia/**: solo el rol FAMILIA
 * (SecurityConfig), y cada familia solo recibe su propia solicitud, la que
 * corresponde al usuario del token. No hay parametro de numero de solicitud
 * que se pueda cambiar para ver la de otra familia.
 */
@RestController
public class MiProcesoController {

    private final CuentaFamiliaService cuentas;

    public MiProcesoController(CuentaFamiliaService cuentas) {
        this.cuentas = cuentas;
    }

    @GetMapping("/api/familia/mi-proceso")
    public ResponseEntity<Map<String, Object>> miProceso(@AuthenticationPrincipal Usuario usuario) {
        return cuentas.miProceso(usuario)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Tu cuenta no tiene una solicitud asociada. Comunícate con el Equipo Técnico.")));
    }
}
