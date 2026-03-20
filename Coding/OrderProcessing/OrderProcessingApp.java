package OrderProcessing;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class OrderProcessingApp {
    public static void main(String[] args) {
        OrderService service = new OrderService();

        Product racket = new Product("BD-001", "Carbon Badminton Racket", new BigDecimal("129.99"), "Badminton", true);
        Product shuttle = new Product("BD-002", "Nylon Feather Shuttlecock", new BigDecimal("29.50"), "Badminton", true);
        Product shoes = new Product("BD-003", "Court Training Shoes", new BigDecimal("89.95"), "Footwear", true);
        Product grip = new Product("BD-004", "Sweat-Resistant Grip Tape", new BigDecimal("12.75"), "Accessories", true);

        Order order1 = new Order("ORD-001", LocalDateTime.now().minusDays(1),
                Arrays.asList(racket, shuttle), "alice@shuttlebird.com");
        Order order2 = new Order("ORD-002", LocalDateTime.now().minusDays(2),
                Arrays.asList(shoes, grip), "bob@smashers.com");
        Order order3 = new Order("ORD-003", LocalDateTime.now().minusHours(5),
                Arrays.asList(racket, grip), "carol@netplay.com");

        List<Order> orders = Arrays.asList(order1, order2, order3);

        BigDecimal firstTotal = service.calculateTotal(order1);
        System.out.println("Order '" + order1.getOrderId() + "' total: " + OrderProcessor.formatPrice(firstTotal));

        List<Order> premiumOrders = service.filterOrders(orders,
                order -> service.calculateTotal(order).compareTo(new BigDecimal("100")) > 0);
        System.out.println("Orders over $100: " + premiumOrders.size());
        premiumOrders.forEach(service::processOrder);

        Map<String, List<Order>> grouped = service.groupOrdersByCategory(orders);
        grouped.forEach((category, groupedOrders) -> {
            System.out.println("Category " + category + " has " + groupedOrders.size() + " order(s)");
        });

        Optional<Order> mostExpensive = service.findMostExpensiveOrder(orders);
        if (mostExpensive.isPresent()) {
            Order expensive = mostExpensive.get();
            System.out.println("Most expensive order " + expensive.getOrderId() + " costs "
                    + OrderProcessor.formatPrice(service.calculateTotal(expensive)));
        } else {
            System.out.println("No orders available.");
        }
    }
}
