package com.codegnan.app.javaapp15.program;

import java.sql.*;
import java.util.Scanner;

public class MainProgram {

    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

        int choice;

        do {
            System.out.println("\n==================================");
            System.out.println(" CAMPUS PLACEMENT MANAGEMENT SYSTEM");
            System.out.println("==================================");
            System.out.println("1. Admin Login");
            System.out.println("2. Student Registration");
            System.out.println("3. View Jobs");
            System.out.println("4. Apply for Jobs");
            System.out.println("5. View My Applications");
            System.out.println("0. Exit");

            System.out.print("Enter Your Choice: ");
            choice = readInt();

            switch (choice) {

                case 1:
                    adminLogin();
                    break;

                case 2:
                    registerStudent();
                    break;

                case 3:
                    viewJobs();
                    break;

                case 4:
                    applyForJob();
                    break;

                case 5:
                    viewMyApplications();
                    break;

                case 0:
                    System.out.println("Thank You!");
                    System.out.println("Application Closed.");
                    break;

                default:
                    System.out.println("Invalid Choice!");
            }

        } while (choice != 0);

        sc.close();
    }

    // INTEGER INPUT
    static int readInt() {
        while (true) {
            try {
                return Integer.parseInt(sc.nextLine());
            } catch (NumberFormatException e) {
                System.out.print("Enter a valid number: ");
            }
        }
    }

    // ADMIN LOGIN
    static void adminLogin() {

        try (Connection con = DBConnection.getConnection()) {

            System.out.print("Enter Username: ");
            String username = sc.nextLine();

            System.out.print("Enter Password: ");
            String password = sc.nextLine();

            String sql = "SELECT * FROM admins WHERE username=? AND password=?";

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, username);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                System.out.println("Admin Login Successful!");

                adminMenu();

            } else {
                System.out.println("Invalid Username or Password!");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ADMIN MENU
    static void adminMenu() {

        int choice;

        do {
            System.out.println("\n===== ADMIN MENU =====");
            System.out.println("1. View Placement Reports");
            System.out.println("2. View All Applications");
            System.out.println("3. Update Application Status");
            System.out.println("0. Logout");

            System.out.print("Enter Choice: ");
            choice = readInt();

            switch (choice) {

                case 1:
                    Admin admin = new Admin();
                    admin.viewReports();
                    break;

                case 2:
                    viewAllApplications();
                    break;

                case 3:
                    updateApplicationStatus();
                    break;

                case 0:
                    System.out.println("Admin Logged Out.");
                    break;

                default:
                    System.out.println("Invalid Choice!");
            }

        } while (choice != 0);
    }

    // STUDENT REGISTRATION
    static void registerStudent() {

        try (Connection con = DBConnection.getConnection()) {

            System.out.print("Enter Student Name: ");
            String name = sc.nextLine();

            System.out.print("Enter Email: ");
            String email = sc.nextLine();

            System.out.print("Enter Phone: ");
            String phone = sc.nextLine();

            System.out.print("Enter Branch: ");
            String branch = sc.nextLine();

            System.out.print("Enter CGPA: ");
            double cgpa = Double.parseDouble(sc.nextLine());

            String sql = "INSERT INTO students "
                    + "(name,email,phone,branch,cgpa) "
                    + "VALUES(?,?,?,?,?)";

            PreparedStatement ps = con.prepareStatement(
                    sql, Statement.RETURN_GENERATED_KEYS);

            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, phone);
            ps.setString(4, branch);
            ps.setDouble(5, cgpa);

            int rows = ps.executeUpdate();

            if (rows > 0) {

                ResultSet rs = ps.getGeneratedKeys();

                if (rs.next()) {
                    System.out.println("Student Registered Successfully!");
                    System.out.println("Student ID: " + rs.getInt(1));
                }
            }

        } catch (SQLException | NumberFormatException e) {
            System.out.println("Registration Failed!");
            e.printStackTrace();
        }
    }

    // VIEW JOBS
    static void viewJobs() {

        String sql = "SELECT j.job_id, c.company_name, "
                + "j.job_role, j.salary, j.eligibility_cgpa "
                + "FROM jobs j "
                + "JOIN companies c ON j.company_id=c.company_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("\n===== AVAILABLE JOBS =====");

            while (rs.next()) {

                System.out.println("--------------------------");

                System.out.println("Job ID: " + rs.getInt("job_id"));

                System.out.println("Company: "
                        + rs.getString("company_name"));

                System.out.println("Role: "
                        + rs.getString("job_role"));

                System.out.println("Salary: "
                        + rs.getDouble("salary"));

                System.out.println("Minimum CGPA: "
                        + rs.getDouble("eligibility_cgpa"));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // APPLY FOR JOB
    static void applyForJob() {

        try (Connection con = DBConnection.getConnection()) {

            System.out.print("Enter Student ID: ");
            int studentId = readInt();

            System.out.print("Enter Job ID: ");
            int jobId = readInt();

            String checkStudent =
                    "SELECT cgpa FROM students WHERE student_id=?";

            double cgpa;

            try (PreparedStatement ps =
                    con.prepareStatement(checkStudent)) {

                ps.setInt(1, studentId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        System.out.println("Student Not Found!");
                        return;
                    }

                    cgpa = rs.getDouble("cgpa");
                }
            }

            String checkJob =
                    "SELECT eligibility_cgpa FROM jobs WHERE job_id=?";

            double requiredCgpa;

            try (PreparedStatement ps =
                    con.prepareStatement(checkJob)) {

                ps.setInt(1, jobId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        System.out.println("Job Not Found!");
                        return;
                    }

                    requiredCgpa = rs.getDouble("eligibility_cgpa");
                }
            }

            if (cgpa < requiredCgpa) {
                System.out.println("You are not eligible for this job!");
                return;
            }

            String sql = "INSERT INTO job_applications "
                    + "(student_id,job_id,application_status) "
                    + "VALUES(?,?,'PENDING')";

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, studentId);
                ps.setInt(2, jobId);

                ps.executeUpdate();

                System.out.println("Job Application Submitted Successfully!");
                System.out.println("Application Status: PENDING");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // VIEW MY APPLICATIONS
    static void viewMyApplications() {

        System.out.print("Enter Student ID: ");
        int studentId = readInt();

        String sql = "SELECT a.application_id, j.job_role, "
                + "a.application_status "
                + "FROM job_applications a "
                + "JOIN jobs j ON a.job_id=j.job_id "
                + "WHERE a.student_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {

                System.out.println("\n===== MY APPLICATIONS =====");

                boolean found = false;

                while (rs.next()) {

                    found = true;

                    System.out.println("Application ID: "
                            + rs.getInt("application_id"));

                    System.out.println("Job Role: "
                            + rs.getString("job_role"));

                    System.out.println("Status: "
                            + rs.getString("application_status"));

                    System.out.println("-----------------------");
                }

                if (!found) {
                    System.out.println("No Applications Found!");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // VIEW ALL APPLICATIONS
    static void viewAllApplications() {

        String sql = "SELECT a.application_id, s.name, "
                + "j.job_role, a.application_status "
                + "FROM job_applications a "
                + "JOIN students s ON a.student_id=s.student_id "
                + "JOIN jobs j ON a.job_id=j.job_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("\n===== ALL APPLICATIONS =====");

            while (rs.next()) {

                System.out.println("Application ID: "
                        + rs.getInt("application_id"));

                System.out.println("Student Name: "
                        + rs.getString("name"));

                System.out.println("Job Role: "
                        + rs.getString("job_role"));

                System.out.println("Status: "
                        + rs.getString("application_status"));

                System.out.println("-----------------------");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // UPDATE APPLICATION STATUS
    static void updateApplicationStatus() {

        System.out.print("Enter Application ID: ");
        int applicationId = readInt();

        System.out.println("1. SELECTED");
        System.out.println("2. REJECTED");
        System.out.println("3. PENDING");

        System.out.print("Enter Status Choice: ");
        int choice = readInt();

        String status;

        switch (choice) {

            case 1:
                status = "SELECTED";
                break;

            case 2:
                status = "REJECTED";
                break;

            case 3:
                status = "PENDING";
                break;

            default:
                System.out.println("Invalid Choice!");
                return;
        }

        String sql = "UPDATE job_applications "
                + "SET application_status=? "
                + "WHERE application_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, applicationId);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("Application Status Updated Successfully!");
            } else {
                System.out.println("Application ID Not Found!");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}