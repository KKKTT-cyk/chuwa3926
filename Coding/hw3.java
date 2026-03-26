//Question 13
class InsufficientBalanceException extends Exception {
    public InsufficientBalanceException(String message) {
        super(message);
    }
}

class Wallet {
    private double balance;

    public Wallet(double initialBalance) {
        this.balance = initialBalance;
    }

    public void deposit(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        this.balance += amount;
    }

    public void withdraw(double amount) throws InsufficientBalanceException {
        if (this.balance < amount) {
            throw new InsufficientBalanceException("Insufficient funds: " + this.balance);
        }
        this.balance -= amount;
    }

    public double getBalance() {
        return this.balance;
    }
}

public class Main {
    public static void main(String[] args) {
        Wallet wallet = new Wallet(100);
        
        try {
            wallet.deposit(50);
            wallet.withdraw(200);
        } catch (InsufficientBalanceException e) {
            System.out.println("Caught exception: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid amount: " + e.getMessage());
        }

        System.out.println("Final balance: " + wallet.getBalance());
    }
}

//Question 14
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

public class Main {
    public static void main(String[] args) {
        for (OrderStatus status : OrderStatus.values()) {
            System.out.println("Status: " + status.name() + 
                               ", Code: " + status.getCode() + 
                               ", Description: " + status.getDescription());
        }

        OrderStatus paidStatus = OrderStatus.valueOf("PAID");
        System.out.println("\nFetched by name: " + paidStatus.name() + 
                           " with code: " + paidStatus.getCode());
    }
}

//Question 15
class CPU {
    private String brand;
    private double speed;

    public CPU(String brand, double speed) {
        this.brand = brand;
        this.speed = speed;
    }

    @Override
    public String toString() {
        return brand + " CPU @ " + speed + "GHz";
    }
}

class RAM {
    private int size;

    public RAM(int size) {
        this.size = size;
    }

    @Override
    public String toString() {
        return size + "GB RAM";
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
        return size + "GB " + type;
    }
}

public class Computer {
    private CPU cpu;
    private RAM ram;
    private HardDrive hd;

    public Computer(String cpuBrand, double cpuSpeed, int ramSize, int hdSize, String hdType) {
        this.cpu = new CPU(cpuBrand, cpuSpeed);
        this.ram = new RAM(ramSize);
        this.hd = new HardDrive(hdSize, hdType);
    }

    public String getSpecs() {
        return "Computer Specs: [" + cpu + ", " + ram + ", " + hd + "]";
    }

    public static void main(String[] args) {
        Computer myPC = new Computer("Intel i9", 3.8, 32, 1024, "SSD");
        System.out.println(myPC.getSpecs());
    }
}

//Question 16
public class DatabaseConnection {

    private DatabaseConnection() {
        System.out.println("Database connection created");
    }

    private static class SingletonHelper {
        private static final DatabaseConnection INSTANCE = new DatabaseConnection();
    }

    public static DatabaseConnection getInstance() {
        return SingletonHelper.INSTANCE;
    }

    public void executeQuery(String sql) {
        System.out.println("Executing: " + sql);
    }

    public static void main(String[] args) {
        DatabaseConnection conn1 = DatabaseConnection.getInstance();
        DatabaseConnection conn2 = DatabaseConnection.getInstance();

        System.out.println("Are both instances the same? " + (conn1 == conn2));

        conn1.executeQuery("SELECT * FROM users");
    }
}

//Question 17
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
        return name + " (" + specialization + ")";
    }
}

class Department {
    private String name;
    private String building;

    public Department(String name, String building) {
        this.name = name;
        this.building = building;
    }
}

class University {
    private String name;
    private List<Department> departments;
    private List<Professor> professors;

    public University(String name) {
        this.name = name;
        this.professors = new ArrayList<>();
        this.departments = new ArrayList<>();
        this.departments.add(new Department("Computer Science", "Tech Tower"));
        this.departments.add(new Department("Physics", "Science Lab"));
        this.departments.add(new Department("History", "Old Hall"));
    }

    public void addProfessor(Professor p) {
        professors.add(p);
    }

    public void listProfessors() {
        System.out.println(name + " Professors: " + professors);
    }

    public static void main(String[] args) {
        Professor p1 = new Professor("Dr. Smith", "AI");
        Professor p2 = new Professor("Dr. Jones", "Quantum Mechanics");

        University uni = new University("Global Tech University");
        uni.addProfessor(p1);
        uni.addProfessor(p2);

        uni.listProfessors();

        uni = null;

        System.out.println("University has been set to null.");
        System.out.println("Professor 1 still exists: " + p1);
        System.out.println("Professor 2 still exists: " + p2);
    }
}