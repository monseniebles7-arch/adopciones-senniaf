package com.senniaf.adopciones.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Sprint 10 · secretos fuera del codigo.
 *
 * Las claves de ejemplo de application.properties sirven para trabajar en
 * una computadora con la base H2 local. Si la aplicacion se conecta a una
 * base que no es H2 (la de la nube), esas claves ya no se aceptan: la
 * aplicacion se niega a arrancar hasta que se definan JWT_SECRETO y
 * DOCUMENTOS_CLAVE con valores propios de al menos 32 caracteres.
 *
 * Fallar al arrancar es a proposito: es mejor un error claro en la consola
 * que un sistema en produccion firmando sesiones con una clave publicada
 * en GitHub.
 */
@Component
public class ConfiguracionSegura implements InitializingBean {

    private static final Logger log = LoggerFactory.getLogger(ConfiguracionSegura.class);

    static final String JWT_EJEMPLO = "CambiarEsteSecretoPorUnoSeguroDeAlMenos32CaracteresSENNIAF";
    static final String DOCUMENTOS_EJEMPLO = "CambiarEstaClaveDeDocumentosPorUnaSeguraSENNIAF";

    private final Environment entorno;

    public ConfiguracionSegura(Environment entorno) {
        this.entorno = entorno;
    }

    @Override
    public void afterPropertiesSet() {
        String url = entorno.getProperty("spring.datasource.url", "");
        List<String> problemas = revisar(url,
                entorno.getProperty("app.jwt.secret", ""),
                entorno.getProperty("app.documentos.clave", ""));
        if (!problemas.isEmpty()) {
            throw new IllegalStateException("Configuracion insegura para una base en la nube: "
                    + String.join(" ", problemas));
        }
        if (esLocal(url)) {
            log.info("Base de datos local H2. Las claves de ejemplo solo se aceptan en desarrollo.");
        } else {
            log.info("Base de datos externa configurada con secretos propios.");
        }
    }

    /** Lista de problemas; vacia si la configuracion se puede usar. */
    static List<String> revisar(String url, String secretoJwt, String claveDocumentos) {
        List<String> problemas = new ArrayList<>();
        if (esLocal(url)) return problemas;
        if (secretoJwt == null || secretoJwt.length() < 32 || JWT_EJEMPLO.equals(secretoJwt)) {
            problemas.add("Define la variable JWT_SECRETO con una clave propia de al menos 32 caracteres.");
        }
        if (claveDocumentos == null || claveDocumentos.length() < 32 || DOCUMENTOS_EJEMPLO.equals(claveDocumentos)) {
            problemas.add("Define la variable DOCUMENTOS_CLAVE con una clave propia de al menos 32 caracteres.");
        }
        return problemas;
    }

    static boolean esLocal(String url) {
        return url == null || url.isBlank() || url.startsWith("jdbc:h2:");
    }
}
