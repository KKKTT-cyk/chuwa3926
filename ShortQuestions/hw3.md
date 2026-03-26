# Java OOP Homework 3 Answers
**Submitted by:** Liwen Wang

## Question 1
### Java Exception Hierarchy
```text
Object
 └── Throwable
      ├── Error
      └── Exception
           ├── RuntimeException
           └── Checked exceptions
```

The two main branches under `Throwable` are `Error` and `Exception`.

`Error` represents serious problems that usually come from the JVM or system environment. These are generally not meant to be handled by application code.

Two examples of `Error` are: `OutOfMemoryError`, `StackOverflowError`.

`Exception` represents conditions that an application may want to catch and handle. Includes both checked and unchecked exceptions.

Two examples of `Exception` are: `IOException` for `Checked exceptions`, and `NullPointerException` for `RuntimeException` (Unchecked).

---

## Question 2
### Checked Exception vs Unchecked Exception

**Checked Exception**
- Checked at compile time.
- The compiler forces you to handle it with `try-catch` or declare it with `throws`.
- Examples:
  - `IOException`
  - `SQLException`

**Unchecked Exception**
- Not checked at compile time.
- Usually caused by programming mistakes.
- The compiler does **not** force you to handle them.
- Examples:
  - `NullPointerException`
  - `ArithmeticException`


**The compiler force you to handle Checked exceptions**.

---

## Question 3
### Output and Explanation
Code output:
```text
try
finally
3
```

### Why?
- The `try` block executes first, so it prints `try`.
- `return 1` is prepared, but before the method actually returns, the `finally` block runs.
- The `finally` block prints `finally` and returns `3`.
- The return in `finally` overrides the earlier return from `try`.

---

## Question 4
### Difference between `throw` and `throws`

- `throw` is used to actually throw an exception object.
- `throws` is used in a method signature to declare that a method may throw an exception.

Example:
```java
public class ThrowThrowsDemo {
    public static void checkAge(int age) throws Exception {
        if (age < 18) {
            throw new Exception("Age must be at least 18");
        }
        System.out.println("Valid age");
    }

    public static void main(String[] args) {
        try {
            checkAge(16);
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }
}
```

- `throws Exception` declares the possibility.
- `throw new Exception(...)` actually throws it.

---

## Question 5
### What happens when compiling and running?

This code **compiles successfully** because `RuntimeException` is an unchecked exception.

When it runs:
1. The `try` block throws `RuntimeException("Error 1")`.
2. The `catch` block catches it and throws `RuntimeException("Error 2")`.
3. The `finally` block always runs and throws `RuntimeException("Error 3")`.

### Result
The program terminates with an uncaught exception:
```text
Exception in thread "main" java.lang.RuntimeException: Error 3
```

Because the exception thrown in `finally` overrides the earlier exceptions.

---

## Question 6

**Enum cannot extend another class.**

Because every enum in Java already implicitly extends `java.lang.Enum`. Java does not support multiple inheritance of classes.

**Enum can implement an interface.**

Because Java supports implementing multiple interfaces.

---

## Question 7

- `name()` returns the enum constant name.
- `getCode()` returns the custom code assigned in the constructor.
- `ordinal()` returns the position of the constant, starting from `0`.

### Output
```text
PENDING -> 0 -> 0
PROCESSING -> 1 -> 1
COMPLETED -> 2 -> 2
```
---

## Question 8
### Aggregation vs Composition

| Aspect | Aggregation | Composition |
|---|---|---|
| Relationship Type | Weak has-a relationship | Strong part-of relationship |
| Lifecycle | Child can exist independently of parent | Child depends on parent |
| Object Creation Location | Usually created outside and passed in | Usually created inside the owner |
| UML Symbol | Hollow diamond | Filled diamond |
| Example | Library and Book | House and Room |

---

## Question 9
### The relationship between Library and Book is Aggregation.

### Reason
- `Book` objects are created outside the `Library`.
- The library only stores references to books through `addBook(Book book)`.
- A book can still exist without a specific library.

---

## Question 10
### Three key elements of the Singleton pattern are:

1. **Private static instance field**
   - Stores the single object.
2. **Private constructor**
   - Prevents other classes from creating objects directly.
3. **Public static accessor method**
   - Usually `getInstance()` to return the single instance.

### Why must the constructor be private?
If the constructor were public, other classes could call `new Singleton()` and create multiple objects, which would break the singleton rule.

---

## Question 11
### Eager vs Lazy Initialization Singleton

**Eager Initialization**
- The instance is created as soon as the class is initialized. So the object exists even if it is never called/needed.
- Example:
```java
public class EagerSingleton {

    private static final EagerSingleton INSTANCE = new EagerSingleton();

    private EagerSingleton() {}

    public static EagerSingleton getInstance() {
        return INSTANCE;
    }
}
```

**Lazy Initialization**
- The instance is created only when it is needed (first call to getInstance()).
- Example:
```java
public class LazySingleton {

    private static LazySingleton instance;

    private LazySingleton() {}

    public static LazySingleton getInstance() {
        if (instance == null) {
            instance = new LazySingleton();
        }
        return instance;
    }
}
```

### Which one creates the instance first?
- **Eager initialization** creates it first because it happens at class initialization.

---

## Question 12
### This Singleton implementaion is **not correct**.

### Problems
1. The constructor is `public`, so anyone can create multiple objects using `new Singleton()`.
2. It is **not thread-safe**. In a multithreaded program, two threads could both see `instance == null` and create two objects.

### Better version
```java
public class Singleton {
    private static Singleton instance;

    private Singleton() { }

    public static synchronized Singleton getInstance() {
        if (instance == null) {
            instance = new Singleton();
        }
        return instance;
    }
}
```

### Even better version - the Bill Pugh Singleton pattern
```java
public class Singleton {

    private Singleton() { }

    // static inner class
    private static class SingletonHolder {
        private static final Singleton INSTANCE = new Singleton();
    }

    public static Singleton getInstance() {
        return SingletonHolder.INSTANCE;
    }
}
```

---

## Question 13
### `InsufficientBalanceException` and `Wallet`

```java
class InsufficientBalanceException extends Exception {
    public InsufficientBalanceException(String message) {
        super(message);
    }
}

class Wallet {
    private double balance;

    public Wallet(double balance) {
        this.balance = balance;
    }

    public void deposit(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Deposit amount must be greater than 0");
        }
        balance += amount;
    }

    public void withdraw(double amount) throws InsufficientBalanceException {
        if (balance < amount) {
            throw new InsufficientBalanceException("Not enough balance to withdraw $" + amount);
        }
        balance -= amount;
    }

    public double getBalance() {
        return balance;
    }
}

public class WalletTest {
    public static void main(String[] args) {
        Wallet wallet = new Wallet(100);

        wallet.deposit(50);

        try {
            wallet.withdraw(200);
        } catch (InsufficientBalanceException e) {
            System.out.println("Exception caught: " + e.getMessage());
        }

        System.out.println("Final balance: $" + wallet.getBalance());
    }
}
```

Expected output:
```text
Exception caught: Not enough balance to withdraw $200.0
Final balance: $150.0
```

---

## Question 14
### `OrderStatus` enum implementing `IStatusCode`

```java
interface IStatusCode {
    int getCode();
    String getDescription();
}

enum OrderStatus implements IStatusCode {
    PENDING(0, "Order is pending"),
    PAID(1, "Payment received"),
    SHIPPED(2, "Order has been shipped"),
    DELIVERED(3, "Order delivered"),
    CANCELLED(-1, "Order cancelled");

    private final int code;
    private final String description;

    OrderStatus(int code, String description) {
        this.code = code;
        this.description = description;
    }

    @Override
    public int getCode() {
        return code;
    }

    @Override
    public String getDescription() {
        return description;
    }
}

public class OrderStatusTest {
    public static void main(String[] args) {
        for (OrderStatus status : OrderStatus.values()) {
            System.out.println(status.name() + " -> " + status.getCode() + " -> " + status.getDescription());
        }

        OrderStatus paid = OrderStatus.valueOf("PAID");
        System.out.println("By name: " + paid + " -> " + paid.getCode() + " -> " + paid.getDescription());
    }
}
```

---

## Question 15
### `Computer` demonstrating Composition

```java
class CPU {
    private String brand;
    private double speed;

    public CPU(String brand, double speed) {
        this.brand = brand;
        this.speed = speed;
    }

    @Override
    public String toString() {
        return "CPU{brand='" + brand + "', speed=" + speed + " GHz}";
    }
}

class RAM {
    private int size;

    public RAM(int size) {
        this.size = size;
    }

    @Override
    public String toString() {
        return "RAM{size=" + size + " GB}";
    }
}

class HardDrive {
    private int size;
    private String type;

    public HardDrive(int size, String type) {
        this.size = size;
        this.type = type;
    }

    @Override
    public String toString() {
        return "HardDrive{size=" + size + " GB, type='" + type + "'}";
    }
}

class Computer {
    private CPU cpu;
    private RAM ram;
    private HardDrive hardDrive;

    public Computer(String cpuBrand, double cpuSpeed, int ramSize, int hdSize, String hdType) {
        this.cpu = new CPU(cpuBrand, cpuSpeed);
        this.ram = new RAM(ramSize);
        this.hardDrive = new HardDrive(hdSize, hdType);
    }

    public String getSpecs() {
        return cpu + "\n" + ram + "\n" + hardDrive;
    }
}

public class ComputerTest {
    public static void main(String[] args) {
        Computer computer = new Computer("Intel", 3.5, 16, 512, "SSD");
        System.out.println(computer.getSpecs());
    }
}
```

---

## Question 16
### Thread-Safe Singleton using Bill Pugh pattern

```java
public class DatabaseConnection {
    private DatabaseConnection() {
        System.out.println("Database connection created");
    }

    private static class Holder {
        private static final DatabaseConnection INSTANCE = new DatabaseConnection();
    }

    public static DatabaseConnection getInstance() {
        return Holder.INSTANCE;
    }

    public void executeQuery(String sql) {
        System.out.println("Executing: " + sql);
    }

    public static void main(String[] args) {
        DatabaseConnection db1 = DatabaseConnection.getInstance();
        DatabaseConnection db2 = DatabaseConnection.getInstance();

        System.out.println("Same object? " + (db1 == db2));
        db1.executeQuery("SELECT * FROM users");
    }
}
```

### Expected output
```text
Database connection created
Same object? true
Executing: SELECT * FROM users
```

---

## Question 17
### University system with Aggregation and Composition

```java
import java.util.ArrayList;
import java.util.List;

class Professor {
    private String name;
    private String specialization;

    public Professor(String name, String specialization) {
        this.name = name;
        this.specialization = specialization;
    }

    @Override
    public String toString() {
        return "Professor{name='" + name + "', specialization='" + specialization + "'}";
    }
}

class Department {
    private String name;
    private String building;

    public Department(String name, String building) {
        this.name = name;
        this.building = building;
    }

    @Override
    public String toString() {
        return "Department{name='" + name + "', building='" + building + "'}";
    }
}

class University {
    private String name;
    private List<Department> departments;
    private List<Professor> professors;

    public University(String name) {
        this.name = name;
        this.departments = new ArrayList<>();
        this.professors = new ArrayList<>();

        // Composition: University creates and owns departments
        departments.add(new Department("Computer Science", "Engineering Hall"));
        departments.add(new Department("Mathematics", "Science Hall"));
        departments.add(new Department("Physics", "Newton Building"));
    }

    public void addProfessor(Professor p) {
        professors.add(p);
    }

    public void listProfessors() {
        System.out.println("Professors at " + name + ":");
        for (Professor p : professors) {
            System.out.println(p);
        }
    }
}

public class UniversityTest {
    public static void main(String[] args) {
        Professor p1 = new Professor("Alice", "Artificial Intelligence");
        Professor p2 = new Professor("Bob", "Databases");

        University university = new University("State University");
        university.addProfessor(p1);
        university.addProfessor(p2);

        university.listProfessors();

        university = null;

        // Professors still exist independently of University
        System.out.println("After university is set to null:");
        System.out.println(p1);
        System.out.println(p2);
    }
}
```

### How this shows both relationships:
- **Composition:** `University` creates its `Department` objects internally.
- **Aggregation:** `Professor` objects are created outside the university and then added to it, so they can still exist independently.

---
