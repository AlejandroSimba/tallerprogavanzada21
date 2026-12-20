package ec.edu.espe.pedidos;

import ec.edu.espe.pedidos.service.PedidoService;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class DemostracionFuncional implements ApplicationRunner {
    private final PedidoService servicio;

    public DemostracionFuncional(PedidoService servicio) {
        this.servicio = servicio;
    }

    @Override
    public void run(ApplicationArguments args) {
        servicio.mostrarResumenInicial();
    }
}
