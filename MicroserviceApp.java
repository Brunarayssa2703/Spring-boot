import java.util.*;

// Simulação simples de microsserviços: Warehouse (armazém) e Storefront (vitrine)
public class MicroserviceApp {

    // Modelo de produto
    static class Product {
        Long id;
        String name;
        int stock;

        Product(Long id, String name, int stock) {
            this.id = id;
            this.name = name;
            this.stock = stock;
        }

        public String toString() {
            return id + " - " + name + " | Estoque: " + stock;
        }
    }

    // Serviço do armazém (Warehouse)
    static class WarehouseService {
        List<Product> products = new ArrayList<>();

        WarehouseService() {
            products.add(new Product(1L, "Camiseta", 10));
            products.add(new Product(2L, "Tênis", 5));
            products.add(new Product(3L, "Boné", 8));
        }

        public List<Product> listAll() {
            return products;
        }

        public Product getById(Long id) {
            return products.stream()
                    .filter(p -> p.id.equals(id))
                    .findFirst()
                    .orElse(null);
        }

        public boolean reduceStock(Long id, int quantity) {
            Product p = getById(id);
            if (p != null && p.stock >= quantity) {
                p.stock -= quantity;
                return true;
            }
            return false;
        }
    }

    // Serviço da vitrine (Storefront)
    static class StorefrontService {
        WarehouseService warehouse;

        StorefrontService(WarehouseService warehouse) {
            this.warehouse = warehouse;
        }

        public void showProducts() {
            System.out.println("🛍️ Produtos disponíveis na vitrine:");
            warehouse.listAll().forEach(System.out::println);
        }

        public void buyProduct(Long id, int quantity) {
            System.out.println("\n🛒 Tentando comprar " + quantity + " unidade(s) do produto " + id);
            boolean success = warehouse.reduceStock(id, quantity);
            if (success) {
                System.out.println("✅ Compra realizada com sucesso!");
            } else {
                System.out.println("❌ Estoque insuficiente ou produto inexistente.");
            }
        }
    }

    // Simulando mensageria (mensagens assíncronas)
    static class MessageQueue {
        Queue<String> messages = new LinkedList<>();

        public void send(String message) {
            messages.offer(message);
        }

        public void processMessages() {
            while (!messages.isEmpty()) {
                System.out.println("📩 Mensagem processada: " + messages.poll());
            }
        }
    }

    // Programa principal
    public static void main(String[] args) {
        System.out.println("🚀 Sistema de Microsserviços (simples) iniciado!\n");

        WarehouseService warehouse = new WarehouseService();
        StorefrontService storefront = new StorefrontService(warehouse);
        MessageQueue queue = new MessageQueue();

        storefront.showProducts();

        storefront.buyProduct(1L, 2);
        queue.send("Pedido 1 processado.");

        storefront.buyProduct(2L, 6);
        queue.send("Falha no pedido 2.");

        System.out.println("\n🔔 Processando mensagens assíncronas:");
        queue.processMessages();

        System.out.println("\n📦 Estoque atualizado:");
        warehouse.listAll().forEach(System.out::println);
    }
}
