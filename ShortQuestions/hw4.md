# HW4
## Question 1. What is a Functional Interface? What annotation is used to mark a Functional Interface, and is this annotation mandatory? Give two examples of built-in Functional Interfaces in Java 8 and explain their abstract method signatures.

Functional Interface is the interface that only contains exactly one abstract method. 

@FunctionalInterface is used to mark this type of interface but not mandatory. Once there's only one abstract method inside, Java would recognize it as functional Interface.

Common built-in functional interfaces like

 `Function<T,E>`

Function will take in one type and export another type. While is doesnt execute itself, the method `apply()` needs to be called to run the output.


 `Consumer<T t>`

 Consumer takes in a parameter and then does nothing as a void lambda function.

 E.g.

 `Consumer<String> c = s -> System.out.println(s);`

 This is an override of the method `accept()`. To use it, `c.accept(s)` needs to be called to execute.

 ## Question 2. What will be the output of the following code? Explain why.

 ```java
interface Greeting {
    default void sayHello() {
        System.out.println("Hello from Greeting");
    }
}
interface Farewell {
    default void sayHello() {
        System.out.println("Hello from Farewell");
    }
}
class Person implements Greeting, Farewell {
    @Override
    public void sayHello() {
        Greeting.super.sayHello();
        System.out.println("And hello from Person");
} }
public class Test {
    public static void main(String[] args) {
        Person p = new Person();
        p.sayHello();
    }
}
 ```

The output is

 `Hello from Greeting`

 `And hello from Person`

The `Person` implements two interfaces with the same name of default method. So `Person` needs to explicitly override, which is `Greeting` here. So the output is from `Greeting`


## Question 3. Convert the following anonymous class to a lambda expression. Explain each step of the conversion process.
```java
Comparator<String> comparator = new Comparator<String>() {
    @Override
    public int compare(String s1, String s2) {
        return s1.length() - s2.length();
    }
}
```

Step1: Remove boilerplate (class declaration, method name, @Override)

```java
Comparator<String> comparator = new Comparator<String>() {
    (String s1, String s2) {
        return s1.length() - s2.length();
    }
}

```

Step2: Remove parameter types 
```java
Comparator<String> comparator = new Comparator<String>() {
    ( s1, s2) {
        return s1.length() - s2.length();
    }
}

```

Step3: Remove braces {} and 'return' keyword since it's a single statement

```java
Comparator<String> comparator = new Comparator<String>() {
    ( s1, s2) -> s1.length() - s2.length();
    
}

```


## Question 4. Which of the following lambda expressions are valid? For invalid ones, explain the reason.

```java
// A
Runnable r = () -> System.out.println("Running");
// B
Predicate<String> p = s -> return s.isEmpty();
// C
Function<Integer, Integer> f = x -> { x * 2; };
// D
Consumer<String> c = (String s) -> System.out.println(s);
// E
BiFunction<Integer, Integer, Integer> bi = (a, b) -> a + b;
// F
Supplier<String> sup = () -> { return "Hello"; };

```

`A` is valid.

`B` is invalid.

If there's no {}, `return` is not needed.

Correct way:

`Predicate<String> p = s -> s.isEmpty();`

or

`Predicate<String> p = s -> {return s.isEmpty(); };`


`C` is invalid.

when using `{}`, the statements need `return`

Corrcet way should be:

`Function<Integer, Integer> f = x -> { return x * 2; };`

or

Function<Integer, Integer> f = x -> x * 2 ;


`D` is valid.

`E` is valid.

`F` is valid.


## Question 5. Match each lambda expression with its corresponding method reference. Explain the type of each method reference (Static, Bound Instance, Unbound Instance, or Constructor).

```
// Lambda expressions:
// 1. x -> System.out.println(x)
// 2. s -> s.toUpperCase()
// 3. x -> Math.abs(x)
// 4. () -> new ArrayList<>()
// 5. (s1, s2) -> s1.compareTo(s2)
// Method references:
// A. ArrayList::new
// B. System.out::println
// C. Math::abs
// D. String::toUpperCase
// E. String::compareTo

```
1 -> B Bound Instance

2 -> D Unbound Instance

3 -> C Static

4 -> A Constructor

5 -> E Unbound Instance


## Question 6. What is the difference between Optional.of() and Optional.ofNullable()? What will happen when executing the following code?

```java
String value = null;
Optional<String> opt1 = Optional.of(value);
Optional<String> opt2 = Optional.ofNullable(value);
System.out.println(opt1.isPresent());
System.out.println(opt2.isPresent());
```

Optional.of doesn't allow `null` value inside. If there's a null passed in would give error.

Optional.ofNullable() means it could be `null`, `null` passed in as parameter is allowed.

The output would be NPE

`System.out.println(opt1.isPresent());` the execution would be stopped by this line.

## Question 7. What will be the output of the following code? Explain the difference between orElse() and orElseGet().

```java
public class Test {
    public static String createDefault() {
        System.out.println("Creating default value");
        return "Default";
    }
    public static void main(String[] args) {
        Optional<String> opt = Optional.of("Hello");
        System.out.println("--- Using orElse ---");
        String result1 = opt.orElse(createDefault());
        System.out.println("Result: " + result1);
        System.out.println("--- Using orElseGet ---");
        String result2 = opt.orElseGet(() -> createDefault());
        System.out.println("Result: " + result2);
    } 
}
```

Output is:

```
--- Using orElse ---
Creating default value
Result: Hello
--- Using orElseGet ---
Result: Hello
```

orElse() eagerly evaluates its argument, while orElseGet() lazily evaluates the Supplier only when the Optional is empty.

## Question 8. Explain the difference between map() and flatMap() in Stream API. Given the following class structure, write code to get a list of all product names from all orders.

```java
class Order {
    private List<Product> products;
    public List<Product> getProducts() { return products; }
}
class Product {
    private String name;
    public String getName() { return name; }
}
// Given: List<Order> orders
// Write code to get: List<String> allProductNames

```
map() is used for one-to-one transformation, where each element is converted into another single element.

flatMap() is used for one-to-many transformation, where each element produces a stream (or collection) of elements, and then all results are flattened into a single stream.

```java

List<String> allProductNames = orders.stream()
                                    .mapflat(order -> order.getProducts().stream())
                                    .map(Product::getName)
                                    .collect(Collectors.toList());


```

## Question 9. What will be the output of the following code? Explain the concept of lazy evaluation in Stream API.

```java
List<Integer> numbers = Arrays.asList(1, 2, 3, 4, 5);
Stream<Integer> stream = numbers.stream()
    .filter(n -> {
        System.out.println("Filtering: " + n);
        return n % 2 == 0;
})
.map(n -> {
        System.out.println("Mapping: " + n);
        return n * 10;
    });
System.out.println("Stream created");
System.out.println("Calling findFirst...");
Optional<Integer> result = stream.findFirst();
System.out.println("Result: " + result.orElse(-1));

```

Output is:
```
Stream created
Calling findFirst...
Filtering: 1
Filtering: 2
Mapping: 2
Result: 20

```

Lazy evaluation means that intermediate operations like filter() and map() are not executed until a terminal operation is called.

The elements are processed one by one, and the computation stops as soon as the result is determined.

## Question 10. Analyze the following code. What is wrong with it? How would you fix it?

```java
public class ProductService {
    public void processProducts(Optional<List<Product>> productsOpt) {
        if (productsOpt.isPresent()) {
            List<Product> products = productsOpt.get();
            for (Product p : products) {
                process(p);
            }
} }
    public Optional<BigDecimal> calculateTotal(List<Product> products) {
        if (products == null || products.isEmpty()) {
            return null;
        }
        BigDecimal total = products.stream()
            .map(Product::getPrice)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        return Optional.of(total);
    }
}

```

1. `processProducts()` uses `isPresent()` and `get()`, which is not recommended. It defeats the purpose of using `Optional`.
2. `calculateTotal()` returns null even though the return type is `Optional<BigDecimal>`. This is incorrect.

```java

// fixed version

public class ProductService {

    public void processProducts(Optional<List<Product>> productsOpt) {
        productsOpt.ifPresent(products -> products.forEach(this::process));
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

    private void process(Product p) {
        // processing logic
    }
}

```





