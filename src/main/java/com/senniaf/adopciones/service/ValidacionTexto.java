package com.senniaf.adopciones.service;

/**
 * Validaciones de texto sin expresiones regulares.
 *
 * Reemplazan expresiones regulares que SonarCloud marcó como lentas con
 * ciertos textos (backtracking, regla java:S8786). Se usan en el registro
 * público de familias, que cualquiera puede llamar, así que deben tardar
 * siempre lo mismo que el largo del texto. Aceptan y rechazan exactamente
 * lo mismo que las expresiones que reemplazan; ValidacionTextoTest lo
 * comprueba comparando con ellas.
 */
final class ValidacionTexto {

    private ValidacionTexto() {
    }

    /**
     * Igual que {@code correo.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]{2,}$")}:
     * una sola @, sin espacios, algo antes de la @ y, después de ella, un
     * punto con al menos un carácter antes y dos después.
     */
    static boolean esCorreo(String correo) {
        if (correo == null) return false;
        int arroba = -1;
        for (int i = 0; i < correo.length(); i++) {
            char c = correo.charAt(i);
            if (esEspacio(c)) return false;
            if (c == '@') {
                if (arroba >= 0) return false;
                arroba = i;
            }
        }
        if (arroba < 1) return false;
        String dominio = correo.substring(arroba + 1);
        for (int i = 1; i <= dominio.length() - 3; i++) {
            if (dominio.charAt(i) == '.') return true;
        }
        return false;
    }

    /**
     * Igual que {@code clave.matches(".*[A-Za-zÁÉÍÓÚáéíóúÑñ].*") && clave.matches(".*\\d.*")}:
     * tiene una letra y un dígito, y ningún salto de línea (el punto de una
     * expresión regular no los acepta).
     */
    static boolean tieneLetraYDigito(String clave) {
        if (clave == null) return false;
        boolean letra = false;
        boolean digito = false;
        for (int i = 0; i < clave.length(); i++) {
            char c = clave.charAt(i);
            if (esFinDeLinea(c)) return false;
            if (c >= '0' && c <= '9') digito = true;
            else if (esLetra(c)) letra = true;
        }
        return letra && digito;
    }

    /** Lo que acepta {@code \s} en Java: espacio, tabulador, \n, \u000B, \f y \r. */
    private static boolean esEspacio(char c) {
        return c == ' ' || c == '\t' || c == '\n' || c == '\u000B' || c == '\f' || c == '\r';
    }

    /** Lo que el punto de una expresión regular de Java no acepta. */
    private static boolean esFinDeLinea(char c) {
        return c == '\n' || c == '\r' || c == '\u0085' || c == ' ' || c == ' ';
    }

    private static boolean esLetra(char c) {
        return (c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z') || "ÁÉÍÓÚáéíóúÑñ".indexOf(c) >= 0;
    }
}
