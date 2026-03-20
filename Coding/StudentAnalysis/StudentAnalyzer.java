package StudentAnalysis;

import java.util.AbstractMap;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.stream.Collectors;

public class StudentAnalyzer {

    public List<String> getTopStudentNames(List<Student> students, int n) {
        return students.stream()
                .filter(student -> !student.getScores().isEmpty())
                .sorted(Comparator.comparingDouble(StudentAnalyzer::averageScore).reversed())
                .limit(n)
                .map(Student::getName)
                .collect(Collectors.toList());
    }

    public Map<String, Double> getAverageScoreByMajor(List<Student> students) {
        return students.stream()
                .flatMap(student -> student.getScores().stream()
                        .map(score -> new AbstractMap.SimpleEntry<>(student.getMajor(), score)))
                .collect(Collectors.groupingBy(Map.Entry::getKey,
                        Collectors.averagingDouble(Map.Entry::getValue)));
    }

    public Optional<Student> findStudentWithHighestSingleScore(List<Student> students) {
        return students.stream()
                .filter(student -> !student.getScores().isEmpty())
                .max(Comparator.comparingDouble(StudentAnalyzer::highestScore));
    }

    public List<Student> getStudentsAboveAverageInMajor(List<Student> students, String major) {
        OptionalDouble majorAverage = students.stream()
                .filter(student -> major.equals(student.getMajor()))
                .flatMap(student -> student.getScores().stream())
                .mapToDouble(Double::doubleValue)
                .average();

        if (majorAverage.isEmpty()) {
            return Collections.emptyList();
        }

        double threshold = majorAverage.getAsDouble();
        return students.stream()
                .filter(student -> major.equals(student.getMajor()))
                .filter(student -> averageScore(student) > threshold)
                .collect(Collectors.toList());
    }

    public Map<Boolean, List<Student>> partitionByPassFail(List<Student> students, double passingScore) {
        return students.stream()
                .collect(Collectors.partitioningBy(student -> averageScore(student) >= passingScore));
    }

    private static double averageScore(Student student) {
        return student.getScores().stream()
                .mapToDouble(Double::doubleValue)
                .average()
                .orElse(0.0);
    }

    private static double highestScore(Student student) {
        return student.getScores().stream()
                .mapToDouble(Double::doubleValue)
                .max()
                .orElse(Double.NEGATIVE_INFINITY);
    }

    public static void main(String[] args) {
        List<Student> roster = List.of(
                new Student("S01", "Chen Wei", 20, "Computer Science", List.of(88.5, 92.0, 79.5)),
                new Student("S02", "Li Ming", 21, "Mathematics", List.of(91.0, 85.0, 87.5)),
                new Student("S03", "Zhang Hui", 19, "Physics", List.of(77.0, 82.5, 80.0)),
                new Student("S04", "Wang Fang", 22, "Computer Science", List.of(95.0, 90.0, 96.5)),
                new Student("S05", "Liu Yan", 20, "Mathematics", List.of(68.0, 74.5, 73.5)),
                new Student("S06", "Sun Lei", 23, "Biology", List.of(88.0, 84.0, 85.5))
        );

        StudentAnalyzer analyzer = new StudentAnalyzer();
        System.out.println("Top students: " + analyzer.getTopStudentNames(roster, 3));
        System.out.println("Average by major: " + analyzer.getAverageScoreByMajor(roster));
        analyzer.findStudentWithHighestSingleScore(roster)
                .ifPresent(student -> System.out.println("Highest single score student: " + student));
        System.out.println("CS students above average: " + analyzer.getStudentsAboveAverageInMajor(roster, "Computer Science"));
        System.out.println("Pass/fail partition (>= 80): " + analyzer.partitionByPassFail(roster, 80));
    }
}
