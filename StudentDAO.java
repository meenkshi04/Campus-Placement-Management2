
package com.codegnan.app.javaapp15.program;

import java.sql.*;
import java.util.HashSet;
import java.util.Set;

public class StudentDAO {

    public void registerStudent(
            String name,
            String department,
            int[] marks,
            String skills) {

        String studentSQL =
                "INSERT INTO students(student_name, department) VALUES (?, ?)";

        String marksSQL =
                "INSERT INTO student_semester_marks(student_id, semester, marks) VALUES (?, ?, ?)";

        String skillsSQL =
                "INSERT INTO student_skills(student_id, skill) VALUES (?, ?)";

        if (marks == null || marks.length != 6) {
            System.out.println("Enter marks for all 6 semesters.");
            return;
        }

        for (int mark : marks) {
            if (mark < 0 || mark > 100) {
                System.out.println("Invalid marks. Enter 0 to 100.");
                return;
            }
        }

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                int studentId;

                try (PreparedStatement ps =
                        con.prepareStatement(
                                studentSQL,
                                Statement.RETURN_GENERATED_KEYS)) {

                    ps.setString(1, name);
                    ps.setString(2, department);

                    ps.executeUpdate();

                    try (ResultSet rs = ps.getGeneratedKeys()) {

                        if (!rs.next()) {
                            throw new SQLException("Student ID not generated.");
                        }

                        studentId = rs.getInt(1);
                    }
                }

                try (PreparedStatement ps =
                        con.prepareStatement(marksSQL)) {

                    for (int i = 0; i < marks.length; i++) {

                        ps.setInt(1, studentId);
                        ps.setInt(2, i + 1);
                        ps.setInt(3, marks[i]);

                        ps.addBatch();
                    }

                    ps.executeBatch();
                }

                Set<String> skillSet = new HashSet<>();

                for (String skill : skills.split(",")) {

                    String cleanSkill = skill.trim();

                    if (!cleanSkill.isEmpty()) {
                        skillSet.add(cleanSkill);
                    }
                }

                try (PreparedStatement ps =
                        con.prepareStatement(skillsSQL)) {

                    for (String skill : skillSet) {

                        ps.setInt(1, studentId);
                        ps.setString(2, skill);

                        ps.addBatch();
                    }

                    ps.executeBatch();
                }

                con.commit();

                System.out.println("Student registered successfully!");
                System.out.println("Student ID: " + studentId);

            } catch (Exception e) {

                con.rollback();

                System.out.println("Registration failed: "
                        + e.getMessage());
            }

        } catch (Exception e) {

            System.out.println("Database error: " + e.getMessage());
        }
    }

    public void viewStudents() {

        String sql = "SELECT * FROM students";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("\n--- Student Details ---");

            boolean found = false;

            while (rs.next()) {

                found = true;

                System.out.println(
                        "ID: " + rs.getInt("student_id"));

                System.out.println(
                        "Name: " + rs.getString("student_name"));

                System.out.println(
                        "Department: " + rs.getString("department"));

                System.out.println("----------------------");
            }

            if (!found) {
                System.out.println("No students found.");
            }

        } catch (Exception e) {

            System.out.println(e.getMessage());
        }
    }

    public void viewProfile(int studentId) {

        String sql =
                "SELECT * FROM students WHERE student_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    System.out.println("Student not found.");
                    return;
                }

                System.out.println("\n--- Student Profile ---");

                System.out.println("ID: " +
                        rs.getInt("student_id"));

                System.out.println("Name: " +
                        rs.getString("student_name"));

                System.out.println("Department: " +
                        rs.getString("department"));
            }

            String marksSQL =
                    "SELECT semester, marks FROM student_semester_marks "
                    + "WHERE student_id = ? ORDER BY semester";

            try (PreparedStatement ps2 =
                    con.prepareStatement(marksSQL)) {

                ps2.setInt(1, studentId);

                try (ResultSet rs2 = ps2.executeQuery()) {

                    System.out.println("\nSemester Marks:");

                    while (rs2.next()) {

                        System.out.println(
                                "Semester " + rs2.getInt("semester")
                                + ": " + rs2.getInt("marks"));
                    }
                }
            }

            String skillsSQL =
                    "SELECT skill FROM student_skills WHERE student_id = ?";

            try (PreparedStatement ps3 =
                    con.prepareStatement(skillsSQL)) {

                ps3.setInt(1, studentId);

                try (ResultSet rs3 = ps3.executeQuery()) {

                    System.out.println("\nSkills:");

                    while (rs3.next()) {
                        System.out.println(rs3.getString("skill"));
                    }
                }
            }

        } catch (Exception e) {

            System.out.println("Error: " + e.getMessage());
        }
    }
}
