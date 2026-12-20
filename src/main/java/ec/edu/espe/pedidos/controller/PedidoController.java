package ec.edu.espe.pedidos.controller;

import ec.edu.espe.pedidos.model.Pedido;
import ec.edu.espe.pedidos.service.PedidoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    private final PedidoService servicio;

    public PedidoController(PedidoService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public Flux<Pedido> listar() {
        return servicio.listar();
    }

    @GetMapping("/aprobados")
    public Flux<Pedido> aprobados() {
        return servicio.aprobados();
    }

    @GetMapping("/{id}")
    public Mono<Pedido> buscarPorId(@PathVariable Long id) {
        return servicio.buscarPorId(id)
                .switchIfEmpty(Mono.error(new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No existe el pedido " + id)));
    }

    @GetMapping(value = "/eventos", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<Pedido>> eventos() {
        return servicio.eventos()
                .map(pedido -> ServerSentEvent.<Pedido>builder(pedido)
                        .id(pedido.id().toString())
                        .event("pedido")
                        .build());
    }
}
