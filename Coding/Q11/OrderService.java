package Q11;

import java.math.BigDecimal;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class OrderService implements OrderProcessor{

    public List<Order> filterOrders(List<Order> orders, Predicate<Order> condition) {
        return orders.stream()
                    .filter(condition)
                    .collect(Collectors.toList());
    }

    // groups orders by the category of their first product
    public Map<String, List<Order>> groupOrdersByCategory(List<Order> orders) {
        return orders.stream()
                    .filter(order -> order.getProducts() != null && !order.getProducts().isEmpty())
                    .collect(Collectors.groupingBy(
                        order -> order.getProducts().get(0).getCatagory(), // keymapper
                        HashMap::new, // supplier mapper
                        Collectors.toList())); // value collector
    }   

    // returns the order with the highest total
    public Optional<Order> findMostExpensiveOrder(List<Order> orders) {
        return orders.stream()
                    .max(Comparator.comparing(this::calculateTotal));
    }

    @Override
    public void processOrder(Order order) {
        BigDecimal total = calculateTotal(order);

        System.out.println("Processing order: " + order.getOrderId());
        System.out.println("Customer: " + order.getCustomerEmail());
        System.out.println("Total: " + OrderProcessor.formatPrice(total));
    }
}
