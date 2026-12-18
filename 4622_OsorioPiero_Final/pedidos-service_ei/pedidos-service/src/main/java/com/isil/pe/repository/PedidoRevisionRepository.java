
package com.isil.pe.repository;

import com.isil.pe.entity.PedidoRevision;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PedidoRevisionRepository
        extends JpaRepository<PedidoRevision, Long> {

    Optional<PedidoRevision> findByPedidoId(Long pedidoId);

    boolean existsByPedidoId(Long pedidoId);
}
