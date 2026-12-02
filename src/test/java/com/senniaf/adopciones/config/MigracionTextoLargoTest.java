package com.senniaf.adopciones.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.startsWith;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * La migracion de textos largos solo corre en PostgreSQL, y las pruebas usan
 * H2. Aqui se simula la conexion para comprobar el flujo completo. La
 * conversion real se probo contra una copia de la base de Neon (PR #4).
 */
class MigracionTextoLargoTest {

    private DataSource ds;
    private Connection c;
    private DatabaseMetaData meta;
    private PreparedStatement consulta;
    private ResultSet hayOid;
    private Statement st;

    @BeforeEach
    void preparar() throws SQLException {
        ds = mock(DataSource.class);
        c = mock(Connection.class);
        meta = mock(DatabaseMetaData.class);
        consulta = mock(PreparedStatement.class);
        hayOid = mock(ResultSet.class);
        st = mock(Statement.class);
        when(ds.getConnection()).thenReturn(c);
        when(c.getMetaData()).thenReturn(meta);
        when(c.prepareStatement(anyString())).thenReturn(consulta);
        when(consulta.executeQuery()).thenReturn(hayOid);
        when(c.createStatement()).thenReturn(st);
        when(c.getAutoCommit()).thenReturn(true);
    }

    @Test
    @DisplayName("En H2 no hace nada")
    void h2NoHaceNada() throws SQLException {
        when(meta.getDatabaseProductName()).thenReturn("H2");
        new MigracionTextoLargo(ds).afterPropertiesSet();
        verify(c, never()).prepareStatement(anyString());
        verify(c, never()).createStatement();
    }

    @Test
    @DisplayName("En PostgreSQL ya migrado (sin columnas oid) no cambia nada")
    void postgresYaMigrado() throws SQLException {
        when(meta.getDatabaseProductName()).thenReturn("PostgreSQL");
        when(hayOid.next()).thenReturn(false);
        new MigracionTextoLargo(ds).afterPropertiesSet();
        verify(consulta, times(MigracionTextoLargo.COLUMNAS.size())).executeQuery();
        verify(c, never()).createStatement();
        verify(c, never()).commit();
    }

    @Test
    @DisplayName("En PostgreSQL con columnas oid: convierte las nueve, borra los large objects y confirma")
    void postgresMigraYConfirma() throws SQLException {
        when(meta.getDatabaseProductName()).thenReturn("PostgreSQL");
        when(hayOid.next()).thenReturn(true);
        ResultSet borrados = mock(ResultSet.class);
        when(borrados.next()).thenReturn(true);
        when(borrados.getInt(1)).thenReturn(96);
        when(st.executeQuery(MigracionTextoLargo.BORRAR_LARGE_OBJECTS)).thenReturn(borrados);

        new MigracionTextoLargo(ds).afterPropertiesSet();

        ArgumentCaptor<String> sql = ArgumentCaptor.forClass(String.class);
        verify(st, times(1 + 2 * 9)).execute(sql.capture());
        List<String> ejecutadas = sql.getAllValues();
        assertEquals("CREATE TEMP TABLE migracion_lo (lo oid) ON COMMIT DROP", ejecutadas.get(0));
        assertEquals(9, ejecutadas.stream().filter(s -> s.startsWith("INSERT INTO migracion_lo")).count());
        assertEquals(9, ejecutadas.stream().filter(s -> s.startsWith("ALTER TABLE")).count());
        assertTrue(ejecutadas.contains("ALTER TABLE familias_solicitantes ALTER COLUMN motivacion "
                + "TYPE text USING convert_from(lo_get(motivacion), 'UTF8')"));

        InOrder orden = inOrder(c, st);
        orden.verify(c).setAutoCommit(false);
        orden.verify(st, times(19)).execute(anyString());
        orden.verify(st).executeQuery(MigracionTextoLargo.BORRAR_LARGE_OBJECTS);
        orden.verify(c).commit();
        orden.verify(c).setAutoCommit(true);
        verify(c, never()).rollback();
    }

    @Test
    @DisplayName("Si una sentencia falla: deshace todo y la aplicacion no arranca")
    void falloDeshaceTodo() throws SQLException {
        when(meta.getDatabaseProductName()).thenReturn("PostgreSQL");
        when(hayOid.next()).thenReturn(true);
        doThrow(new SQLException("permiso denegado")).when(st).execute(startsWith("ALTER TABLE"));

        MigracionTextoLargo m = new MigracionTextoLargo(ds);
        IllegalStateException ex = assertThrows(IllegalStateException.class, m::afterPropertiesSet);
        assertTrue(ex.getMessage().contains("la base quedo como estaba"));
        verify(c).rollback();
        verify(c, never()).commit();
        verify(c).setAutoCommit(true);
    }

    @Test
    @DisplayName("La lista tiene las nueve columnas que fueron @Lob, bien separadas en tabla y columna")
    void listaDeColumnas() {
        List<String> esperadas = List.of(
                "dictamenes_idoneidad|observacion", "dictamenes_idoneidad|justificacion_cambio",
                "eventos_expediente|descripcion", "eventos_familia|descripcion",
                "expedientes|observaciones", "expedientes|detalle_necesidades",
                "familias_solicitantes|direccion", "familias_solicitantes|detalle_aceptacion",
                "familias_solicitantes|motivacion");
        assertEquals(esperadas, MigracionTextoLargo.COLUMNAS.stream().map(tc -> String.join("|", tc)).toList());
    }

    @Test
    @DisplayName("Solo convierte las columnas que siguen siendo oid")
    void soloLasPendientes() {
        List<String> sql = MigracionTextoLargo.sentencias(List.<String[]>of(new String[]{"expedientes", "observaciones"}));
        assertEquals(List.of(
                "CREATE TEMP TABLE migracion_lo (lo oid) ON COMMIT DROP",
                "INSERT INTO migracion_lo SELECT DISTINCT observaciones FROM expedientes WHERE observaciones IS NOT NULL",
                "ALTER TABLE expedientes ALTER COLUMN observaciones TYPE text USING convert_from(lo_get(observaciones), 'UTF8')"),
                sql);
    }
}
