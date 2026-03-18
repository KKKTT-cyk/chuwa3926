package Q11;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

public interface OrderProcessor {
    default BigDecimal calculateTotal(Order order) {
        return order.getProducts().stream()
                                .map(Product::getPrice)
                                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }


    static String formatPrice(BigDecimal price) {
        return NumberFormat
            .getCurrencyInstance(Locale.US)
            .format(price);
    }

    abstract void processOrder(Order order);


}
