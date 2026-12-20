package ec.edu.espe.pedidos.controller;

import ec.edu.espe.pedidos.model.Pedido;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.test.StepVerifier;

import java.time.Duration;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class PedidoControllerTest {

    @Autowired
    WebTestClient cliente;

    @Test
    void aprobadosResponden200ConFiltroCorrecto() {
        // Arrange
        String ruta = "/api/pedidos/aprobados";
        // Act
        var respuesta = cliente.get().uri(ruta).exchange();
        // Assert
        respuesta.expectStatus().isOk()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(4)
                .jsonPath("$[0].id").isEqualTo(1)
                .jsonPath("$[1].id").isEqualTo(2)
                .jsonPath("$[1].total").isEqualTo(100.0)
                .jsonPath("$[2].id").isEqualTo(3)
                .jsonPath("$[3].id").isEqualTo(6)
                .jsonPath("$[0].estado").isEqualTo("APROBADO")
                .jsonPath("$[1].estado").isEqualTo("APROBADO")
                .jsonPath("$[2].estado").isEqualTo("APROBADO")
                .jsonPath("$[3].estado").isEqualTo("APROBADO");
    }

    @Test
    void idInexistenteResponde404() {
        String ruta = "/api/pedidos/999";
        var respuesta = cliente.get().uri(ruta).exchange();
        respuesta.expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.status").isEqualTo(404);
    }

    @Test
    void listaLosSeisPedidos() {
        cliente.get().uri("/api/pedidos").exchange()
                .expectStatus().isOk()
                .expectBodyList(Pedido.class).hasSize(6);
    }

    @Test
    void idExistenteResponde200() {
        cliente.get().uri("/api/pedidos/2").exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.id").isEqualTo(2)
                .jsonPath("$.cliente").isEqualTo("Luis")
                .jsonPath("$.total").isEqualTo(100.0);
    }

    @Test
    void eventosSseEntreganSeisPedidos() {
        var flujo = cliente.get().uri("/api/pedidos/eventos")
                .accept(MediaType.TEXT_EVENT_STREAM)
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentTypeCompatibleWith(MediaType.TEXT_EVENT_STREAM)
                .returnResult(Pedido.class)
                .getResponseBody();
        StepVerifier.create(flujo)
                .expectNextMatches(pedido -> pedido.id() == 1L)
                .expectNextCount(5)
                .expectComplete()
                .verify(Duration.ofSeconds(10));
    }
}
