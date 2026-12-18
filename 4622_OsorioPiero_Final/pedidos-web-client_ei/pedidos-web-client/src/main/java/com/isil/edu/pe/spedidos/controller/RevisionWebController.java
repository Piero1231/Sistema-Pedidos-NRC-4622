
package com.isil.edu.pe.spedidos.controller;

import com.isil.edu.pe.spedidos.controller.dto.PedidoDto;
import com.isil.edu.pe.spedidos.controller.dto.PedidoRevisionDto;
import com.isil.edu.pe.spedidos.exception.PedidoException;
import com.isil.edu.pe.spedidos.service.PedidoRemotoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/revisiones")
public class RevisionWebController {

    private final PedidoRemotoService service;

    public RevisionWebController(PedidoRemotoService service) {
        this.service = service;
    }

    @GetMapping
    public String listar(Model model) {

        try {
            List<PedidoDto> pedidos = service.listarPedidos();
            System.out.println("PRUEBA 1: PEDIDOS OK = " + pedidos.size());

            List<PedidoRevisionDto> revisiones = service.listarRevisiones();
            System.out.println("PRUEBA 2: REVISIONES OK = " + revisiones.size());

            Map<Long, PedidoRevisionDto> revisionesPorPedido = revisiones.stream()
                    .collect(java.util.stream.Collectors.toMap(
                            PedidoRevisionDto::pedidoId,
                            r -> r,
                            (a, b) -> a));

            model.addAttribute("pedidos", pedidos);
            model.addAttribute("revisionesPorPedido", revisionesPorPedido);

            return "revisiones";

        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        }
    }

    @PostMapping
    public String registrar(
            @RequestParam Long pedidoId,
            @RequestParam String observacion,
            RedirectAttributes redirectAttributes) {

        try {
            service.registrarRevision(pedidoId, observacion);
            redirectAttributes.addFlashAttribute(
                    "mensaje", "Revisión registrada correctamente.");
        } catch (PedidoException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/revisiones";
    }
}
