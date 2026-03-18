package Q12;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.*;
public class StudentAnalyzer {

    // Returns names of top n students by average score, sorted in descending order
    public List<String> getTopStudentNames(List<Student> students, int n) {
        return students.stream()
                        .sorted((a,b)-> Double.compare(a.getAverageScore(), b.getAverageScore()))
                        .limit(n)
                        .map(Student::getName)
                        .collect(Collectors.toList());
    }

    // Returns a map of major to average score across all students in that major
    public Map<String, Double> getAverageScoreByMajor(List<Student> students) {
        return students.stream()
                    .collect(Collectors.groupingBy(
                        Student::getMajor,
                        HashMap::new,
                        Collectors.averagingDouble(Student::getAverageScore)
                    ));
    }

    // Returns the student who has the highest single score among all their scores
    public Optional<Student> findStudentWithHighestSingleScore(List<Student> students) {
        return students.stream()
                    .max(
                        Comparator.comparing(s-> s.getScores().stream()
                                            .mapToDouble(Double::doubleValue)
                                            .max()
                                            .orElse(0.0))   
                    );
    }

    // Returns students whose average score is above the average of their major
    List<Student> getStudentsAboveAverageInMajor(List<Student> students, String major) {
        double majorAvg = getAverageScoreByMajor(students).getOrDefault(major, 0.0);

        return students.stream()
                    .filter(s->s.getMajor().equals(major))
                    .filter(s->s.getAverageScore() > majorAvg)
                    .collect(Collectors.toList());
    }

    //  Partitions students into those who passed (average >= passingScore) and those who failed
    public Map<Boolean, List<Student>> partitionByPassFail(List<Student> students, double passingScore) {
        return students.stream()
                    .collect(Collectors.partitioningBy(
                    student -> student.getAverageScore() >= passingScore));
    }


}
