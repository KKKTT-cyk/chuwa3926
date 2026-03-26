Question 1:
A functional interface is an interface with exactly one abstract method and can have multiple default and static methods. We use @FunctionalInterface for annotation and it is not mandatory (recommended)
Two examples: Function<T,R>; R apply(T t)
BiFunction<T,U,R>; method: R apply (T t, U u)

Question 2:
Hello from Greeting
And hello from Peron

because Person sayHello used Greeting interface. When a class used two interfaces it will get diamond interitance problems. To solve that, we must overwrite that method.
Greeting.super.sayHello() is the standard way to call father interface method.

Question 3:
1. Copy the return type, return variable;
2. Copy the paramters, no types and place in a bracket
3. Since it is one line function, put the line afterr return to the returned value.
4. Use "return type Return Variable = parameter -> return value;" structure as the return type.
Comparator<String> comparator = (s1,s2) -> s1.length()-s2.length();

Question 4:
ADEF
B: either we omit the return or place the return statement into big brackets {}.
C: in the {} we must have return statement. Inside the {}, this is an expression but not a statement.

Question 5:
1B 2D 3C 4A 5E
this is very trival the return type must match with the return type of the method reference. Also the function description must match.

Question 6: 
when entering null as the parameter,
Optional.of() returns NullPointerException
Optional.ofNullable() returns optional.empty()
executing the code, it will return:
NullPointerException
optional.empty()

Question 7:
--- Using orElse ---
Creating default value
Result: Hello
--- Using orElseGet ---
Result: Hello

orElse(): regardless of opt is null, createDefault() will be executed.
orElseGet() use lazy loading, createDefault() will be executed only if opt is null.

Question 8:
map: it is a 1 to 1 function.
flatmap: it is a 1 to multi functtion, like to line is mapped to a flat plane; a dot is mapped to a line.

return orders.stream().flatmap(order -> order.getProducts().stream()).map(Product::getName).collect(Collectors.toList())

Question 9:
Stream created
Calling findFirst...
Filtering: 1
Filtering: 2
Mapping: 2
Result: 20

lazy evaluation: it will only execute when the ending operation were readed. Also it will only execute once after we find one satisfactory. So 4 will not be read.

Question 10:
1. In the first function, NPE conditions were NOT considered.
2. in options, we cannot return null, we can only return optional.empty
3. the result of reduce may be null, so we need to return optional<BigDecimal>
public class ProductService { 
public void processProducts(Optional<List<Product>> productsOpt) { 
        Optional.ofNullable(products).ifPresent(list -> list.forEach(this::process));
    } 
public Optional<BigDecimal> calculateTotal(List<Product> products) { 
if (products == null || products.isEmpty()) { 
return optional.empty(); 
        } 
        BigDecimal total = products.stream() 
            .map(Product::getPrice) 
            .reduce(BigDecimal.ZERO, BigDecimal::add); 
return Optional.of(total); 
    } 
}