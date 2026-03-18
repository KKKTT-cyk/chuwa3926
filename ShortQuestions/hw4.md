# Java 8 New Features Homework 4 Answers
**Submitted by:** Liwen Wang

## Question 1
A **Functional Interface** is an interface that has **exactly one abstract method**. This single method defines the “function” the interface represents.

The annotation used to mark it is **`@FunctionalInterface`**.

It is **not mandatory** but **recommended**. Because it provides compile-time checking, ensures only one abstract method exists, and improves readability.

Two built-in examples:

1. **`Predicate<T>`**
   - Abstract method: `boolean test(T t)`
   - Meaning: takes one input and returns `true` or `false`

2. **`Function<T, R>`**
   - Abstract method: `R apply(T t)`
   - Meaning: takes one input of type `T` and returns a result of type `R`

---

## Question 2
### Output
```java
Hello from Greeting
And hello from Person
```

### Explanation
Both `Greeting` and `Farewell` define a default method called `sayHello()`. That creates a conflict, so `Person` **must override** `sayHello()`.

Inside the override:
```java
Greeting.super.sayHello();
```
explicitly calls the default implementation from `Greeting`, so it prints:
```java
Hello from Greeting
```
Then this line runs:
```java
System.out.println("And hello from Person");
```
So the final output is:
```java
Hello from Greeting
And hello from Person
```

---

## Question 3
### Lambda expression
```java
Comparator<String> comparator = (s1, s2) -> s1.length() - s2.length();
```

### Conversion process step by step

1. `Comparator<String>` is a functional interface because it has one abstract method: `compare`.
2. Keep the parameters of the abstract method: `(s1, s2)`.
3. Keep the method body but remove `return` and `;` since the body is a single return expression.
4. Connect the parameter list and body with `->`.
5. As a result, we get a lambda expression: `(s1, s2) -> s1.length() - s2.length()`.

---

## Question 4

**A**
```java
Runnable r = () -> System.out.println("Running");
```
**Valid**. `Runnable` has `void run()`, so a no-argument lambda with one statement works.

**B**
```java
Predicate<String> p = s -> return s.isEmpty();
```
**Invalid**. You cannot use `return` without braces.
Correct versions:
```java
Predicate<String> p = s -> s.isEmpty();
```
or
```java
Predicate<String> p = s -> { return s.isEmpty(); };
```

**C**
```java
Function<Integer, Integer> f = x -> { x * 2; };
```
**Invalid**. When braces are used for method body, it has to use `return`.
Correct versions:
```java
Function<Integer, Integer> f = x -> x * 2;
```
or
```java
Function<Integer, Integer> f = x -> { return x * 2; };
```

**D**
```java
Consumer<String> c = (String s) -> System.out.println(s);
```
**Valid**. Explicit parameter types are allowed.

**E**
```java
BiFunction<Integer, Integer, Integer> bi = (a, b) -> a + b;
```
**Valid**.

**F**
```java
Supplier<String> sup = () -> { return "Hello"; };
```
**Valid**. A block body with `return` is fine.

---

## Question 5
### Matching
1. `x -> System.out.println(x)` → **B. `System.out::println`**
2. `s -> s.toUpperCase()` → **D. `String::toUpperCase`**
3. `x -> Math.abs(x)` → **C. `Math::abs`**
4. `() -> new ArrayList<>()` → **A. `ArrayList::new`**
5. `(s1, s2) -> s1.compareTo(s2)` → **E. `String::compareTo`**

### Type of each method reference
- **A. `ArrayList::new`** → Constructor reference
- **B. `System.out::println`** → Bound instance method reference
- **C. `Math::abs`** → Static method reference
- **D. `String::toUpperCase`** → Unbound instance method reference
- **E. `String::compareTo`** → Unbound instance method reference

---

## Question 6
### Difference
- `Optional.of(value)` requires `value` to be **non-null**.
  - If `value` is `null`, it throws `NullPointerException` immediately.
- `Optional.ofNullable(value)` allows `value` to be `null`.
  - If `value` is `null`, it returns `Optional.empty()`.

### What happens in this code?
```java
String value = null;
Optional<String> opt1 = Optional.of(value);
Optional<String> opt2 = Optional.ofNullable(value);
System.out.println(opt1.isPresent());
System.out.println(opt2.isPresent());
```

`Optional.of(value)` throws a **`NullPointerException`** on this line:
```java
Optional<String> opt1 = Optional.of(value);
```
So the program stops there.

There is **no normal output** because execution fails before either `println` runs.

If `opt1` were removed, then `opt2.isPresent()` would print: `false`.

---

## Question 7
### Output
```java
--- Using orElse ---
Creating default value
Result: Hello
--- Using orElseGet ---
Result: Hello
```

### Explanation
`opt` contains `"Hello"`.

`orElse()` evaluates its fallback value immediately, so `createDefault()` runs even though the `Optional` already contains a value, and prints `Creating default value`. But the returned result is still `"Hello"`.

`orElseGet()` evaluates its fallback supplier only if the `Optional` is empty.
Since `opt` already contains `"Hello"`, `createDefault()` is **not** called.

---

## Question 8
### Difference between `map()` and `flatMap()`
- `map()` transforms each element into **one new element**
- `flatMap()` transforms each element into a **stream (or nested structure)** and then flattens the results into one stream

Example idea:
- `map(Order::getProducts)` gives `Stream<List<Product>>`
- `flatMap(order -> order.getProducts().stream())` gives `Stream<Product>`

### Code to get all product names
```java
List<String> allProductNames = orders.stream()
    .flatMap(order -> order.getProducts().stream())
    .map(Product::getName)
    .collect(Collectors.toList());
```

---

## Question 9
### Output
```java
Stream created
Calling findFirst...
Filtering: 1
Filtering: 2
Mapping: 2
Result: 20
```

### Explanation
Creating the stream does **not** run `filter()` or `map()` yet:
```java
Stream<Integer> stream = numbers.stream()
    .filter(...)
    .map(...);
```
So this prints first:
```java
Stream created
```

The stream pipeline starts only when the terminal operation is called:
```java
Optional<Integer> result = stream.findFirst();
```

Now processing happens lazily:
1. `1` is checked by `filter` → odd, so it is rejected
2. `2` is checked by `filter` → even, so it passes
3. `2` is then processed by `map` → becomes `20`
4. `findFirst()` gets the first matching result and stops immediately

### Lazy evaluation in Stream API
Intermediate operations like `filter()` and `map()` are **lazy**:
- they do not execute until a terminal operation is called
- they only process as many elements as needed

That is why elements `3`, `4`, and `5` are never processed here.

---

## Question 10

**There are two main problems.**

1. Using `Optional` as a method parameter
```java
public void processProducts(Optional<List<Product>> productsOpt)
```
This is usually considered bad style. `Optional` is mainly intended for **return types**, not method parameters.
Also, the code uses the `isPresent()` + `get()` pattern, which is less clean than better Optional APIs.

2. Returning `null` from a method that returns `Optional<BigDecimal>`
```java
if (products == null || products.isEmpty()) {
    return null;
}
```
This defeats the purpose of `Optional`. The method should return `Optional.empty()` instead of `null`.

### Better version
```java
public class ProductService {
    public void processProducts(List<Product> products) {
        Optional.ofNullable(products)
                .orElseGet(Collections::emptyList)
                .forEach(this::process);
    }

    public Optional<BigDecimal> calculateTotal(List<Product> products) {
        if (products == null || products.isEmpty()) {
            return Optional.empty();
        }

        BigDecimal total = products.stream()
                .map(Product::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return Optional.of(total);
    }
}
```

---

## Question 11
### Order processing system using Java 8 features

```java
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Collectors;

class Product {
    private final String id;
    private final String name;
    private final BigDecimal price;
    private final String category;
    private final boolean available;

    public Product(String id, String name, BigDecimal price, String category, boolean available) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.category = category;
        this.available = available;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public String getCategory() {
        return category;
    }

    public boolean isAvailable() {
        return available;
    }

    @Override
    public String toString() {
        return name + " (" + category + ", " + price + ")";
    }
}

class Order {
    private final String orderId;
    private final LocalDateTime orderDate;
    private final List<Product> items;
    private final String customerEmail;

    public Order(String orderId, LocalDateTime orderDate, List<Product> items, String customerEmail) {
        this.orderId = orderId;
        this.orderDate = orderDate;
        this.items = new ArrayList<>(items);
        this.customerEmail = customerEmail;
    }

    public String getOrderId() {
        return orderId;
    }

    public LocalDateTime getOrderDate() {
        return orderDate;
    }

    public List<Product> getItems() {
        return items;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    @Override
    public String toString() {
        return "Order{" +
                "orderId='" + orderId + '\'' +
                ", customerEmail='" + customerEmail + '\'' +
                ", items=" + items +
                '}';
    }
}

interface OrderProcessor {
    default BigDecimal calculateTotal(Order order) {
        return Optional.ofNullable(order.getItems())
                .orElseGet(Collections::emptyList)
                .stream()
                .filter(Objects::nonNull)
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
        System.out.println("Processing order " + order.getOrderId() +
                " for " + order.getCustomerEmail() +
                " with total " + OrderProcessor.formatPrice(calculateTotal(order)));
    }

    public List<Order> filterOrders(List<Order> orders, Predicate<Order> condition) {
        return orders.stream()
                .filter(condition)
                .collect(Collectors.toList());
    }

    public Map<String, List<Order>> groupOrdersByCategory(List<Order> orders) {
        return orders.stream()
                .collect(Collectors.groupingBy(order -> {
                    List<Product> items = Optional.ofNullable(order.getItems())
                            .orElseGet(Collections::emptyList);
                    return items.isEmpty() ? "Uncategorized" : items.get(0).getCategory();
                }));
    }

    public Optional<Order> findMostExpensiveOrder(List<Order> orders) {
        return orders.stream()
                .max(Comparator.comparing(this::calculateTotal));
    }
}

public class OrderProcessingDemo {
    public static void main(String[] args) {
        Product laptop = new Product("P1", "Laptop", new BigDecimal("899.99"), "Electronics", true);
        Product mouse = new Product("P2", "Mouse", new BigDecimal("25.50"), "Electronics", true);
        Product chair = new Product("P3", "Chair", new BigDecimal("120.00"), "Furniture", true);
        Product desk = new Product("P4", "Desk", new BigDecimal("250.00"), "Furniture", true);
        Product book = new Product("P5", "Java Book", new BigDecimal("45.00"), "Books", true);

        Order order1 = new Order(
                "O1001",
                LocalDateTime.now().minusDays(2),
                Arrays.asList(laptop, mouse),
                "alice@example.com"
        );

        Order order2 = new Order(
                "O1002",
                LocalDateTime.now().minusDays(1),
                Arrays.asList(chair, book),
                "bob@example.com"
        );

        Order order3 = new Order(
                "O1003",
                LocalDateTime.now(),
                Arrays.asList(desk),
                "carol@example.com"
        );

        List<Order> orders = Arrays.asList(order1, order2, order3);
        OrderService service = new OrderService();

        System.out.println("=== Process Orders ===");
        orders.forEach(service::processOrder); // method reference

        System.out.println("\n=== Orders with total > $100 ===");
        List<Order> expensiveOrders = service.filterOrders(
                orders,
                order -> service.calculateTotal(order).compareTo(new BigDecimal("100")) > 0
        );
        expensiveOrders.forEach(order ->
                System.out.println(order.getOrderId() + " -> " +
                        OrderProcessor.formatPrice(service.calculateTotal(order)))
        );

        System.out.println("\n=== Grouped by first product category ===");
        Map<String, List<Order>> grouped = service.groupOrdersByCategory(orders);
        grouped.forEach((category, orderList) ->
                System.out.println(category + " => " +
                        orderList.stream().map(Order::getOrderId).collect(Collectors.toList()))
        );

        System.out.println("\n=== Most Expensive Order ===");
        service.findMostExpensiveOrder(orders)
                .ifPresent(order -> System.out.println(
                        order.getOrderId() + " total = " +
                        OrderProcessor.formatPrice(service.calculateTotal(order))
                ));
    }
}
```

---

## Question 12
### Student analysis utility using Stream API and Optional

```java
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

class Student {
    private final String id;
    private final String name;
    private final int age;
    private final String major;
    private final List<Double> scores;

    public Student(String id, String name, int age, String major, List<Double> scores) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.major = major;
        this.scores = scores;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public String getMajor() {
        return major;
    }

    public List<Double> getScores() {
        return scores;
    }

    @Override
    public String toString() {
        return "Student{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", major='" + major + '\'' +
                ", scores=" + scores +
                '}';
    }
}

class StudentAnalyzer {
    private double averageScore(Student student) {
        return student.getScores().stream()
                .mapToDouble(Double::doubleValue)
                .average()
                .orElse(0.0);
    }

    private double highestScore(Student student) {
        return student.getScores().stream()
                .mapToDouble(Double::doubleValue)
                .max()
                .orElse(Double.NEGATIVE_INFINITY);
    }

    public List<String> getTopStudentNames(List<Student> students, int n) {
        return students.stream()
                .sorted(Comparator.comparingDouble(this::averageScore).reversed())
                .limit(n)
                .map(Student::getName)
                .collect(Collectors.toList());
    }

    public Map<String, Double> getAverageScoreByMajor(List<Student> students) {
        return students.stream()
                .collect(Collectors.groupingBy(
                        Student::getMajor,
                        Collectors.averagingDouble(this::averageScore)
                ));
    }

    public Optional<Student> findStudentWithHighestSingleScore(List<Student> students) {
        return students.stream()
                .max(Comparator.comparingDouble(this::highestScore));
    }

    public List<Student> getStudentsAboveAverageInMajor(List<Student> students, String major) {
        double majorAverage = students.stream()
                .filter(student -> student.getMajor().equalsIgnoreCase(major))
                .mapToDouble(this::averageScore)
                .average()
                .orElse(0.0);

        return students.stream()
                .filter(student -> student.getMajor().equalsIgnoreCase(major))
                .filter(student -> averageScore(student) > majorAverage)
                .collect(Collectors.toList());
    }

    public Map<Boolean, List<Student>> partitionByPassFail(List<Student> students, double passingScore) {
        return students.stream()
                .collect(Collectors.partitioningBy(student -> averageScore(student) >= passingScore));
    }
}

public class StudentAnalysisDemo {
    public static void main(String[] args) {
        List<Student> students = Arrays.asList(
                new Student("S1", "Alice", 20, "CS", Arrays.asList(95.0, 91.0, 89.0)),
                new Student("S2", "Bob", 21, "CS", Arrays.asList(80.0, 78.0, 84.0)),
                new Student("S3", "Carol", 22, "Math", Arrays.asList(88.0, 92.0, 85.0)),
                new Student("S4", "David", 20, "Math", Arrays.asList(70.0, 75.0, 72.0)),
                new Student("S5", "Eva", 23, "Physics", Arrays.asList(99.0, 96.0, 98.0)),
                new Student("S6", "Frank", 21, "Physics", Arrays.asList(65.0, 68.0, 72.0))
        );

        StudentAnalyzer analyzer = new StudentAnalyzer();

        System.out.println("=== Top 3 Students ===");
        System.out.println(analyzer.getTopStudentNames(students, 3));

        System.out.println("\n=== Average Score By Major ===");
        System.out.println(analyzer.getAverageScoreByMajor(students));

        System.out.println("\n=== Student With Highest Single Score ===");
        analyzer.findStudentWithHighestSingleScore(students)
                .ifPresent(student -> System.out.println(
                        student.getName() + " with highest single score = " +
                        student.getScores().stream().max(Double::compareTo).orElse(0.0)
                ));

        System.out.println("\n=== CS Students Above Their Major Average ===");
        List<Student> aboveAvgCs = analyzer.getStudentsAboveAverageInMajor(students, "CS");
        aboveAvgCs.forEach(System.out::println); // method reference

        System.out.println("\n=== Pass / Fail Partition (passing = 80) ===");
        Map<Boolean, List<Student>> partitioned = analyzer.partitionByPassFail(students, 80.0);
        System.out.println("Passed: " + partitioned.getOrDefault(true, Arrays.asList()));
        System.out.println("Failed: " + partitioned.getOrDefault(false, Arrays.asList()));

        System.out.println("\n=== Optional Handling Examples ===");
        Student fallback = analyzer.findStudentWithHighestSingleScore(students)
                .orElseThrow(() -> new IllegalStateException("No students found"));
        System.out.println("Verified top scorer exists: " + fallback.getName());
    }
}
```
---
