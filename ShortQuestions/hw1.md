# Jiaen_Xu_HW1
## Question 1. What is the difference between JDK, JRE, and JVM? Which one do you need to run a compiled Java program? 

JDK > JRE > JVM				
			
JDK = JRE + other development toolkit (java, javac, jar, etc.)

JRE = JVM + standard java library to run java codes

JVM = execute java code / run .class files / memory management / garbage collector / threads management

## Question 2. Given the following code, what will be printed and why? 	

```java
int a = 10;
int b = a;
b = 20;
System.out.println(a);
```


Output is 10. Primitive types store actual values, so assigning b = a copies the value 10.

Changing b later does not affect a.

## Question 3. Given the following code, what will be printed and why?
```java
int[] arr1 = {1, 2, 3};
int[] arr2 = arr1;
arr2[0] = 100;
System.out.println(arr1[0]);
```
The output is 100.

Arrays in Java is reference type.

When arr2 = arr1, the reference to the same array object is copied.

So both variables point to the same array, and modifying arr2[0] also changes arr1[0].

## Question 4. What is the output of the following code? Explain your answer.	
```java
String s1 = "hello";
String s2 = "hello";
String s3 = new String("hello");
System.out.println(s1 == s2);
System.out.println(s1 == s3);
System.out.println(s1.equals(s3));
```
Answer: true, false, true.

S1: a new object in string constant pool

S2: reference to the same object in constant pool cuz it’s already existed.

S3: a new object in the heap.


So s1 has the same address of s2, that’s the first true;

S1 has a different address of s3, that’s the second false;

S1 has the same value of s3, that’s the third true. (string overrided equals() to make it compare value)

## Question 5. What is the difference between final variable, final method, and final class?

Final variable: 

Primitive type can only be assigned value for once, cannot be changed later.

Reference type can be changed in terms of objects, but the reference address is unchangeable 

E.g. 

`list.add(2)` allowed


`list = new ArrayList<>()` is not allowed

## Question 6. What is the difference between static variable and instance variable? Give a simple example of when you would use a static variable.

An instance variable belongs to an object, and each object has its own copy.

A static variable belongs to the class and is shared by all instances.

For example, a static variable can be used to count how many objects of a class have been created as a counter.

## Question 7. What will happen when you try to compile and run this code?
```java
public class Test {
    public static void main(String[] args) {
        final int x = 10;
        x = 20;
        System.out.println(x);
    }
}
```

Answer is compile error. Final primitive cannot be modified.


## Question 8. List the four pillars of Object-Oriented Programming and briefly explain each one in one sentence.

- **Inheritance:**

    Inheritance allows a class to acquire the properties and methods of another class, enabling code reuse and hierarchical relationships.

- **Encapsulation:**

    Encapsulation hides internal data and implementation details of a class and exposes them through controlled access using methods (e.g., getters and setters).

- **Polymorphism:**

    Polymorphism allows the same method name to behave differently depending on the object or context, typically through method overriding or overloading.

- **Abstraction:**

    Only essential features are exposed while implementation details are hidden.

## Question 9. What is encapsulation? Why do we make instance variables private and provide public getter/setter methods?

Encapsulation is the concept of bundling data and methods inside a class and restricting direct access to the internal state of the object.

That helps protect data integrity, control how data is modified and hide implementation details.

## Question 10. What is the output of the following code?
```java
public class Counter {
    static int count = 0;

    public Counter() {
        count++;
    }

    public static void main(String[] args) {
        Counter c1 = new Counter();
        Counter c2 = new Counter();
        Counter c3 = new Counter();
        System.out.println(Counter.count);
    } 
}
```

Answer is 3.






















