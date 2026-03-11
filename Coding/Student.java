import java.util.*;

class Student {
    private String name;
    private int age;
    private double grade;

    public Student() {}

    public Student(String name, int age, double grade) {
        this.name = name;
        setAge(age);
        setGrade(grade);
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
        if(age >= 1 && age <= 150) {
            this.age = age;
        }
    }

    public void setGrade(double grade) {
        if(grade >= 0.0 && grade <= 100.0) {
            this.grade = grade;
        }
    }

    public static void main(String[] args) {

        Student s1 = new Student("Alice", 20, 90);
        System.out.println(s1.getName());
        System.out.println(s1.getAge());
        System.out.println(s1.getGrade());

        Student s2 = new Student("Bob", 200, 150);
        System.out.println(s2.getName());
        System.out.println(s2.getAge());
        System.out.println(s2.getGrade());

        s1.setAge(200);
        s1.setGrade(95);
        System.out.println(s1.getAge());
        System.out.println(s1.getGrade());
    }
}
