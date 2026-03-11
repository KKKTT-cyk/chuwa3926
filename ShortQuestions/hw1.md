# Java OOP Homework 1 Answers
**Submitted by:** Liwen Wang

## Question 1

**JDK** means Java Development Kit. It is used to write, compile, and run Java programs. It contains JRE, compiler (javac), and debugger and development tools.

**JRE** means Java Runtime Environment. It provides the environment needed to run Java programs. It contains JVM, core Java libraries, and other runtme components.

**JVM** means Java Virtual Machine. It is the component that actually runs compiled Java programs (Java bytecode).

## Question 2

```java
int a = 10;
int b = a;
b = 20;
System.out.println(a);
```

**Output:**

```java
10
```

**Because** `b` gets a copy of the value of `a`, that is, 10, so changing `b` later does not affect `a`.

## Question 3

```java
int[] arr1 = {1, 2, 3};
int[] arr2 = arr1;
arr2[0] = 100;
System.out.println(arr1[0]);
```

**Output:**

```java
100
```

**Because** `arr2` is assigned with the reference to the same object that `arr1` refers to. So changing the array through `arr2` also changes what `arr1` refers to.

## Question 4

```java
String s1 = "hello";
String s2 = "hello";
String s3 = new String("hello");
System.out.println(s1 == s2);
System.out.println(s1 == s3);
System.out.println(s1.equals(s3));
```

**Output:**

```java
true
false
true
```

**Because** `s1` and `s2` both point to the same string literal in the string pool, `==` compares memory address, so `s1 == s2` is `true`. `s3` is created with `new`, so it is a different object, making `s1 == s3` false. `equals()` compares content, so `s1.equals(s3)` is `true`.

## Question 5

* **final variable**: cannot be reassigned after initialization.
* **final method**: cannot be overridden in a subclass.
* **final class**: cannot be extended.

## Question 6

A **static variable** belongs to the class itself and is shared by all objects (instances) of the class. It is accessed using ClassName.variable.

An **instance variable** belongs to an instance, so every object (instance) has its own copy of the variable. It is accessed using object.variable.

Use a static variable when all objects should share the same value.
**Example use of static variable:**
A `school` variable that is shared among all students of a school.

```java
class Student {
    static String school = "XXX";  // static variable
    String name;                   // instance variable

    Student(String name) {
        this.name = name;
    }
}
```

## Question 7

```java
public class Test {
    public static void main(String[] args) {
        final int x = 10;
        x = 20;
        System.out.println(x);
    }
}
```

This code will **not compile**. A `final` variable can only be assigned once, so `x = 20;` causes a compile-time error.

## Question 8

The four pillars of OOP are:

1. **Abstraction**: hiding implementation details and showing only essential behavior.
2. **Polymorphism**: allowing the same method call to behave differently depending on the object.
3. **Inheritance**: allowing one class to reuse and extend another class.
4. **Encapsulation**: wrapping data and methods together in one class and controlling access to the data.

## Question 9

**Encapsulation** means hiding the internal state of an object and requiring access through methods. We make instance variables `private` to protect the object's data, and use public getters/setters to control and validate how the data is read or changed.

## Question 10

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

**Output:**

```java
3
```

`count` is static and shared by all objects. Each time a `Counter` object is created, the constructor increments `count` by 1. Three objects are created, so the final value of `count` is 3.

## Question 11

```java
public class Student {
    private String name;
    private int age;
    private double grade;

    public Student(String name, int age, double grade) {
        this.name = name;
        this.age = age;
        this.grade = grade;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public double getGrade() {
        return grade;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setAge(int age) {
        if (age >= 1 && age <= 150) {
            this.age = age;
        } else {
            System.out.println("age must be between 1 and 150");
        }
    }

    public void setGrade(double grade) {
        if (grade >= 0.0 && grade <= 100.0) {
            this.grade = grade;
        } else {
            System.out.println("grade must be between 0.0 and 100.0");
        }
    }

    public static void main(String[] args) {
        Student s = new Student("Alice", 20, 95.0);

        System.out.println("Name: " + s.getName());
        System.out.println("Age: " + s.getAge());
        System.out.println("Grade: " + s.getGrade());

        s.setAge(22);
        s.setGrade(90.0);
        System.out.println("After valid update:");
        System.out.println("Age: " + s.getAge());
        System.out.println("Grade: " + s.getGrade());

        s.setAge(-5);
        s.setGrade(120.0);
        System.out.println("After invalid update:");
        System.out.println("Age: " + s.getAge());
        System.out.println("Grade: " + s.getGrade());
    }
}
```

## Question 12

```java
public class BankAccount {
    private String accountNumber;
    private double balance;

    public BankAccount(String accountNumber) {
        this.accountNumber = accountNumber;
        this.balance = 0;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public double getBalance() {
        return balance;
    }

    public boolean deposit(double amount) {
        if (amount > 0) {
            balance += amount;
            return true;
        }
        return false;
    }

    public boolean withdraw(double amount) {
        if (amount > 0 && balance >= amount) {
            balance -= amount;
            return true;
        }
        return false;
    }

    public static void main(String[] args) {
        BankAccount account = new BankAccount("000000000");

        System.out.println("Account Number: " + account.getAccountNumber());
        System.out.println("Initial Balance: " + account.getBalance());

        System.out.println("Deposit 500: " + account.deposit(500));
        System.out.println("Balance: " + account.getBalance());

        System.out.println("Withdraw 200: " + account.withdraw(200));
        System.out.println("Balance: " + account.getBalance());

        System.out.println("Withdraw 400: " + account.withdraw(400));
        System.out.println("Balance: " + account.getBalance());

        System.out.println("Deposit -10: " + account.deposit(-10));
        System.out.println("Balance: " + account.getBalance());
    }
}
```
