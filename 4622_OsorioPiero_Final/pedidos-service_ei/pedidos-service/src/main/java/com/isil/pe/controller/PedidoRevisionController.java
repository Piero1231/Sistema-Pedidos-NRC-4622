
package com.isil.pe.controller;

import com.isil.pe.entity.PedidoRevision;
import com.isil.pe.service.PedidoRevisionService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class PedidoRevisionController {

    private final PedidoRevisionService service;

    public PedidoRevisionController(PedidoRevisionService service) {
        this.service = service;
    }

    @PostMapping("/pedidos/{id}/revisiones")
    @ResponseStatus(HttpStatus.CREATED)
    public PedidoRevision registrar(
            @PathVariable Long id,
            @RequestBody RevisionRequest request) {

        return service.registrarRevision(id, request.observacion());
    }

    @GetMapping("/revisiones")
    public List<PedidoRevision> listar() {
        return service.listarRevisiones();
    }

    @GetMapping("/pedidos/{id}/revisiones/estado")
    public boolean consultarEstado(@PathVariable Long id) {
        return service.estaRevisado(id);
    }

    public record RevisionRequest(String observacion) {
    }
}
