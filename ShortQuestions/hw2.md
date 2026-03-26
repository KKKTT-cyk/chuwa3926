Question 1. Method overloading involves multiple methods in the same class with the same name but different parameters. It is compile-time (static) polymorphism. Method overriding occurs when a subclass provides a specific implementation for a method already defined in its parent class using the same signature. It is runtime (dynamic) polymorphism.

Question 2. Bark, because of override

Question 3. Java does not support multiple inheritance with classes to avoid ambiguity and complexity. The Diamond Problem occurs when a class inherits from two classes that both inherit from a single superclass; if both intermediate classes override a method from the superclass, the bottom subclass wouldn't know which version to use. Java solves this by using interfaces, which allow a class to implement multiple behaviors without the structural conflict of multiple class inheritance.

Question 4. instance of abstract is illegal, so compile failure.

Question 5. An abstract class can have state (fields) and default behavior (implemented methods), while an interface primarily defines a contract of what a class can do. You should prefer an interface when you want to define a common capability among unrelated classes, such as making both a Car and a WashingMachine "PlugIn" capable.

Question 6. Animal Eating. Meow! Uppercasting: casting from child class to parent class, with downcasting the opposite.

Question 7. The rules for equals() are that it must be reflexive, symmetric, transitive, consistent, and return false for null. You must override hashCode() because the general contract states that equal objects must have equal hash codes. If you don't, objects that are "equal" will be stored in different buckets in a HashMap or HashSet, making them impossible to find.

Question 8. A shallow copy creates a new object but copies the references of the internal fields; both the original and the copy point to the same Address object. A deep copy creates a new object and recursively copies all internal objects; the original and the copy will have their own independent Address objects with the same data.

Question 9. Taking off from flyable. Duck will take takeoff() method from flyable  

Question 10. AB valid, CD invalid. Overriding must change the parameter either the number of parameter increase or parameter type changes.