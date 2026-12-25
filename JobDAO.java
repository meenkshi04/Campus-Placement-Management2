
package com.codegnan.app.javaapp15.program;

import java.sql.*;

public class JobDAO {

    public void addJob(
            String company,
            String title,
            double minPercentage) {

        String sql =
                "INSERT INTO jobs(company_name, job_title, min_percentage) "
                + "VALUES (?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, company);
            ps.setString(2, title);
            ps.setDouble(3, minPercentage);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("Job added successfully!");
            }

        } catch (Exception e) {

            System.out.println("Job insertion failed: "
                    + e.getMessage());
        }
    }

    public void viewJobs() {

        String sql = "SELECT * FROM jobs";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("\n--- Available Jobs ---");

            boolean found = false;

            while (rs.next()) {

                found = true;

                System.out.println("Job ID: "
                        + rs.getInt("job_id"));

                System.out.println("Company: "
                        + rs.getString("company_name"));

                System.out.println("Job Title: "
                        + rs.getString("job_title"));

                System.out.println("Minimum Percentage: "
                        + rs.getDouble("min_percentage"));

                System.out.println("----------------------");
            }

            if (!found) {
                System.out.println("No jobs available.");
            }

        } catch (Exception e) {

            System.out.println("Error: " + e.getMessage());
        }
    }
}
