package ec.edu.espe.pedidos.service;

import ec.edu.espe.pedidos.model.Pedido;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PedidoServiceTest {

    @Test
    void filtraAprobadosConTotalMayorOIgualA100() {
        // Arrange
        PedidoService servicio = new PedidoService();
        // Act
        Flux<Long> resultado = servicio.aprobados().map(Pedido::id);
        // Assert: incluye el límite 100 y excluye el aprobado de 75.
        StepVerifier.create(resultado)
                .expectNext(1L, 2L, 3L, 6L)
                .verifyComplete();
    }

    @Test
    void excluyePendientesAunqueSuperen100() {
        // Arrange
        PedidoService servicio = new PedidoService();
        // Act
        Flux<Pedido> pendientes = servicio.aprobados()
                .filter(pedido -> "PENDIENTE".equals(pedido.estado()));
        // Assert
        StepVerifier.create(pendientes).verifyComplete();
    }

    @Test
    void ordenaYEliminaClientesDuplicadosSinModificarColeccion() {
        // Arrange
        PedidoService servicio = new PedidoService();
        // Act
        List<String> resultado = servicio.clientesAprobados();
        // Assert
        assertEquals(List.of("ANA", "BEATRIZ", "LUIS"), resultado);
        StepVerifier.create(servicio.listar().map(Pedido::cliente))
                .expectNext("Ana", "Luis", "Ana", "Carlos", "Luis", "Beatriz")
                .verifyComplete();
    }

    @Test
    void devuelveMonoVacioSiIdNoExiste() {
        // Arrange
        PedidoService servicio = new PedidoService();
        // Act
        Mono<Pedido> resultado = servicio.buscarPorId(999L);
        // Assert: ausencia representada sin null.
        StepVerifier.create(resultado).verifyComplete();
    }

    @Test
    void emiteEventosCadaSegundoConTiempoVirtual() {
        // Arrange
        PedidoService servicio = new PedidoService();
        // Act (Publisher creado al suscribirse con reloj virtual)
        StepVerifier.withVirtualTime(servicio::eventos)
                // Assert
                .expectSubscription()
                .expectNoEvent(Duration.ofMillis(999))
                .thenAwait(Duration.ofMillis(1))
                .expectNextMatches(pedido -> pedido.id() == 1L)
                .thenAwait(Duration.ofSeconds(5))
                .expectNextCount(5)
                .verifyComplete();
    }
}
