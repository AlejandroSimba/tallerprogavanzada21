package ec.edu.espe.pedidos.service;

import ec.edu.espe.pedidos.model.Pedido;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

@Service
public class PedidoService {

    // Datos de consulta inmutables. No hay base de datos ni acceso bloqueante.
    private final List<Pedido> pedidos = List.of(
            new Pedido(1L, "Ana", 150.0, "APROBADO"),
            new Pedido(2L, "Luis", 100.0, "APROBADO"),
            new Pedido(3L, "Ana", 220.0, "APROBADO"),
            new Pedido(4L, "Carlos", 75.0, "APROBADO"),
            new Pedido(5L, "Luis", 180.0, "PENDIENTE"),
            new Pedido(6L, "Beatriz", 130.0, "APROBADO")
    );

    // Interfaces funcionales: cada una expresa una responsabilidad diferente.
    private final Predicate<Pedido> aprobadoConTotalMinimo =
            pedido -> "APROBADO".equals(pedido.estado()) && pedido.total() >= 100;
    private final Function<Pedido, String> clienteMayusculas =
            pedido -> pedido.cliente().toUpperCase(Locale.ROOT);
    private final Consumer<Pedido> mostrarResumen =
            pedido -> System.out.printf("Pedido %d | %s | $%.2f | %s%n",
                    pedido.id(), pedido.cliente(), pedido.total(), pedido.estado());
    private final Supplier<String> mensajeEstado =
            () -> "Consulta de pedidos cargada en memoria";

    public List<String> clientesAprobados() {
        return pedidos.stream()
                .filter(aprobadoConTotalMinimo)
                .map(clienteMayusculas)
                .distinct()
                .sorted()
                .toList();
    }

    // Ejemplo funcional ejecutado al iniciar; no forma parte del pipeline HTTP.
    public void mostrarResumenInicial() {
        System.out.println(mensajeEstado.get());
        pedidos.forEach(mostrarResumen);
        System.out.println("Clientes aprobados (únicos y ordenados): " + clientesAprobados());
    }

    public Flux<Pedido> listar() {
        return Flux.fromIterable(pedidos);
    }

    public Flux<Pedido> aprobados() {
        return listar().filter(aprobadoConTotalMinimo);
    }

    public Mono<Pedido> buscarPorId(Long id) {
        return listar()
                .filter(pedido -> pedido.id().equals(id))
                .next();
    }

    public Flux<Pedido> eventos() {
        return listar().delayElements(Duration.ofSeconds(1));
    }
}
