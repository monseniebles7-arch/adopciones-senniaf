package com.senniaf.adopciones.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.boot.autoconfigure.orm.jpa.EntityManagerFactoryDependsOnPostProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Sprint 10 · textos largos en PostgreSQL.
 *
 * EL PROBLEMA
 * Hasta el Sprint 10, nueve campos de texto (observaciones, motivacion,
 * descripciones de eventos...) estaban marcados con @Lob. En H2 eso es un
 * CLOB comun, pero en PostgreSQL Hibernate los guarda como "large objects"
 * (columnas tipo oid). Leer cada uno exige varios viajes extra a la base
 * (abrir, medir, leer, cerrar). Con la base en la nube, a unos 100 ms por
 * viaje, la lista de espera y la busqueda de familias tardaban 12-14 s.
 *
 * LA SOLUCION
 * Las entidades ya no usan @Lob: los textos son columnas de texto normales.
 * Esta clase convierte, una sola vez, las columnas oid que ya existan en
 * PostgreSQL a text, copiando el contenido de cada large object, y borra
 * esos large objects. Todo en una transaccion: si algo falla, la base queda
 * como estaba y la aplicacion no arranca (mejor un error claro que leer el
 * numero del oid como si fuera el texto).
 *
 * Corre ANTES de que se cree el EntityManagerFactory, asi ni Hibernate ni
 * las tareas programadas leen las entidades con el tipo viejo. En H2 no
 * hace nada: ahi los textos siempre fueron legibles como String.
 */
@Configuration
public class MigracionTextoLargo implements InitializingBean {

    private static final Logger log = LoggerFactory.getLogger(MigracionTextoLargo.class);

    /** Tabla y columna de cada campo que fue @Lob hasta el Sprint 10. */
    static final List<String[]> COLUMNAS = List.of(
            new String[]{"dictamenes_idoneidad", "observacion"},
            new String[]{"dictamenes_idoneidad", "justificacion_cambio"},
            new String[]{"eventos_expediente", "descripcion"},
            new String[]{"eventos_familia", "descripcion"},
            new String[]{"expedientes", "observaciones"},
            new String[]{"expedientes", "detalle_necesidades"},
            new String[]{"familias_solicitantes", "direccion"},
            new String[]{"familias_solicitantes", "detalle_aceptacion"},
            new String[]{"familias_solicitantes", "motivacion"});

    private final DataSource dataSource;

    public MigracionTextoLargo(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /** Hace que JPA (y todo lo que lo usa) espere a esta migracion. */
    @Bean
    static EntityManagerFactoryDependsOnPostProcessor jpaDespuesDeMigracionTextoLargo() {
        return new EntityManagerFactoryDependsOnPostProcessor(MigracionTextoLargo.class);
    }

    @Override
    public void afterPropertiesSet() throws SQLException {
        try (Connection c = dataSource.getConnection()) {
            String producto = c.getMetaData().getDatabaseProductName();
            if (producto == null || !producto.toLowerCase(Locale.ROOT).contains("postgresql")) {
                return;
            }
            List<String[]> pendientes = columnasOid(c);
            if (pendientes.isEmpty()) {
                return;
            }
            migrar(c, pendientes);
        }
    }

    static List<String[]> columnasOid(Connection c) throws SQLException {
        List<String[]> pendientes = new ArrayList<>();
        String sql = "SELECT 1 FROM information_schema.columns WHERE table_schema = current_schema() "
                + "AND table_name = ? AND column_name = ? AND udt_name = 'oid'";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (String[] tc : COLUMNAS) {
                ps.setString(1, tc[0]);
                ps.setString(2, tc[1]);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) pendientes.add(tc);
                }
            }
        }
        return pendientes;
    }

    /**
     * Sentencias de la migracion, en orden: guardar los large objects que usan
     * las columnas (para borrarlos al final) y cambiar cada columna a text con
     * el contenido de su large object. Los nombres salen de COLUMNAS, que es
     * fijo: no vienen de ningun usuario.
     */
    static List<String> sentencias(List<String[]> pendientes) {
        List<String> sql = new ArrayList<>();
        sql.add("CREATE TEMP TABLE migracion_lo (lo oid) ON COMMIT DROP");
        for (String[] tc : pendientes) {
            sql.add("INSERT INTO migracion_lo SELECT DISTINCT " + tc[1] + " FROM " + tc[0]
                    + " WHERE " + tc[1] + " IS NOT NULL");
        }
        for (String[] tc : pendientes) {
            sql.add("ALTER TABLE " + tc[0] + " ALTER COLUMN " + tc[1]
                    + " TYPE text USING convert_from(lo_get(" + tc[1] + "), 'UTF8')");
        }
        return sql;
    }

    static final String BORRAR_LARGE_OBJECTS = "SELECT count(lo_unlink(lo)) FROM (SELECT DISTINCT lo FROM migracion_lo) x "
            + "WHERE EXISTS (SELECT 1 FROM pg_largeobject_metadata m WHERE m.oid = x.lo)";

    static void migrar(Connection c, List<String[]> pendientes) throws SQLException {
        boolean autoCommit = c.getAutoCommit();
        c.setAutoCommit(false);
        try (Statement st = c.createStatement()) {
            for (String sql : sentencias(pendientes)) {
                st.execute(sql); // NOSONAR nombres fijos de COLUMNAS, no vienen de un usuario
            }
            int borrados;
            try (ResultSet rs = st.executeQuery(BORRAR_LARGE_OBJECTS)) {
                rs.next();
                borrados = rs.getInt(1);
            }
            c.commit();
            log.info("Esquema: {} columnas de texto pasaron de large object (oid) a text; {} large objects borrados.",
                    pendientes.size(), borrados);
        } catch (SQLException ex) {
            c.rollback();
            throw new IllegalStateException("No se pudo convertir los textos largos de oid a text; "
                    + "la base quedo como estaba. Causa: " + ex.getMessage(), ex);
        } finally {
            c.setAutoCommit(autoCommit);
        }
    }
}
