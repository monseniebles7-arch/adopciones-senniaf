package com.senniaf.adopciones.repository;

import com.senniaf.adopciones.model.BusquedaFamiliasRegistro;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BusquedaFamiliasRegistroRepository extends JpaRepository<BusquedaFamiliasRegistro, Long> {

    /** HU-08.4: las busquedas de un menor, de la mas reciente a la mas antigua. */
    List<BusquedaFamiliasRegistro> findByExpedienteIdOrderByFechaHoraDescIdDesc(Long expedienteId);
}
