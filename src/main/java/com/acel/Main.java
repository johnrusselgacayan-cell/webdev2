package com.acel;

import java.util.List;
import java.util.stream.Collectors;

public class Main {

    public static void main(String[] args) {

        Roster roster = new Roster();

        roster.addStudent(new Student("John", 20, "BSIT"));
        roster.addStudent(new Student("Mark", 17, "BSIT"));
        roster.addStudent(new Student("Anna", 19, "BSCS"));
        roster.addStudent(new Student("Kyle", 21, "BSIT"));
        roster.addStudent(new Student("Mia", 18, "BSIS"));
        roster.addStudent(new Student("James", 16, "BSCS"));

        System.out.println("=== STUDENT ROSTER ===");

        for (Student student : roster.getStudents()) {
            System.out.println(student);
        }

        System.out.println("\n=== EXCEPTION TEST ===");

        try {
            Student invalidStudent = new Student("Invalid Student", -5, "BSIT");
            roster.addStudent(invalidStudent);
        } catch (InvalidAgeException e) {
            System.out.println("Exception caught: " + e.getMessage());
        }

        System.out.println("Program continues running.");

        System.out.println("\n=== STREAM-BASED REPORT ===");

        List<String> qualifiedStudents = roster.getStudents()
                .stream()
                .filter(student -> student.getAge() >= 18)
                .map(Student::getName)
                .collect(Collectors.toList());

        System.out.println("Students aged 18 or older: " + qualifiedStudents);
        System.out.println("Qualified student count: " + qualifiedStudents.size());
    }
}