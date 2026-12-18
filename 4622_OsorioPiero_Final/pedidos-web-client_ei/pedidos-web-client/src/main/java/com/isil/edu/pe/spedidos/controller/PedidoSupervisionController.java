
package com.isil.edu.pe.spedidos.controller;

import com.isil.edu.pe.spedidos.controller.dto.PedidoSupervisionDto;
import com.isil.edu.pe.spedidos.service.PedidoSupervisionService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/supervision")
public class PedidoSupervisionController {

    private static final Logger log =
            LoggerFactory.getLogger(PedidoSupervisionController.class);

    private final PedidoSupervisionService supervisionService;

    public PedidoSupervisionController(
            PedidoSupervisionService supervisionService) {
        this.supervisionService = supervisionService;
    }

    @GetMapping("/pedidos")
    public String listar(Model model) {

        try {
            List<PedidoSupervisionDto> pedidos =
                    supervisionService.listarPedidos();

            model.addAttribute("pedidosSupervision", pedidos);

        } catch (RuntimeException e) {
            log.error("Error al consultar los pedidos para supervisión.", e);
            model.addAttribute(
                    "error",
                    "No fue posible consultar los pedidos. Verifique que los servicios estén disponibles."
            );
            model.addAttribute("pedidosSupervision", List.of());
        }

        return "supervision";
    }

    @PostMapping("/pedidos/{id}/revisar")
    public String revisar(
            @PathVariable Long id,
            @RequestParam String observacion,
            RedirectAttributes redirectAttributes) {

        try {
            supervisionService.registrarRevision(id, observacion);

            redirectAttributes.addFlashAttribute(
                    "exito",
                    "El pedido #" + id + " fue revisado correctamente."
            );

        } catch (RuntimeException e) {

            log.error("Error al revisar el pedido {}.", id, e);

            redirectAttributes.addFlashAttribute(
                    "error",
                    "No se pudo revisar el pedido #" + id
                            + ". " + e.getMessage()
            );
        }

        return "redirect:/supervision/pedidos";
    }
}
