# Java OOP Homework 2 Answers
**Submitted by:** Liwen Wang

## Question 1
**Method overloading** means multiple methods have the same name but different parameter lists (number, type, or order) in the same class.
- It is determined at **compile time**.
- It belongs to **compile-time polymorphism** (static polymorphism).

**Method overriding** means a subclass provides its own implementation of a method that is inheritated from its parent class.
- It is determined at **runtime**.
- It belongs to **runtime polymorphism** (dynamic polymorphism).

---

## Question 2
### Output
```java
Bark!
````

### Reason

`a` is a reference of type `Animal`, but it points to a `Dog` object.
`Dog` overrides `makeSound()`.
In Java, overridden methods are resolved at runtime based on the **actual object type**, not the reference type.

So `Dog`'s version of `makeSound()` runs and outputs `Bark!`.


---

## Question 3

Java does **not** support multiple inheritance with classes because it can create ambiguity.

### Diamond Problem

Suppose:

* class `A` has a method `show()`
* class `B` extends `A`
* class `C` extends `A`
* class `D` extends both `B` and `C`

Then if `D` calls `show()`, Java would not know whether to use the version from `B` or `C`.
This ambiguity is called the **Diamond Problem**.

### How Java solves it

* Java allows a class to extend **only one class**.
* Java allows implementing **multiple interfaces** instead.
* If two interfaces provide conflicting default methods, the implementing class must explicitly override the method and resolve the conflict.

---

## Question 4

This code will **not compile**.

### Reason

`Shape` is an **abstract class**, and abstract classes cannot be instantiated directly. So the compiler will give an error similar to:

```java
Shape is abstract; cannot be instantiated
```

---

## Question 5

**Abstract class**

* Can have **abstract methods** and **concrete methods**.
* Can have **instance fields**.
* Can have **constructors**.
* A class can extend only **one** abstract class.

**Interface**

* Mainly defines a **contract** of behavior.
* Methods are abstract by default (though Java also allows `default` and `static` methods).
* Fields are implicitly `public static final` constants.
* Has no normal instance state like an abstract class.
* A class can implement **multiple interfaces**.

**An interface is preferred** when unrelated classes need to share the same capability.

**Example:** `Flyable`

`Bird`, `Airplane`, and `Drone` are not in the same inheritance hierarchy, but they all share the behavior `fly()`. So they can implement an interface `Flyable`.

```java
interface Flyable {
    void fly();
}
```

---

## Question 6

### Output

```java
Animal eating
Meow!
```

### Reason

```java
Animal a = new Cat(); // upcasting
```

This is **upcasting**: treating a subclass object (`Cat`) as a parent type (`Animal`).
Upcasting is safe and happens automatically.

```java
a.eat();
```

`eat()` is defined in `Animal`, so this works and prints:

```java
Animal eating
```

```java
// a.meow();
```

This would not compile, because the reference type is `Animal`, and `Animal` does not have a `meow()` method.

```java
if (a instanceof Cat) {
    Cat c = (Cat) a; // downcasting
    c.meow();
}
```

This is **downcasting**: converting the parent reference back to the child type.
After downcasting, `meow()` becomes accessible, so it prints:

```java
Meow!
```

### Upcasting vs Downcasting

**Upcasting** means converting a subclass object → superclass reference. It is safe and automatic.

**Downcasting** means converting a superclass reference → subclass reference. It requires an explicit cast and may cause a runtime error if the object is not actually that subclass.

## Question 7

### Rules for overriding `equals()`

When overriding `equals()`, it should follow these rules:

1. **Reflexive**: `x.equals(x)` must be `true`
2. **Symmetric**: if `x.equals(y)` is `true`, then `y.equals(x)` must also be `true`
3. **Transitive**: if `x.equals(y)` and `y.equals(z)` are `true`, then `x.equals(z)` must be `true`
4. **Consistent**: repeated calls should return the same result as long as the data does not change
5. **Non-null**: `x.equals(null)` must be `false`

Also, the method signature must be exactly:

```java
public boolean equals(Object obj)
```

### Why also override `hashCode()`

Because Java collections like HashMap and HashSet rely on both methods together. If you override only equals() but not hashCode(), objects that are considered equal may end up in different hash buckets, causing incorrect behavior. 

For example, we consider two instances of `Person` `p1`, `p2` equal if they have the same name. But `hashCode()` (from `Object`) is based on memory address, so their hashCode will be different, which violate the rule that Jave defined: "If two objects are equal according to equals(), they must return the same hashCode()".

---

## Question 8

### Shallow copy

A shallow copy copies the outer object, but does **not** create copies of nested objects.

If `Person` has a field `Address address`, then in a shallow copy:
* the new `Person` object gets a new `Person` instance,
* but both `Person` objects point to the **same `Address` object**.

So if one changes the address, the other sees the change too.

### Deep copy

A deep copy copies the outer object **and** also creates copies of nested objects.

So in a deep copy:
* the new `Person` gets its **own `Address` object**,
* changes to one address do not affect the other.

---

## Question 9

### Output

```java
Taking off from Flyable
```

### Reason

Both interfaces define a default method named `takeOff()`:

* `Flyable.takeOff()`
* `Swimmable.takeOff()`

That creates a conflict, so `Duck` must override the method:

```java
@Override
public void takeOff() {
    Flyable.super.takeOff();
}
```

This explicitly chooses the `Flyable` version.

So the output is:

```java
Taking off from Flyable
```

---

## Question 10

**Valid overloads:** Method A, B

**Not valid:** Method C, D. Because they still have the same parameter list `(int, int)`.

---

## Question 11

### Java code

```java
interface Drawable {
    void draw();
}

abstract class Shape {
    protected String color;

    public Shape(String color) {
        this.color = color;
    }

    public abstract double getArea();

    public abstract double getPerimeter();

    public String getColor() {
        return color;
    }
}

class Rectangle extends Shape implements Drawable {
    private double width;
    private double height;

    public Rectangle(String color, double width, double height) {
        super(color);
        this.width = width;
        this.height = height;
    }

    @Override
    public double getArea() {
        return width * height;
    }

    @Override
    public double getPerimeter() {
        return 2 * (width + height);
    }

    @Override
    public void draw() {
        System.out.println("Drawing a " + color + " rectangle");
    }
}

class Circle extends Shape implements Drawable {
    private double radius;

    public Circle(String color, double radius) {
        super(color);
        this.radius = radius;
    }

    @Override
    public double getArea() {
        return Math.PI * radius * radius;
    }

    @Override
    public double getPerimeter() {
        return 2 * Math.PI * radius;
    }

    @Override
    public void draw() {
        System.out.println("Drawing a " + color + " circle");
    }
}

public class TestShapes {
    public static void main(String[] args) {
        Shape[] shapes = {
            new Rectangle("Red", 4.0, 5.0),
            new Circle("Blue", 3.0)
        };

        for (Shape shape : shapes) {
            System.out.println("Area: " + shape.getArea());
            System.out.println("Perimeter: " + shape.getPerimeter());

            if (shape instanceof Drawable) {
                ((Drawable) shape).draw();
            }

            System.out.println();
        }
    }
}
```

### Example output

```java
Area: 20.0
Perimeter: 18.0
Drawing a Red rectangle

Area: 28.274333882308138
Perimeter: 18.84955592153876
Drawing a Blue circle
```

---

## Question 12

### Java code

```java
import java.util.Objects;

class Product {
    private String id;
    private String name;
    private double price;

    public Product(String id, String name, double price) {
        this.id = id;
        this.name = name;
        this.price = price;
    }

    @Override
    public String toString() {
        return "Product{id='" + id + "', name='" + name + "', price=" + price + "}";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        Product other = (Product) obj;
        return Objects.equals(this.id, other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}

public class TestProduct {
    public static void main(String[] args) {
        Product p1 = new Product("P001", "Apple", 1.99);
        Product p2 = new Product("P001", "Orange", 2.99);

        System.out.println("p1.equals(p2): " + p1.equals(p2));
        System.out.println("p1.hashCode() == p2.hashCode(): " + (p1.hashCode() == p2.hashCode()));
        System.out.println(p1);
        System.out.println(p2);
    }
}
```

### Expected output

```java
p1.equals(p2): true
p1.hashCode() == p2.hashCode(): true
Product{id='P001', name='Apple', price=1.99}
Product{id='P001', name='Orange', price=2.99}
```