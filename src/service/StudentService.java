package service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import model.Student;

public class StudentService {
    private ArrayList<Student> students = new ArrayList<>();

    public boolean addStudent(Student student) {
        if (searchStudent(student.getStudentId()) != null) return false;
        students.add(student);
        return true;
    }

    public ArrayList<Student> getAllStudents() {
        return new ArrayList<>(students);
    }

    public Student searchStudent(String id) {
        for (Student student : students) {
            if (student.getStudentId().equalsIgnoreCase(id.trim())) return student;
        }
        return null;
    }

    public boolean updateStudent(String id, String name, String email,
                                 String department, String interests) {
        Student student = searchStudent(id);
        if (student == null) return false;
        student.setName(name);
        student.setEmail(email);
        student.setDepartment(department);
        student.setInterests(interests);
        return true;
    }

    public boolean deleteStudent(String id) {
        Student student = searchStudent(id);
        if (student == null) return false;
        students.remove(student);
        return true;
    }

    // Jaccard similarity: common interests / total unique interests * 100
    public ArrayList<String> getMatches(String studentId) {
        ArrayList<String> matches = new ArrayList<>();
        Student target = searchStudent(studentId);
        if (target == null) return matches;

        for (Student other : students) {
            if (other == target) continue;

            Set<String> union = new HashSet<>(target.getInterests());
            union.addAll(other.getInterests());

            Set<String> common = new HashSet<>(target.getInterests());
            common.retainAll(other.getInterests());

            if (!common.isEmpty() && !union.isEmpty()) {
                double percentage = (common.size() * 100.0) / union.size();
                matches.add(other.getName() + " (" + other.getStudentId()
                        + ") - " + String.format("%.1f", percentage)
                        + "% match | Common: " + String.join(", ", common));
            }
        }
        return matches;
    }
}
