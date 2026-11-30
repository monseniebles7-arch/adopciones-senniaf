package com.senniaf.adopciones.repository;

import com.senniaf.adopciones.model.EstadoFamilia;
import com.senniaf.adopciones.model.FamiliaSolicitante;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.List;

public interface FamiliaRepository extends JpaRepository<FamiliaSolicitante, Long> {

    Optional<FamiliaSolicitante> findByNumeroSolicitud(String numeroSolicitud);

    /** Sprint 10: la solicitud que pertenece a la cuenta de una familia. */
    Optional<FamiliaSolicitante> findFirstByCuentaUsuario(String cuentaUsuario);

    /**
     * Busqueda con filtros opcionales, igual que en el Sprint 3: cada
     * condicion se apaga sola cuando su parametro llega en null, asi una
     * sola consulta sirve para todas las combinaciones y no hay que
     * concatenar SQL a mano.
     */
    @Query("""
           SELECT f FROM FamiliaSolicitante f
           WHERE (:texto IS NULL
                  OR LOWER(f.nombres) LIKE :texto
                  OR LOWER(f.apellidos) LIKE :texto
                  OR LOWER(f.segundoNombres) LIKE :texto
                  OR LOWER(f.segundoApellidos) LIKE :texto
                  OR LOWER(f.numeroSolicitud) LIKE :texto
                  OR LOWER(f.numeroDocumento) LIKE :texto)
             AND (:estado IS NULL OR f.estado = :estado)
             AND (:modalidad IS NULL OR f.modalidadSolicitada = :modalidad)
             AND (:provincia IS NULL OR f.provinciaResidencia = :provincia)
             AND (:tecnico IS NULL OR f.tecnicoAsignado = :tecnico)
           """)
    Page<FamiliaSolicitante> buscar(@Param("texto") String texto,
                                     @Param("estado") EstadoFamilia estado,
                                     @Param("modalidad") String modalidad,
                                     @Param("provincia") String provincia,
                                     @Param("tecnico") String tecnico,
                                     Pageable pageable);

    long countByTecnicoAsignadoAndEstadoNot(String tecnicoAsignado, EstadoFamilia estado);

    List<FamiliaSolicitante> findByTecnicoAsignadoIsNullOrderByFechaCreacionAsc();

    boolean existsByNumeroDocumento(String numeroDocumento);

    @Query("""
           SELECT COUNT(f) FROM FamiliaSolicitante f
           WHERE (:doc1 IS NOT NULL AND (
                    UPPER(REPLACE(REPLACE(REPLACE(REPLACE(TRIM(f.numeroDocumento), ' ', ''), '-', ''), '.', ''), '/', '')) = :doc1
                    OR UPPER(REPLACE(REPLACE(REPLACE(REPLACE(TRIM(f.segundoNumeroDocumento), ' ', ''), '-', ''), '.', ''), '/', '')) = :doc1))
              OR (:doc2 IS NOT NULL AND (
                    UPPER(REPLACE(REPLACE(REPLACE(REPLACE(TRIM(f.numeroDocumento), ' ', ''), '-', ''), '.', ''), '/', '')) = :doc2
                    OR UPPER(REPLACE(REPLACE(REPLACE(REPLACE(TRIM(f.segundoNumeroDocumento), ' ', ''), '-', ''), '.', ''), '/', '')) = :doc2))
           """)
    long contarPorDocumentosNormalizados(@Param("doc1") String doc1, @Param("doc2") String doc2);

    /**
     * Sprint 6 (HU-06.1). Trae la familia bloqueando su fila hasta que
     * termine la transaccion.
     *
     * Sin el bloqueo, dos tecnicos que dictaminan la misma familia en el
     * mismo segundo pasarian los dos la comprobacion de "no tiene dictamen"
     * y quedarian dos dictamenes vigentes. Con el bloqueo, el segundo
     * espera, ve el dictamen del primero y recibe 409.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT f FROM FamiliaSolicitante f WHERE f.numeroSolicitud = :numero")
    Optional<FamiliaSolicitante> buscarParaDictamen(@Param("numero") String numero);
}
