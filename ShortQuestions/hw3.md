# HW3
## Question 1. Draw and explain the Java Exception Hierarchy. What are the two main branches under Throwable? Give two examples for each branch.
![diagram](./Throwable_Layer.png)

### Error:
Serious problems that application should not handle like:
- StackOverFlow
- Out of Memory
  
### Exception:
Usually program and code issues:
- IOException
- SQLException


## Question 2. What is the difference between Checked Exception and Unchecked Exception? Which one does the compiler force you to handle? Give two examples of each type.

Checked means the problem needs to be handled to pass comipling process otherwise it gives error. Unchecked means it allows to be compiled and will give error during runtime.

IOException is checked cuz if the read or write process is not correct there's no way to execute.

Others like NPE or Index Out of Bounds are code issue, it doesn't affect the compile of program but gives impact on runtime.



## Question 3. What will be the output of the following code? Explain why.
```java
public class ExceptionTest {
    public static int test() {
        try {
            System.out.println("try");
            return 1;
        } catch (Exception e) {
            System.out.println("catch");
            return 2;
        } finally {
            System.out.println("finally");
            return 3;
} }
    public static void main(String[] args) {
        System.out.println(test());
} }
```
Output is `try``finally``3`

The return value of finally will cover the others. Other lines of code execute normally so the try and finally print would both be printed.



## Question 4. What is the difference between throw and throws? Write a short code example demonstrating both.
throw and throws are both used in Java exception handling, but they serve different purposes.

### throw

- Used inside a method body
- Used to explicitly throw an exception
- Followed by an exception object

#### Example:
```java
if (age < 18) {
    throw new IllegalArgumentException("Age must be at least 18");
}
```

### throws

- Used in the method signature
- Declares that the method may throw certain exceptions
- The responsibility of handling the exception is passed to the caller

#### Example:
```java
public void readFile() throws IOException {
    FileReader file = new FileReader("data.txt");
}
```

## Question 5. What will happen when you try to compile and run this code?
```java
public class Test {
    public static void main(String[] args) {
        try {
            throw new RuntimeException("Error 1");
        } catch (Exception e) {
            throw new RuntimeException("Error 2");
        } finally {
            throw new RuntimeException("Error 3");
        } 
    }
}
```

Output is `Error 3`

1. try throwed error1
2. error1 caught by catch
3. finally covered the handle of catch



## Question 6. Can an Enum extend another class? Can an Enum implement an interface? Explain why.

Enum cannot extend another class, it's already extended Enum class, and Java doesn't support multiple extends.

Enum can implements interfaces. Java allows single extend and multiple implements.

## Question 7. What is the output of the following code?
```java
enum Status {
    PENDING(0),
    PROCESSING(1),
    COMPLETED(2);
    private int code;
    Status(int code) {
        this.code = code;
}
    public int getCode() {
        return code;
} }
public class EnumTest {
    public static void main(String[] args) {
        for (Status s : Status.values()) {
            System.out.println(s.name() + " -> " + s.getCode() + " -> " + s.ordinal());
        }
    } 
}
```
Output is:
```
PENDING -> 0 -> 0
PROCESSING -> 1 -> 1
COMPLETED -> 2 -> 2
```

## Question 8. What is the difference between Aggregation and Composition? Complete the table below:
| Aspect | Aggregation | Composition |
| --- | --- | --- |
| Relationship Type | weak | strong |
| Lifecycle | Part can exist independently of the whole | Part’s lifecycle depends on the whole |
| Object Creation Location | outside and passed in | inside the class |
| UML Symbol | Hollow diamond | Filled diamond |
| Example | Team -> Player | Car -> Engine |



## Question 9. Look at the following code. Is the relationship between Library and Book an Aggregation or Composition? Explain your reasoning.
```java
class Book {
    private String title;
    public Book(String title) { this.title = title; }
}
class Library {
    private List<Book> books = new ArrayList<>();
    public void addBook(Book book) {
        books.add(book);
} }
// Usage
Book b1 = new Book("Java Programming");
Library lib = new Library();
lib.addBook(b1);
```

`Aggregation`

A book can be existed without the library. So here the book class is passed into the constructor of library class from outside.

## Question 10. List the three key elements of the Singleton pattern. Why must the constructor be private?

1. private static instance variable
2. private constructor
3. publc static method to access the instance (getInstance());

The constructor must be private to prevent other classes from creating new instances of the class using the `new` keyword.

This restriction ensures that only one instance of the class can exist and that the instance is accessed through the provided static method.


## Question 11. What is the difference between Eager Initialization Singleton and Lazy Initialization Singleton? Which one creates the instance first?

### Eager Initialization Singleton

In eager initialization, the instance of the class is created when the class is loaded by the JVM.

```java
class Singleton {

    private static final Singleton instance = new Singleton();

    private Singleton() {}

    public static Singleton getInstance() {
        return instance;
    }
}
```

#### Characteristics:

- Instance is created at class loading time

- Thread-safe

- May waste memory if the instance is never used

### Lazy Initialization Singleton

In lazy initialization, the instance is created only when it is first requested.

```java
class Singleton {

    private static Singleton instance;

    private Singleton() {}

    public static Singleton getInstance() {
        if (instance == null) {
            instance = new Singleton();
        }
        return instance;
    }
}
```

#### Characteristics:
- Instance is created only when needed
- Saves memory
- Not thread-safe unless synchronization is used



## Question 12. Is this Singleton implementation correct? If not, explain the problem and how to fix it.

```java
public class Singleton {
    private static Singleton instance;
    public Singleton() { }
    public static Singleton getInstance() {
        if (instance == null) {
            instance = new Singleton();
        }
        return instance;
    }
}
```

Incorrect.

### Problem1:
The empty constructor is public.

This breaks the Singleton pattern because multiple instances of the class can be created.

### Problem2:
Not thread-safe

In a multithreaded environment, two threads could both see `instance == null` and create multiple instances.

### Fix:
To use syncronized,

```java
public class Singleton {

    private static Singleton instance;

    private Singleton() {}

    /* 
    synchronized is a thread lock.
    when thread A is visiting instance == null
    thread B must wait.
    */
    public static synchronized Singleton getInstance() {

        if (instance == null) {
            instance = new Singleton();
        }

        return instance;
    }
}

```




