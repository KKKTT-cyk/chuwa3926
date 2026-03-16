import java.util.*;

class Professor {

    private String name;
    private String specialization;

    public Professor(String name, String specialization) {
        this.name = name;
        this.specialization = specialization;
    }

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

    public String toString() {
        return name + " - " + building;
    }
}

class University {

    private String name;
    private List<Department> departments;
    private List<Professor> professors;

    public University(String name) {

        this.name = name;

        departments = new ArrayList<>();
        professors = new ArrayList<>();

        // Composition: University creates departments
        departments.add(new Department("Computer Science", "Engineering Hall"));
        departments.add(new Department("Mathematics", "Science Building"));
        departments.add(new Department("Physics", "Research Center"));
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

    public void listDepartments() {

        System.out.println("Departments at " + name + ":");

        for (Department d : departments) {
            System.out.println(d);
        }
    }
}

public class UniversityTest {

    public static void main(String[] args) {

        Professor p1 = new Professor("Dr. Smith", "AI");
        Professor p2 = new Professor("Dr. Lee", "Data Science");

        University uni = new University("Tech University");

        uni.addProfessor(p1);
        uni.addProfessor(p2);

        uni.listDepartments();
        uni.listProfessors();
        
        uni = null;

        System.out.println("\nUniversity removed.");

        // Professors still exist
        System.out.println("Professors still exist:");
        System.out.println(p1);
        System.out.println(p2);
    }
}