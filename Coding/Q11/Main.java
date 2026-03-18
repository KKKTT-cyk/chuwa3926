package Q11;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class Main {
    public static void main(String[] args) {
        OrderService service = new OrderService();

        // Create Products
        Product p1 = new Product("P1", "Laptop",
                new BigDecimal("1200"), "Electronics", true);
        Product p2 = new Product("P2", "Mouse",
                new BigDecimal("25"), "Electronics", true);
        Product p3 = new Product("P3", "Book",
                new BigDecimal("15"), "Books", true);
        Product p4 = new Product("P4", "Headphones",
                new BigDecimal("200"), "Electronics", true);
        Product p5 = new Product("P5", "Notebook",
                new BigDecimal("10"), "Books", true);

        // Create Orders
        Order o1 = new Order("O1", LocalDateTime.now(),
                Arrays.asList(p1, p2), "a@gmail.com");

        Order o2 = new Order("O2", LocalDateTime.now(),
                Arrays.asList(p3, p5), "b@gmail.com");

        Order o3 = new Order("O3", LocalDateTime.now(),
                Arrays.asList(p4), "c@gmail.com");

        List<Order> orders = Arrays.asList(o1, o2, o3);

        // Filter orders with total > 100 (lambda)
        System.out.println("=== Orders with total > $100 ===");

        List<Order> filtered = service.filterOrders(
                orders,
                o -> service.calculateTotal(o).compareTo(new BigDecimal("100")) > 0
        );

        filtered.forEach(service::processOrder); // method reference

        // Group orders by category
        System.out.println("\n=== Grouped Orders ===");

        Map<String, List<Order>> grouped = service.groupOrdersByCategory(orders);

        grouped.forEach((category, orderList) -> {
            System.out.println("Category: " + category);
            orderList.forEach(o -> System.out.println("  " + o.getOrderId()));
        });

        // Find most expensive order
        System.out.println("\n=== Most Expensive Order ===");

        Optional<Order> mostExpensive = service.findMostExpensiveOrder(orders);

        // Optional handling
        mostExpensive.ifPresentOrElse(
                service::processOrder, // method reference
                () -> System.out.println("No orders found")
        );

    }
}
