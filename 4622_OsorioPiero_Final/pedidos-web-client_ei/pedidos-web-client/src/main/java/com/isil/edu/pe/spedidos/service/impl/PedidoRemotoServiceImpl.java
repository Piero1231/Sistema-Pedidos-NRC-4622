
package com.isil.edu.pe.spedidos.service.impl;

import com.isil.edu.pe.spedidos.client.inventario.InventarioClient;
import com.isil.edu.pe.spedidos.client.inventario.dto.ProductoInventarioResponse;
import com.isil.edu.pe.spedidos.controller.dto.CrearPedidoRequest;
import com.isil.edu.pe.spedidos.controller.dto.PedidoDto;
import com.isil.edu.pe.spedidos.controller.dto.PedidoRevisionDto;
import com.isil.edu.pe.spedidos.exception.PedidoException;
import com.isil.edu.pe.spedidos.exception.PedidosRemotoException;
import com.isil.edu.pe.spedidos.service.PedidoRemotoService;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

@Service
public class PedidoRemotoServiceImpl implements PedidoRemotoService {

    private final RestClient http;
    private final InventarioClient inventarioClient;

    public PedidoRemotoServiceImpl(
            @Qualifier("pedidosGatewayClient") RestClient http,
            InventarioClient inventarioClient) {
        this.http = http;
        this.inventarioClient = inventarioClient;
    }

    @Override
    public List<ProductoInventarioResponse> listarProductos() {
        return inventarioClient.listarProductos();
    }

    @Override
    public List<PedidoDto> listarPedidos() {
        try {
            var result = http.get()
                    .uri("/api/v1/pedidos")
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<PedidoDto>>() {});

            if (result == null) {
                throw new PedidosRemotoException(
                        "Respuesta de pedidos vacía.", null);
            }

            return result;

        } catch (RestClientException e) {
            throw new PedidosRemotoException(
                    "No fue posible consultar pedidos mediante Gateway.", e);
        }
    }

    @Override
    public PedidoDto registrarPedido(
            String cliente,
            String productoCodigo,
            int cantidad) {

        try {
            var result = http.post()
                    .uri("/api/v1/pedidos")
                    .body(new CrearPedidoRequest(
                            cliente, productoCodigo, cantidad))
                    .retrieve()
                    .body(PedidoDto.class);

            if (result == null || result.getId() == null) {
                throw new PedidosRemotoException(
                        "Resultado no confirmado. Consultar pedidos y stock antes de repetir.",
                        null);
            }

            return result;

        } catch (RestClientResponseException e) {
            if (e.getStatusCode().value() == 400) {
                throw new PedidoException(
                        "Solicitud rechazada. Verifique cliente, producto, cantidad y stock.",
                        e);
            }

            throw new PedidosRemotoException(
                    "Resultado no confirmado. Consultar pedidos y stock antes de repetir.",
                    e);

        } catch (RestClientException e) {
            throw new PedidosRemotoException(
                    "Resultado no confirmado. Consultar pedidos y stock antes de repetir.",
                    e);
        }
    }

    @Override
    public List<PedidoRevisionDto> listarRevisiones() {
        try {
            var result = http.get()
                    .uri("/api/v1/revisiones")
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<PedidoRevisionDto>>() {});

            if (result == null) {
                throw new PedidosRemotoException(
                        "Respuesta de revisiones vacía.", null);
            }

            return result;

        } catch (RestClientException e) {
            throw new PedidosRemotoException(
                    "No fue posible consultar las revisiones.", e);
        }
    }

    @Override
    public PedidoRevisionDto registrarRevision(
            Long pedidoId,
            String observacion) {

        try {
            return http.post()
                    .uri("/api/v1/pedidos/{id}/revisiones", pedidoId)
                    .body(Map.of("observacion", observacion))
                    .retrieve()
                    .body(PedidoRevisionDto.class);

        } catch (RestClientResponseException e) {

            int status = e.getStatusCode().value();

            if (status == 400) {
                throw new PedidoException(
                        "La observación o los datos enviados no son válidos.",
                        e);
            }

            if (status == 404) {
                throw new PedidoException(
                        "El pedido que intenta revisar no existe.",
                        e);
            }

            if (status == 409) {
                throw new PedidoException(
                        "Este pedido ya fue revisado. No se permiten revisiones duplicadas.",
                        e);
            }

            throw new PedidosRemotoException(
                    "Error al registrar la revisión. Código HTTP: " + status,
                    e);

        } catch (RestClientException e) {
            throw new PedidosRemotoException(
                    "No fue posible comunicarse con el Gateway.", e);
        }
    }

    @Override
    public boolean estaRevisado(Long pedidoId) {
        try {
            Boolean result = http.get()
                    .uri("/api/v1/pedidos/{id}/revisiones/estado", pedidoId)
                    .retrieve()
                    .body(Boolean.class);

            return Boolean.TRUE.equals(result);

        } catch (RestClientException e) {
            throw new PedidosRemotoException(
                    "No fue posible consultar el estado de revisión.", e);
        }
    }
}
