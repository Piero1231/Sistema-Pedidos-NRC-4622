
package com.isil.edu.pe.spedidos.service;

import com.isil.edu.pe.spedidos.controller.dto.PedidoDto;
import com.isil.edu.pe.spedidos.controller.dto.PedidoRevisionDto;
import com.isil.edu.pe.spedidos.controller.dto.PedidoSupervisionDto;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class PedidoSupervisionService {

    private final PedidoRemotoService pedidoRemotoService;

    public PedidoSupervisionService(PedidoRemotoService pedidoRemotoService) {
        this.pedidoRemotoService = pedidoRemotoService;
    }

    public List<PedidoSupervisionDto> listarPedidos() {

        List<PedidoDto> pedidos = pedidoRemotoService.listarPedidos();

        List<PedidoRevisionDto> revisiones =
                pedidoRemotoService.listarRevisiones();

        Map<Long, PedidoRevisionDto> revisionesPorPedido =
                revisiones.stream()
                        .collect(Collectors.toMap(
                                PedidoRevisionDto::pedidoId,
                                Function.identity(),
                                (primera, segunda) -> primera
                        ));

        return pedidos.stream()
                .map(pedido -> {
                    PedidoRevisionDto revision =
                            revisionesPorPedido.get(pedido.getId());

                    return new PedidoSupervisionDto(
                            pedido.getId(),
                            pedido.getCliente(),
                            pedido.getProductoCodigo(),
                            pedido.getTotal(),
                            revision != null,
                            revision != null ? revision.observacion() : null,
                            revision != null ? revision.fechaRevision() : null
                    );
                })
                .toList();
    }

    public void registrarRevision(Long pedidoId, String observacion) {
        pedidoRemotoService.registrarRevision(pedidoId, observacion);
    }
}
