
package com.isil.pe.service;

import com.isil.pe.entity.PedidoRevision;
import java.util.List;

public interface PedidoRevisionService {

    PedidoRevision registrarRevision(Long pedidoId, String observacion);

    List<PedidoRevision> listarRevisiones();

    boolean estaRevisado(Long pedidoId);
}
