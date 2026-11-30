package com.senniaf.adopciones.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Sprint 10: con una base en la nube no se aceptan las claves de ejemplo del repositorio. */
class ConfiguracionSeguraTest {

    private static final String PROPIA = "una-clave-propia-de-mas-de-32-caracteres-xyz";

    @Test
    @DisplayName("Con la base H2 local las claves de ejemplo se aceptan (desarrollo)")
    void localAceptaEjemplos() {
        assertTrue(ConfiguracionSegura.revisar("jdbc:h2:file:./data/adopcionesdb",
                ConfiguracionSegura.JWT_EJEMPLO, ConfiguracionSegura.DOCUMENTOS_EJEMPLO).isEmpty());
    }

    @Test
    @DisplayName("Con PostgreSQL y las claves de ejemplo la aplicacion no arranca: pide las dos variables")
    void nubeRechazaEjemplos() {
        var problemas = ConfiguracionSegura.revisar("jdbc:postgresql://servidor:5432/senniaf",
                ConfiguracionSegura.JWT_EJEMPLO, ConfiguracionSegura.DOCUMENTOS_EJEMPLO);
        assertEquals(2, problemas.size());
        assertTrue(problemas.get(0).contains("JWT_SECRETO"));
        assertTrue(problemas.get(1).contains("DOCUMENTOS_CLAVE"));
    }

    @Test
    @DisplayName("Con PostgreSQL, una clave corta tampoco sirve; con claves propias, arranca")
    void nubeConClavesPropias() {
        assertEquals(1, ConfiguracionSegura.revisar("jdbc:postgresql://s/db", "corta", PROPIA).size());
        assertTrue(ConfiguracionSegura.revisar("jdbc:postgresql://s/db", PROPIA, PROPIA + "2").isEmpty());
    }
}
