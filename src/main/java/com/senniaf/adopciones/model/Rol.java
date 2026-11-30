package com.senniaf.adopciones.model;

/**
 * Roles definidos por HU-01: Administrador, Tecnico/Trabajador y Juez (usuario juridico).
 */
public enum Rol {
    ADMINISTRADOR,
    TECNICO,
    JUEZ,
    /**
     * Sprint 10: la familia solicitante que se registro desde la pagina de
     * inicio. Solo ve su propia solicitud (panel "Mi proceso"); nunca datos
     * de menores, de otras familias ni de busquedas.
     */
    FAMILIA
}
