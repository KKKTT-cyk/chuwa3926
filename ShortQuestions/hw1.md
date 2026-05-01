Question 1. What is the difference between JDK, JRE, and JVM? Which one do you need to run a compiled Java program?

My answer: JDK: Java Development Kit
JRE Java Runtime Environment
JVM Java Virtual Machine.

JRE = JVM + Libraries + Loader
JDK = JRE + Javac Complier + Java Inteprerter + jar + javadoc (documentation) + debuging tools

Which one do you need to run a compiled Java program? JRE

Question 2. Given the following code, what will be printed and why?
int a = 10; 
int b = a; 
b = 20; 
System.out.println(a); 

10, because b got a's value

Question 3. Given the following code, what will be printed and why?
int[] arr1 = {1, 2, 3}; 
int[] arr2 = arr1; 
arr2[0] = 100; 
System.out.println(arr1[0]); 

100, because arr2 got arr1's address

Question 4. What is the output of the following code? Explain your answer.
String s1 = "hello"; 
String s2 = "hello"; 
String s3 = new String("hello"); 
System.out.println(s1 == s2); 
System.out.println(s1 == s3); 
System.out.println(s1.equals(s3)); 

True False True
because == check for address, equals check for content. "hello" address did not change for String s1 and s2.

Question 5. What is the difference between final variable, final method, and final class?

What is the difference between final variable, final method, and final class?

final means making something not reassignment

final class prevents inhertance, final method prevents overriding, final variable prevents reassign of values。

Question 6. What is the difference between static variable and instance variable? Give a simple example of
when you would use a static variable.

My answer: static variable initiated ONCE when the class is created NOT when the class instance is created.
Normal variable is created and initized when an instance is initialized.
So, static variables before to a class, meanwhile a normal variable belong to an instance.
Only static variable can be called by ClassName.Varible name.

Storage: Static variable only have one, while normal varibles have more.

Question 7. What will happen when you try to compile and run this code?
public class Test { 
public static void main(String[] args) { 
final int x = 10; 
        x = 
20; 
        System.out.println(x); 
    } 
} 

throw compliation errors. Because x is not reassignable after a final keyword

Question 8. List the four pillars of Object-Oriented Programming and briefly explain each one in one
sentence.

Encapsulation - Hide (Wrapping) the inner attributes and methods to protect security, prevent outside intrusion.
Abstract - Hide complex details but only show essential features and functions.
Polymorism - Different methods behave differently in different sub classes.
Inheritance: a subclass using most methods and attributes in father classes.

Question 9. What is encapsulation? Why do we make instance variables private and provide public
getter/setter methods?

1. What is encapsulation?
Warring attributes and variables, keeping inside data accesses restricted.
2. Why use private fields + public getter/setter?
Hide the inner attributes and methods to protect security, prevent outside intrusion.
Add control logic like validation in setter methods.

Question 10. What is the output of the following code?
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

The answer it 3. Because each time it initializes, its count increases by 1.