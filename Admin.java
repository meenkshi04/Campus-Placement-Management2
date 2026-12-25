
package com.codegnan.app.javaapp15.program;

import java.sql.*;

public class Admin {

    public void viewReports() {

        String sql =
                "SELECT "
                + "(SELECT COUNT(*) FROM students) AS total_students, "
                + "(SELECT COUNT(*) FROM jobs) AS total_jobs, "
                + "(SELECT COUNT(*) FROM job_applications) AS total_applications, "
                + "(SELECT COUNT(*) FROM job_applications "
                + "WHERE application_status = 'PENDING') AS pending, "
                + "(SELECT COUNT(*) FROM job_applications "
                + "WHERE application_status = 'SELECTED') AS selected, "
                + "(SELECT COUNT(*) FROM job_applications "
                + "WHERE application_status = 'REJECTED') AS rejected";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {

                System.out.println("\n===== PLACEMENT REPORT =====");

                System.out.println("Total Students: "
                        + rs.getInt("total_students"));

                System.out.println("Total Jobs: "
                        + rs.getInt("total_jobs"));

                System.out.println("Total Applications: "
                        + rs.getInt("total_applications"));

                System.out.println("Pending Applications: "
                        + rs.getInt("pending"));

                System.out.println("Selected Applications: "
                        + rs.getInt("selected"));

                System.out.println("Rejected Applications: "
                        + rs.getInt("rejected"));

                System.out.println("============================");
            }

        } catch (Exception e) {

            System.out.println("Report error: "
                    + e.getMessage());
        }
    }
}
