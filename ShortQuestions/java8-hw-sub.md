# Question 1

Functional interface is an interface with one abstract method. We ususally use `@FuncionalInterface` to annotate an interface as functional interface and compiler will check if it breaks its definition. This annotation is not mandatory. 

example java functional interface

```java
interface Comparator<T>{
   int compare(T a, T b);// This abstract method compare two instances of T and return an interger as result, 0 means a equals b, >0 mean a is larger than b, <0 means a is smaller than b;
}

interface Consumer<T>{
   void accept(T t); // This abstract method accept an instance of T and does processing logic in method body
}
```



# Question 2

```
Hello from Greeting
And hello from Person
```



# Question 3

```java
Comparator<String> comparator = new Comparator<String>() {
@Override
public int compare(String s1, String s2) {
return s1.length() - s2.length();
}
}
```

Convert the following anonymous class to a lambda expression. Explain each step of the

conversion process

TODO: do the middle step for me

Result

```java
Comparator<String> comparator = (s1, s2)-> s1.length()- s2.length();
```

# Question 4

```java
// A valid
Runnable r = () -> System.out.println("Running");
// B invalid, no need for return
Predicate<String> p = s -> return s.isEmpty();
// C invalid, there should be a `return` before `x * 2`
Function<Integer, Integer> f = x -> { x * 2; };
// D valid
Consumer<String> c = (String s) -> System.out.println(s);
// E valid
BiFunction<Integer, Integer, Integer> bi = (a, b) -> a + b;
// F valid
Supplier<String> sup = () -> { return "Hello"; };
```

# Question 5

```java
// Lambda expressions & Method references
// 1. x -> System.out.println(x)	// B. System.out::println   // bound instance method reference
// 2. s -> s.toUpperCase()	// D. String::toUpperCase  // unbound instance method reference
// 3. x -> Math.abs(x)	// C. Math::abs  // static method reference
// 4. () -> new ArrayList<>()	// A. ArrayList::new	// constructor
// 5. (s1, s2) -> s1.compareTo(s2)	// E. String::compareTo	// unbound instanec

```

# Question 6

When we run this code snippet, it will throw null pointer exception at line `Optional<String> opt1 = Optional.of(value);`

# Question 7

```
--- Using orElse ---
Creating default value
Result: Hello
--- Using orElseGet ---
Result: Hello
```

the supplier method is always called in `orElse` and it's only called when the optional value is null in `orElseGet`. Thus supplier in `orElseGet`  is ususally expensive method call

# Question 8

Flatmap can map every object in a stream into another type of object and if the output is also a stream, it will aggregate all streams into one and it can also flatten `Optional<Optional<T>>`into `Optional<T>`

```java

List<String> allProductNames = orders.stream()
    .flatMap(order -> order.getProducts().stream()) // Stream<Product>
    .map(Product::getName)                          // Stream<String>
    .toList();                                      // or collect(Collectors.toList())

```

# Question 9

```
Stream created
Calling findFirst...
Filtering: 1
Filtering: 2
Mapping: 2
Result: 20
```

lazy evaluations in stream APIs mean a series of stream operations won't be started until a terminal operation, e.g getFirst, count, collect,  is called.



# Question 10

### Problems in the Code

1. **Misuse of Optional as a method parameter**
   - `Optional<List<Product>>` should not be used as a parameter.
   - It forces callers to wrap values in Optional and leads to anti-patterns like `isPresent()` + `get()`.

2. **Using isPresent() and get()**
   - This defeats the purpose of Optional and is مشابه to manual null checks.

3. **Returning null from a method that returns Optional**
   - `calculateTotal` returns `null` instead of `Optional.empty()`.
   - This breaks the contract of Optional and can cause `NullPointerException`.

4. **Inconsistent API design**
   - One method misuses Optional as input, another misuses it as output.

---

### Fixed Version

```java
public class ProductService {

    public void processProducts(List<Product> products) {
        if (products == null || products.isEmpty()) {
            return;
        }
        products.forEach(this::process);
    }

    public Optional<BigDecimal> calculateTotal(List<Product> products) {
        return Optional.ofNullable(products)
                .filter(list -> !list.isEmpty())
                .map(list -> list.stream()
                        .map(Product::getPrice)
                        .reduce(BigDecimal.ZERO, BigDecimal::add));
    }

    private void process(Product p) {
        // processing logic
    }
}