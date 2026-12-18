
package com.isil.pe.service.impl;

import com.isil.pe.entity.Pedido;
import com.isil.pe.entity.PedidoRevision;
import com.isil.pe.exception.PedidoYaRevisadoException;
import com.isil.pe.repository.PedidoRepository;
import com.isil.pe.repository.PedidoRevisionRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.ANY)
@Import(PedidoRevisionServiceImpl.class)
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class PedidoRevisionServiceTest {

    @Autowired
    private PedidoRevisionServiceImpl service;

    @Autowired
    private PedidoRepository pedidoRepository;

    @Autowired
    private PedidoRevisionRepository revisionRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;


    @BeforeEach
    void limpiarDatos() {

        revisionRepository.deleteAll();
        pedidoRepository.deleteAll();

        // H2 debe reproducir el valor predeterminado de MySQL.
        jdbcTemplate.execute("""
        ALTER TABLE pedido_revision
        ALTER COLUMN fecha_revision
        SET DEFAULT CURRENT_TIMESTAMP
    """);
    }


    private Pedido crearPedido() {
        Pedido pedido = new Pedido(
                "Cliente de prueba",
                "PROD001",
                "Producto de prueba",
                new BigDecimal("100.00"),
                2,
                new BigDecimal("200.00")
        );

        return pedidoRepository.saveAndFlush(pedido);
    }

    @Test
    void debeRegistrarRevisionYActualizarPedido() {

        Pedido pedido = crearPedido();

        PedidoRevision revision = service.registrarRevision(
                pedido.getId(),
                "Revisión aprobada"
        );

        Pedido pedidoActualizado =
                pedidoRepository.findById(pedido.getId()).orElseThrow();

        assertTrue(pedidoActualizado.isRevisado());
        assertNotNull(revision.getId());
        assertEquals(pedido.getId(), revision.getPedidoId());
        assertEquals("Revisión aprobada", revision.getObservacion());

        assertTrue(
                revisionRepository.existsByPedidoId(pedido.getId())
        );
    }

    @Test
    void debeRevertirActualizacionSiFallaInsercionRevision() {

        Pedido pedido = crearPedido();

        jdbcTemplate.execute("""
            ALTER TABLE pedido_revision
            ADD CONSTRAINT chk_c6_forzar_error
            CHECK (observacion <> 'FORZAR_ERROR_C6')
        """);

        assertThrows(
                PedidoYaRevisadoException.class,
                () -> service.registrarRevision(
                        pedido.getId(),
                        "FORZAR_ERROR_C6"
                )
        );

        Pedido pedidoDespues =
                pedidoRepository.findById(pedido.getId()).orElseThrow();

        assertFalse(pedidoDespues.isRevisado());

        assertFalse(
                revisionRepository.existsByPedidoId(pedido.getId())
        );
    }
}
