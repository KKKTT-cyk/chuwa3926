/*
Question 11. Create a Student class with proper encapsulation:
Private fields: name (String), age (int), grade (double)
A constructor that takes all three parameters
Getter methods for all fields
Setter methods for all fields, with the following validation:
age must be between 1 and 150
grade must be between 0.0 and 100.0
If invalid value is passed, do not change the field
Write a main method to test your class.
*/

public class Student {
    private String name;
    private int age;
    private double grade;
    public Student(String name, int age, double grade)
    {
        setName(name);
        setAge(age);
        setGrade(grade);
    }
    public String getName()
    {
        return this.name;
    }
    public void setName(String name)
    {
        this.name = name;
    }
    public int getAge()
    {
        return this.age;
    }
    public void setAge(int age)
    {
        if(age >= 1 && age <= 150)
            this.age = age;
    }
    public double getGrade()
    {
        return this.grade;
    }
    public void setGrade(double grade)
    {
        if(grade >= 0.0 && grade <= 100.0)
            this.grade = grade;
    }
    public static void main(String[] args)
    {
        Student studentA = new Student("A",15,50.0);
        System.out.println(studentA.getName());
        System.out.println(studentA.getAge());
        System.out.println(studentA.getGrade());
        Student studentB = new Student("B",151,50.0);
        System.out.println(studentB.getAge());
        Student studentC = new Student("C",15,101.0);
        System.out.println(studentC.getGrade());
    }
}

/*
Question 12. Create a BankAccount class with proper encapsulation:
Private fields: accountNumber (String), balance (double)
A constructor that takes accountNumber and sets initial balance to 0
Getter methods for both fields (no setter for accountNumber - it should not be changed after creation)
A deposit(double amount) method that adds money to balance (only if amount > 0)
A withdraw(double amount) method that subtracts money from balance (only if amount > 0 and
balance >= amount)
Both methods should return true if successful, false otherwise
Write a main method to test deposit and withdraw operations.
*/

public class BankAccount
{
    private String accountNumber;
    private double balance;
    public BankAccount(String accountNumber)
    {
        this.accountNumber = accountNumber;
        setBalance(0.0);
    }
    public String getAccountNumber()
    {
        return this.accountNumber;
    }
    public double getBalance()
    {
        return this.balance;
    }
    private void setBalance(double balance)
    {
        this.balance = balance;
    }
    public boolean deposit(double amount)
    {
        if(amount > 0.0)
        {
            setBalance(getBalance() + amount);
            return true;
        }
        else
            return false;
    }
    public boolean withdraw(double amount)
    {
        if(amount > 0.0 && getBalance() >= amount)
        {
            setBalance(getBalance() - amount);
            return true;
        }
        else
            return false;
    }
    public static void main(String[] args)
    {
        BankAccount account = new BankAccount("1");
        System.out.println(account.getAccountNumber());
        System.out.println(account.getBalance());
        System.out.println(account.deposit(-150.0));
        System.out.println(account.deposit(150.0));
        System.out.println(account.getBalance());
        System.out.println(account.withdraw(-100.0));
        System.out.println(account.withdraw(100.0));
        System.out.println(account.getBalance());
        System.out.println(account.withdraw(100.0));
    }
}