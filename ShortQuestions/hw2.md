# HW2
## Question 1. What is the difference between method overloading and method overriding? In which type of polymorphism does each belong?

- **Overloading**

    * must be in the same class
    * must be the same method name
    * must be different parameters
    * could be different return value
    * could be different access modifier
    * could be static
  
    Overloading is compile-time polymorphism. The compiler knows which method to call during compiling, determined by parameters.
    
    E.g.

    `add(int, int)` 
    
    compiler would know to call this add() with two int parameters.


- **Overriding**
  
    * must be within parent class and child class
    * must be the same method name
    * must be the same parameters
    * must be the same return value
    * cannot be with more strict access modifier
    * cannot be static

    Override is run-time polymorphism. 

    The compiler only knows the parent class during compiling. It has to come to run-time to know the exact object created.

    E.g.

    ```java
    Animal a = new Dog();
    a.speak();
    ```

    Output: bark


## Question 2. What will be the output of the following code? Explain why.
```java
class Animal {
    public void makeSound() {
        System.out.println("Some sound");
    }
}
class Dog extends Animal {
    @Override
    public void makeSound() {
        System.out.println("Bark!");
    } 
}
public class Test {
    public static void main(String[] args) {
        Animal a = new Dog();
        a.makeSound();
    }
}
```

Output is `Bark!`

The subclass `Dog` overrides the `makeSound()` method from the parent class `Animal`.  
Although the reference type is `Animal`, the actual object is a `Dog`.  
Therefore, the `makeSound()` method in `Dog` is executed.

## Question 3. Why does Java NOT support multiple inheritance with classes? What is the "Diamond Problem"? How does Java solve this issue?

If a subclass extends two parent classes, the override of the same method would have conflict.

Java solves this issue by not allowing multiple inheritance with classes.

Instead, Java allows multiple inheritance through interfaces. A class can implement multiple interfaces, but it must provide its own implementation for the methods, which removes ambiguity


## Question 4. What will happen when you try to compile and run the following code? Explain your answer.
```java
abstract class Shape {
    public abstract double getArea();
}
public class Test {
    public static void main(String[] args) {
        Shape s = new Shape();
        System.out.println(s.getArea());
    }
}
```
The code will cause a compile-time error.

An abstract class cannot be instantiated

## Question 5. What is the difference between an abstract class and an interface? Give one scenario where you would prefer using an interface over an abstract class.

The main difference between an abstract class and an interface is that an abstract class can contain both abstract methods and implemented methods, while an interface mainly defines method declarations.

### Scenario that better to use interface:


```java
interface Flyable {
    void fly();
}
```
Classes implementing the interface defined as a behavior

```java
class Bird implements Flyable {
    public void fly() {
        System.out.println("Bird is flying");
    }
}

class Plane implements Flyable {
    public void fly() {
        System.out.println("Plane is flying");
    }
}

class Drone implements Flyable {
    public void fly() {
        System.out.println("Drone is flying");
    }
}
```

Different classes such as Bird, Plane, and Drone can all fly, but they are not closely related in inheritance. So it's unnecessary to use abstract class.


## Question 6. What will be the output of the following code? Explain the concept of upcasting and downcasting.
```java
class Animal {
    public void eat() {
        System.out.println("Animal eating");
    }
}
class Cat extends Animal {
    public void meow() {
        System.out.println("Meow!");
    }
}
public class Test {
    public static void main(String[] args) {
        Animal a = new Cat(); 
        a.eat();

        if(a instanceOf Cat) {
            Cat c = (Cat) a;
            c.meow();
        }
    }    
}
```
Output is:

`Animal eating`

`Meow!`

Animal `a = new Cat()` is an example of upcasting, where a child object is assigned to a parent reference.
The instanceof operator checks whether the object is of type Cat.
Then `(Cat) a` performs downcasting, allowing access to the `meow()` method defined in the Cat class.


## Question 7. What are the rules for overriding the equals() method? Why must we also override hashCode() when we override equals()?

Equal objects must have equal hash codes. But Equal hash codes do not guarantee equal objects.

We want to compare the hashcode based on passed in string instead of the code provided by Object which is typically based on the object's memory address.So the override of hashcode in class in necessary.


## Question 8. What is the difference between shallow copy and deep copy? Given an object Person with a field Address address, explain what happens to the address field in each type of copy.

In a shallow copy, the reference to the address object is copied instead of creating a new address object, so modifying the address through one object will affect the other.


- Shallow
```java
List<List<Integer>> res = new ArrayList<>();
List<Integer> path = new ArrayList<>();

path.add(1);
res.add(path);

path.add(2);
res.add(path);

System.out.println(res);

// Output is : [[1,2],[1,2]]
```

- Deep
```java
List<List<Integer>> res = new ArrayList<>();
List<Integer> path = new ArrayList<>();

path.add(1);
res.add(new ArrayList<>(path));

path.add(2);
res.add(new ArrayList<>(path));

System.out.println(res);

// Output is : [[1],[1,2]]
```


## Question 9. What will be the output of the following code? Explain why.
```java
interface Flyable {
    default void takeOff() {
        System.out.println("Taking off from Flyable");
    }
}
interface Swimmable {
    default void takeOff() {
    System.out.println("Diving in from Swimmable");
    }
}
class Duck implements Flyable, Swimmable {
    @Override
    public void takeOff() {
        Flyable.super.takeOff();
    } 
}
public class Test {
    public static void main(String[] args) {
        Duck d = new Duck();
        d.takeOff();
    }
}
```
Output is `Taking off from Flyable`

When multiple interfaces define the same default method,
the implementing class must override the method and explicitly choose which interface implementation to use.

It solved Diamond Problem.

## Question 10. Consider the following code. Which methods are valid overloads of calculate(int a, int b)? Which are NOT valid and why?
```java
public class Calculator {
    public int calculate(int a, int b) {return a + b; }
// Method A
    public int calculate(int a, int b, int c) {
        return a + b + c;
}
// Method B
    public double calculate(double a, double b) {
        return a + b;
}
// Method C
    public double calculate(int a, int b) {
        return (double)(a + b);
}
// Method D
    private int calculate(int x, int y) {
        return x * y;
} }
```
`A` `B` are valid.

In Java, method overloading is determined by the method name and parameter list. Return type and access modifiers are not considered part of the method signature. Therefore, methods C and D cause compilation errors because they have the same parameter list as the original method.








