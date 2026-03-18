package Q11;

import java.util.*;
import java.time.*;

public class Order {
    private String orderId;
    private LocalDateTime orderDate; 
    private List<Product> items;
    private String customerEmail;

    public Order() {}

    public Order(String orderId, LocalDateTime orderDate,
                 List<Product> items, String customerEmail) {
        this.orderId = orderId;
        this.orderDate = orderDate;
        this.items = items;
        this.customerEmail = customerEmail;
    }

    public List<Product> getProducts() {
        return this.items;
    }

    public String getOrderId() {
        return this.orderId;
    }

    public String getCustomerEmail() {
        return this.customerEmail;
    }


    public LocalDateTime getOrderDate() {
        return this.orderDate;
    }




}
