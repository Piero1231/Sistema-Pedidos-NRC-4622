
package com.isil.edu.pe.spedidos.controller.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PedidoSupervisionDto(
        Long pedidoId,
        String cliente,
        String productoCodigo,
        BigDecimal total,
        boolean revisado,
        String observacion,
        LocalDateTime fechaRevision
) {
}
