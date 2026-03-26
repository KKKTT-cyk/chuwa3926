/* Question 11 */

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

class Product {
    String id;
    String name;
    BigDecimal price;
    String category;
    boolean available;

    public Product(String id, String name, BigDecimal price, String category, boolean available) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.category = category;
        this.available = available;
    }

    public BigDecimal getPrice() { return price; }
    public String getCategory() { return category; }
}

class Order {
    String orderId;
    LocalDateTime orderDate;
    List<Product> items;
    String customerEmail;

    public Order(String orderId, List<Product> items, String customerEmail) {
        this.orderId = orderId;
        this.orderDate = LocalDateTime.now();
        this.items = items;
        this.customerEmail = customerEmail;
    }

    public List<Product> getItems() { return items; }
}

interface OrderProcessor {
    default BigDecimal calculateTotal(Order order) {
        return order.getItems().stream()
                .map(Product::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    static String formatPrice(BigDecimal price) {
        return NumberFormat.getCurrencyInstance(Locale.US).format(price);
    }

    void processOrder(Order order);
}

class OrderService implements OrderProcessor {
    @Override
    public void processOrder(Order order) {
        System.out.println("Processing order: " + order.orderId);
    }

    public List<Order> filterOrders(List<Order> orders, Predicate<Order> condition) {
        return orders.stream().filter(condition).collect(Collectors.toList());
    }

    public Map<String, List<Order>> groupOrdersByCategory(List<Order> orders) {
        return orders.stream()
                .filter(o -> !o.getItems().isEmpty())
                .collect(Collectors.groupingBy(o -> o.getItems().get(0).getCategory()));
    }

    public Optional<Order> findMostExpensiveOrder(List<Order> orders) {
        return orders.stream()
                .max(Comparator.comparing(this::calculateTotal));
    }
}

public class OrderMain {
    public static void main(String[] args) {
        OrderService service = new OrderService();
        Product p1 = new Product("1", "Laptop", new BigDecimal("1200.00"), "Tech", true);
        Product p2 = new Product("2", "Mouse", new BigDecimal("25.00"), "Tech", true);
        Product p3 = new Product("3", "Book", new BigDecimal("15.00"), "Leisure", true);

        Order o1 = new Order("ORD1", Arrays.asList(p1, p2), "a@test.com");
        Order o2 = new Order("ORD2", Collections.singletonList(p2), "b@test.com");
        Order o3 = new Order("ORD3", Collections.singletonList(p3), "c@test.com");
        List<Order> orders = Arrays.asList(o1, o2, o3);

        BigDecimal threshold = new BigDecimal("100");
        List<Order> expensiveOrders = service.filterOrders(orders, o -> service.calculateTotal(o).compareTo(threshold) > 0);
        expensiveOrders.forEach(o -> System.out.println("Filtered: " + o.orderId));

        Map<String, List<Order>> grouped = service.groupOrdersByCategory(orders);
        grouped.forEach((cat, ords) -> System.out.println(cat + ": " + ords.size()));

        service.findMostExpensiveOrder(orders).ifPresent(o -> 
            System.out.println("Max Order: " + o.orderId + " Total: " + OrderProcessor.formatPrice(service.calculateTotal(o))));
    }
}

/*  Question 12 */

import java.util.*;
import java.util.stream.Collectors;

class Student {
    String id;
    String name;
    int age;
    String major;
    List<Double> scores;

    public Student(String id, String name, int age, String major, List<Double> scores) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.major = major;
        this.scores = scores;
    }

    public double getAverageScore() {
        return scores.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
    }

    public String getName() { return name; }
    public String getMajor() { return major; }
    public List<Double> getScores() { return scores; }
}

class StudentAnalyzer {
    public List<String> getTopStudentNames(List<Student> students, int n) {
        return students.stream()
                .sorted(Comparator.comparingDouble(Student::getAverageScore).reversed())
                .limit(n)
                .map(Student::getName)
                .collect(Collectors.toList());
    }

    public Map<String, Double> getAverageScoreByMajor(List<Student> students) {
        return students.stream()
                .collect(Collectors.groupingBy(Student::getMajor, Collectors.averagingDouble(Student::getAverageScore)));
    }

    public Optional<Student> findStudentWithHighestSingleScore(List<Student> students) {
        return students.stream()
                .max(Comparator.comparing(s -> s.getScores().stream().max(Double::compare).orElse(0.0)));
    }

    public List<Student> getStudentsAboveAverageInMajor(List<Student> students, String major) {
        double majorAvg = students.stream()
                .filter(s -> s.getMajor().equals(major))
                .mapToDouble(Student::getAverageScore)
                .average()
                .orElse(0.0);
        return students.stream()
                .filter(s -> s.getMajor().equals(major))
                .filter(s -> s.getAverageScore() > majorAvg)
                .collect(Collectors.toList());
    }

    public Map<Boolean, List<Student>> partitionByPassFail(List<Student> students, double passingScore) {
        return students.stream()
                .collect(Collectors.partitioningBy(s -> s.getAverageScore() >= passingScore));
    }
}

public class AnalysisMain {
    public static void main(String[] args) {
        StudentAnalyzer analyzer = new StudentAnalyzer();
        List<Student> students = Arrays.asList(
            new Student("1", "Alice", 20, "CS", Arrays.asList(90.0, 85.0)),
            new Student("2", "Bob", 21, "CS", Arrays.asList(70.0, 65.0)),
            new Student("3", "Charlie", 22, "Math", Arrays.asList(95.0, 98.0)),
            new Student("4", "David", 20, "Math", Arrays.asList(60.0, 70.0)),
            new Student("5", "Eve", 21, "Bio", Arrays.asList(88.0, 92.0)),
            new Student("6", "Frank", 22, "Bio", Arrays.asList(50.0, 55.0))
        );

        System.out.println("Top 2: " + analyzer.getTopStudentNames(students, 2));
        System.out.println("Avg by Major: " + analyzer.getAverageScoreByMajor(students));
        
        analyzer.findStudentWithHighestSingleScore(students)
                .ifPresent(s -> System.out.println("Highest single score student: " + s.getName()));

        System.out.println("Above avg in CS: " + analyzer.getStudentsAboveAverageInMajor(students, "CS").size());
        
        Map<Boolean, List<Student>> partitioned = analyzer.partitionByPassFail(students, 70.0);
        System.out.println("Passed: " + partitioned.get(true).size() + ", Failed: " + partitioned.get(false).size());
    }
}
