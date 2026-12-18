
package com.isil.edu.pe.spedidos.controller.dto;

import java.time.LocalDateTime;

public record PedidoRevisionDto(
        Long id,
        Long pedidoId,
        String observacion,
        LocalDateTime fechaRevision
) {
}
