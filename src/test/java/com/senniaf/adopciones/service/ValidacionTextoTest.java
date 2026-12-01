package com.senniaf.adopciones.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.Random;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * ValidacionTexto reemplaza expresiones regulares lentas (SonarCloud java:S8786).
 * Estas pruebas comprueban que acepta y rechaza exactamente lo mismo que las
 * expresiones originales, y que un texto enorme ya no la hace tardar.
 */
class ValidacionTextoTest {

    /** Las expresiones que se reemplazaron, tal como estaban. */
    private static final String CORREO_ORIGINAL = "^[^@\\s]+@[^@\\s]+\\.[^@\\s]{2,}$";

    private static boolean claveOriginal(String clave) {
        return clave.matches(".*[A-Za-zÁÉÍÓÚáéíóúÑñ].*") && clave.matches(".*\\d.*"); // NOSONAR
    }

    /** Caracteres que importan a las dos validaciones, más algunos comunes. */
    private static final char[] ALFABETO = {
            'a', 'Z', 'ñ', 'Á', 'é', 'x', '0', '7', '@', '.', '.', '-', '_', '+',
            ' ', '\t', '\n', '\r', '\u000B', '\f', '\u0085', ' ', ' ', ' ', '#', 'ü'
    };

    private static String aleatorio(Random r, int max) {
        int largo = r.nextInt(max + 1);
        StringBuilder sb = new StringBuilder(largo);
        for (int i = 0; i < largo; i++) sb.append(ALFABETO[r.nextInt(ALFABETO.length)]);
        return sb.toString();
    }

    @Test
    @DisplayName("Correo: casos conocidos")
    void correoCasosConocidos() {
        for (String bueno : new String[]{"familia.demo@senniaf.test", "a@b.cd", "a@b.c.d", "x@y.co.pa",
                "a.b@c.de", "a@b.cd.e", "a@.b.cd", "a@b..cd"}) {
            assertTrue(ValidacionTexto.esCorreo(bueno), bueno);
            assertTrue(bueno.matches(CORREO_ORIGINAL), bueno); // NOSONAR expresion original a proposito
        }
        for (String malo : new String[]{"", "@b.cd", "a@", "a@b", "a@b.c", "a@.cd", "a@@b.cd", "a@b@c.de",
                "a b@c.de", "a@b.c d", "a@b.cd\n", "ab.cd", "a@bcd."}) {
            assertFalse(ValidacionTexto.esCorreo(malo), malo);
            assertFalse(malo.matches(CORREO_ORIGINAL), malo); // NOSONAR expresion original a proposito
        }
        assertFalse(ValidacionTexto.esCorreo(null));
    }

    @Test
    @DisplayName("Correo: 200.000 textos al azar dan lo mismo que la expresión original")
    void correoIgualQueLaExpresion() {
        Random r = new Random(20261201);
        for (int i = 0; i < 200_000; i++) {
            String s = aleatorio(r, 12);
            assertEquals(s.matches(CORREO_ORIGINAL), ValidacionTexto.esCorreo(s), () -> "Distinto con: " + visible(s)); // NOSONAR expresion original a proposito
        }
    }

    @Test
    @DisplayName("Clave: casos conocidos")
    void claveCasosConocidos() {
        assertTrue(ValidacionTexto.tieneLetraYDigito("Familia2026"));
        assertTrue(ValidacionTexto.tieneLetraYDigito("ñ1"));
        assertFalse(ValidacionTexto.tieneLetraYDigito("12345678"));
        assertFalse(ValidacionTexto.tieneLetraYDigito("abcdefgh"));
        assertFalse(ValidacionTexto.tieneLetraYDigito("abc\n123"));
        assertFalse(ValidacionTexto.tieneLetraYDigito("ü1"));
        assertFalse(ValidacionTexto.tieneLetraYDigito(null));
    }

    @Test
    @DisplayName("Clave: 200.000 textos al azar dan lo mismo que las expresiones originales")
    void claveIgualQueLasExpresiones() {
        Random r = new Random(72);
        for (int i = 0; i < 200_000; i++) {
            String s = aleatorio(r, 10);
            assertEquals(claveOriginal(s), ValidacionTexto.tieneLetraYDigito(s), () -> "Distinto con: " + visible(s));
        }
    }

    @Test
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    @DisplayName("Un correo enorme se rechaza rápido")
    void correoEnormeEsRapido() {
        String enorme = "a@" + "b.".repeat(500_000) + "!";
        assertTrue(ValidacionTexto.esCorreo(enorme));
        assertFalse(ValidacionTexto.esCorreo("a@" + "b".repeat(1_000_000)));
    }

    private static String visible(String s) {
        StringBuilder sb = new StringBuilder();
        for (char c : s.toCharArray()) {
            sb.append(c < 32 || c > 126 ? String.format("\\u%04X", (int) c) : String.valueOf(c));
        }
        return sb.toString();
    }
}
