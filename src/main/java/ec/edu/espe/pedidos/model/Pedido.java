package ec.edu.espe.pedidos.model;

public record Pedido(Long id, String cliente, double total, String estado) {
}
