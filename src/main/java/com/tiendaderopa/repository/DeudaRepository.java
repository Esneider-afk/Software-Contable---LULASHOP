package com.tiendaderopa.repository;

import com.tiendaderopa.entity.Deuda;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface DeudaRepository extends JpaRepository<Deuda, Long> {
    List<Deuda> findByTipoOrderByFechaVencimientoAsc(String tipo);
    List<Deuda> findByEstadoNotOrderByFechaVencimientoAsc(String estado);
}