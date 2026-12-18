
package com.isil.edu.pe.pedidos.reportes.service.impl;

import com.isil.edu.pe.pedidos.reportes.controller.dto.EstadisticasRevisionesDto;
import com.isil.edu.pe.pedidos.reportes.controller.dto.PedidoRevisionReporteDto;
import com.isil.edu.pe.pedidos.reportes.exception.PedidoNoEncontradoException;
import com.isil.edu.pe.pedidos.reportes.repository.PedidoReporteJdbcRepository;
import com.isil.edu.pe.pedidos.reportes.repository.projection.ResumenPedidosProjection;
import com.isil.edu.pe.pedidos.reportes.service.PedidoReporteService;
import com.isil.edu.pe.pedidos.reportes.service.domain.Pedido;
import com.isil.edu.pe.pedidos.reportes.service.domain.ProductoVendido;
import com.isil.edu.pe.pedidos.reportes.service.domain.ResumenPedidos;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class PedidoReporteServiceImpl implements PedidoReporteService {

  private final PedidoReporteJdbcRepository jdbcRepository;
  private final RestClient pedidosServiceRestClient;

  public PedidoReporteServiceImpl(
          PedidoReporteJdbcRepository jdbcRepository,
          RestClient pedidosServiceRestClient) {
    this.jdbcRepository = jdbcRepository;
    this.pedidosServiceRestClient = pedidosServiceRestClient;
  }

  @Override
  public Pedido obtenerPorId(long id) {
    return jdbcRepository.buscarPorId(id)
            .orElseThrow(() -> new PedidoNoEncontradoException(id));
  }

  @Override
  public List<Pedido> listarTodos() {
    return jdbcRepository.listarTodos();
  }

  @Override
  public ResumenPedidos obtenerResumen() {
    ResumenPedidosProjection resumenPedidos =
            jdbcRepository.obtenerResumen();

    return new ResumenPedidos(
            resumenPedidos.totalPedidos(),
            resumenPedidos.totalUnidades(),
            resumenPedidos.importeAcumulado(),
            resumenPedidos.ticketPromedio()
    );
  }

  @Override
  public List<Pedido> buscarPorCliente(String cliente) {
    if (cliente == null || cliente.isBlank()) {
      return List.of();
    }

    return jdbcRepository.buscarPorCliente(cliente);
  }

  @Override
  public List<ProductoVendido> listarProductosMasVendidos() {
    return jdbcRepository.listarProductosMasVendidos()
            .stream()
            .map(item -> new ProductoVendido(
                    item.productoCodigo(),
                    item.productoNombre(),
                    item.totalPedidos(),
                    item.totalUnidades(),
                    item.importeAcumulado()
            ))
            .toList();
  }

  @Override
  public List<PedidoRevisionReporteDto> listarRevisiones(String estado) {

    validarEstado(estado);

    try {
      List<PedidoApiResponse> pedidos =
              pedidosServiceRestClient.get()
                      .uri("/api/v1/pedidos")
                      .retrieve()
                      .body(new ParameterizedTypeReference<>() {});

      List<RevisionApiResponse> revisiones =
              pedidosServiceRestClient.get()
                      .uri("/api/v1/revisiones")
                      .retrieve()
                      .body(new ParameterizedTypeReference<>() {});

      if (pedidos == null || revisiones == null) {
        throw new IllegalStateException(
                "Pedidos devolvió una respuesta vacía.");
      }

      Map<Long, RevisionApiResponse> revisionesPorPedido =
              revisiones.stream()
                      .collect(Collectors.toMap(
                              RevisionApiResponse::pedidoId,
                              Function.identity(),
                              (primera, segunda) -> primera
                      ));

      return pedidos.stream()
              .map(pedido -> {

                RevisionApiResponse revision =
                        revisionesPorPedido.get(pedido.id());

                boolean revisado = revision != null;

                return new PedidoRevisionReporteDto(
                        pedido.id(),
                        pedido.cliente(),
                        pedido.productoCodigo(),
                        pedido.total(),
                        revisado,
                        revisado ? revision.observacion() : null,
                        revisado ? revision.fechaRevision() : null
                );
              })
              .filter(pedido -> estado.equals("TODOS")
                      || (estado.equals("REVISADO") && pedido.revisado())
                      || (estado.equals("PENDIENTE") && !pedido.revisado()))
              .toList();

    } catch (RestClientException e) {
      throw new IllegalStateException(
              "No fue posible consultar pedidos para el reporte.", e);
    }
  }

  @Override
  public EstadisticasRevisionesDto obtenerEstadisticasRevisiones() {

    List<PedidoRevisionReporteDto> pedidos = listarRevisiones("TODOS");

    long totalPedidos = pedidos.size();

    long totalRevisados = pedidos.stream()
            .filter(PedidoRevisionReporteDto::revisado)
            .count();

    long totalPendientes = totalPedidos - totalRevisados;

    BigDecimal porcentaje = totalPedidos == 0
            ? BigDecimal.ZERO
            : BigDecimal.valueOf(totalRevisados)
              .multiply(BigDecimal.valueOf(100))
              .divide(BigDecimal.valueOf(totalPedidos), 2,
                      RoundingMode.HALF_UP);

    return new EstadisticasRevisionesDto(
            totalPedidos,
            totalRevisados,
            totalPendientes,
            porcentaje
    );
  }

  private void validarEstado(String estado) {
    if (estado == null || !List.of(
            "PENDIENTE", "REVISADO", "TODOS"
    ).contains(estado)) {
      throw new IllegalArgumentException(
              "El estado debe ser PENDIENTE, REVISADO o TODOS.");
    }
  }

  private record PedidoApiResponse(
          Long id,
          String cliente,
          String productoCodigo,
          BigDecimal total
  ) {
  }

  private record RevisionApiResponse(
          Long id,
          Long pedidoId,
          String observacion,
          java.time.LocalDateTime fechaRevision
  ) {
  }
}
