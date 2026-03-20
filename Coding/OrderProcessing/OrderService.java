package OrderProcessing;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class OrderService implements OrderProcessor {
    @Override
    public void processOrder(Order order) {
        if (order == null) {
            return;
        }
        BigDecimal total = calculateTotal(order);
        String formatted = OrderProcessor.formatPrice(total);
        System.out.printf("Processing %s for %s – total %s%n",
                order.getOrderId(), order.getCustomerEmail(), formatted);
    }

    public List<Order> filterOrders(List<Order> orders, Predicate<Order> condition) {
        if (orders == null || condition == null) {
            return Collections.emptyList();
        }
        return orders.stream()
                .filter(condition)
                .collect(Collectors.toList());
    }

    public Map<String, List<Order>> groupOrdersByCategory(List<Order> orders) {
        if (orders == null) {
            return Collections.emptyMap();
        }
        return orders.stream()
                .filter(Objects::nonNull)
                .filter(order -> order.getItems() != null && !order.getItems().isEmpty())
                .filter(order -> order.getItems().get(0).getCategory() != null)
                .collect(Collectors.groupingBy(order -> order.getItems().get(0).getCategory()));
    }

    public Optional<Order> findMostExpensiveOrder(List<Order> orders) {
        if (orders == null) {
            return Optional.empty();
        }
        return orders.stream()
                .filter(Objects::nonNull)
                .max(Comparator.comparing(this::calculateTotal));
    }
}
