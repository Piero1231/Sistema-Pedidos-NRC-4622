
package com.isil.pe.controller;

import com.isil.pe.exception.PedidoYaRevisadoException;
import com.isil.pe.service.PedidoRevisionService;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PedidoRevisionController.class)
@Import(PedidoApiAdvice.class)
class PedidoRevisionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PedidoRevisionService service;

    @Test
    void debeResponder409CuandoPedidoYaFueRevisado()
            throws Exception {

        when(service.registrarRevision(
                10L,
                "Revisión duplicada"
        )).thenThrow(
                new PedidoYaRevisadoException(
                        "El pedido ya fue revisado."
                )
        );

        mockMvc.perform(
                post("/api/v1/pedidos/10/revisiones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "observacion": "Revisión duplicada"
                            }
                            """)
        ).andExpect(status().isConflict());
    }
}
