package model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Student extends Person {
    private String studentId;
    private String department;
    private ArrayList<String> interests;

    public Student(String studentId, String name, String email,
                   String department, String interestsText) {
        super(name, email);
        this.studentId = studentId;
        this.department = department;
        this.interests = new ArrayList<>();

        if (interestsText != null) {
            for (String item : interestsText.split(",")) {
                String cleaned = item.trim().toLowerCase();
                if (!cleaned.isEmpty() && !interests.contains(cleaned)) {
                    interests.add(cleaned);
                }
            }
        }
    }

    public String getStudentId() { return studentId; }
    public String getDepartment() { return department; }
    public ArrayList<String> getInterests() { return new ArrayList<>(interests); }

    public void setDepartment(String department) { this.department = department; }

    public void setInterests(String interestsText) {
        interests.clear();
        if (interestsText != null) {
            for (String item : interestsText.split(",")) {
                String cleaned = item.trim().toLowerCase();
                if (!cleaned.isEmpty() && !interests.contains(cleaned)) {
                    interests.add(cleaned);
                }
            }
        }
    }

    public String getInterestsText() {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < interests.size(); i++) {
            if (i > 0) result.append(", ");
            result.append(interests.get(i));
        }
        return result.toString();
    }

    @Override
    public void displayDetails() {
        System.out.println("Student ID: " + studentId);
        System.out.println("Name: " + getName());
        System.out.println("Email: " + getEmail());
        System.out.println("Department: " + department);
        System.out.println("Interests: " + getInterestsText());
    }
}
