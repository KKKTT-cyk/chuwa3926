package Q12;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class Main {

    public static void main(String[] args) {

        StudentAnalyzer analyzer = new StudentAnalyzer();

        Student s1 = new Student("S1", "Alice", 20, "CS",
                Arrays.asList(90.0, 85.0, 88.0));

        Student s2 = new Student("S2", "Bob", 21, "CS",
                Arrays.asList(70.0, 75.0, 80.0));

        Student s3 = new Student("S3", "Charlie", 22, "Math",
                Arrays.asList(95.0, 92.0, 90.0));

        Student s4 = new Student("S4", "David", 20, "Math",
                Arrays.asList(60.0, 65.0, 70.0));

        Student s5 = new Student("S5", "Eva", 21, "Physics",
                Arrays.asList(85.0, 80.0, 82.0));

        Student s6 = new Student("S6", "Frank", 23, "Physics",
                Arrays.asList(50.0, 55.0, 58.0));

        List<Student> students = Arrays.asList(s1, s2, s3, s4, s5, s6);

        // =========================================
        // Top N students
        System.out.println("=== Top 3 Students ===");

        List<String> topStudents = analyzer.getTopStudentNames(students, 3);
        topStudents.forEach(System.out::println); // method reference

        // =========================================
        // Average score by major
        System.out.println("\n=== Average Score by Major ===");

        Map<String, Double> avgByMajor = analyzer.getAverageScoreByMajor(students);
        avgByMajor.forEach((major, avg) ->
                System.out.println(major + " -> " + String.format("%.2f", avg))
        );

        // =========================================
        // Highest single score student (Optional)
        System.out.println("\n=== Student with Highest Single Score ===");

        Optional<Student> highest = analyzer.findStudentWithHighestSingleScore(students);

        highest.ifPresentOrElse(
                System.out::println,   // method reference
                () -> System.out.println("No student found")
        );

        // =========================================
        // Above average in major
        System.out.println("\n=== Students Above Average in CS ===");

        List<Student> aboveAvg = analyzer.getStudentsAboveAverageInMajor(students, "CS");
        aboveAvg.forEach(System.out::println);

        // =========================================
        // Partition pass / fail
        System.out.println("\n=== Pass / Fail Partition (>= 70) ===");

        Map<Boolean, List<Student>> partition =
                analyzer.partitionByPassFail(students, 70);

        System.out.println("Passed:");
        partition.get(true).forEach(System.out::println);

        System.out.println("Failed:");
        partition.get(false).forEach(System.out::println);
    }
}