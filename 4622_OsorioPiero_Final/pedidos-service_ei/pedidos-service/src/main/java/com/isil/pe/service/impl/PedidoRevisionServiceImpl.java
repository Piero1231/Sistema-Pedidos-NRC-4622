
package com.isil.pe.service.impl;

import com.isil.pe.entity.Pedido;
import com.isil.pe.entity.PedidoRevision;
import com.isil.pe.exception.PedidoException;
import com.isil.pe.exception.PedidoNoEncontradoException;
import com.isil.pe.exception.PedidoYaRevisadoException;
import com.isil.pe.repository.PedidoRepository;
import com.isil.pe.repository.PedidoRevisionRepository;
import com.isil.pe.service.PedidoRevisionService;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PedidoRevisionServiceImpl implements PedidoRevisionService {

    private final PedidoRevisionRepository revisionRepository;
    private final PedidoRepository pedidoRepository;

    public PedidoRevisionServiceImpl(
            PedidoRevisionRepository revisionRepository,
            PedidoRepository pedidoRepository) {
        this.revisionRepository = revisionRepository;
        this.pedidoRepository = pedidoRepository;
    }

    @Override
    @Transactional
    public PedidoRevision registrarRevision(Long pedidoId, String observacion) {

        if (pedidoId == null || pedidoId <= 0) {
            throw new PedidoException("El ID del pedido no es válido.");
        }

        if (observacion == null || observacion.isBlank()) {
            throw new PedidoException("La observación es obligatoria.");
        }

        if (observacion.trim().length() > 500) {
            throw new PedidoException(
                    "La observación no puede superar 500 caracteres.");
        }

        Pedido pedido = pedidoRepository.findByIdForUpdate(pedidoId)
                .orElseThrow(() ->
                        new PedidoNoEncontradoException("El pedido no existe."));

        if (pedido.isRevisado()
                || revisionRepository.existsByPedidoId(pedidoId)) {
            throw new PedidoYaRevisadoException(
                    "El pedido ya fue revisado.");
        }

        pedido.setRevisado(true);
        pedidoRepository.save(pedido);

        PedidoRevision revision = new PedidoRevision();
        revision.setPedidoId(pedidoId);
        revision.setObservacion(observacion.trim());

        try {
            return revisionRepository.saveAndFlush(revision);
        } catch (DataIntegrityViolationException e) {
            throw new PedidoYaRevisadoException(
                    "El pedido ya fue revisado o existe un conflicto de integridad.",
                    e);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<PedidoRevision> listarRevisiones() {
        return revisionRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean estaRevisado(Long pedidoId) {
        return pedidoRepository.findById(pedidoId)
                .map(Pedido::isRevisado)
                .orElse(false);
    }
}
