import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;

public class StudentSubmitProject extends JFrame {

        private String projectName;  // Project Name from the previous page
        private String providerPassKey;  // Secret provider passkey (unknown to user)
        private String username;  // Username passed from the previous page

    public StudentSubmitProject(String projectName, String providerPassKey, String username) {
        this.projectName = projectName;
        this.providerPassKey = providerPassKey;
        this.username = username;
        
        setTitle("Student Submit Project");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Create UI components
        JLabel nameLabel = new JLabel("Project Name: " + projectName);
        JLabel usernameLabel = new JLabel("Username: " + username);
        JButton submitButton = new JButton("Submit");

        // Set layout and add components
        setLayout(new GridLayout(3, 1));
        add(nameLabel);
        add(usernameLabel);
        add(submitButton);

        // Add action listener for submission
        submitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                submitProjectToDatabase();  // Call method to submit project based on username
            }
        });

        setVisible(true);
    }

    // Method to store selected project idea based on availability (project_idea1, project_idea2, project_idea3)
    private void submitProjectToDatabase() {
        Connection conn = DBConnection.getConnection();

        // Log the username used for submission
        System.out.println("Submitting project for Username: " + username);

        // Query to check for availability of project ideas in student_information using username
        String checkQuery = "SELECT project_idea_1, project_idea_2, project_idea_3 FROM student_information WHERE s_username = ?";

        try (PreparedStatement stmt = conn.prepareStatement(checkQuery)) {
            stmt.setString(1, username);  // Set the username
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                System.out.println("Username matched in the database.");
                String projectIdea1 = rs.getString("project_idea_1");
                String projectIdea2 = rs.getString("project_idea_2");
                String projectIdea3 = rs.getString("project_idea_3");

                String updateQuery = null;

                // Check for an available project slot
                if (projectIdea1 == null) {
                    updateQuery = "UPDATE student_information SET project_idea_1 = ? WHERE s_username = ?";
                } else if (projectIdea2 == null) {
                    updateQuery = "UPDATE student_information SET project_idea_2 = ? WHERE s_username = ?";
                } else if (projectIdea3 == null) {
                    updateQuery = "UPDATE student_information SET project_idea_3 = ? WHERE s_username = ?";
                } else {
                    // All project ideas are filled
                    JOptionPane.showMessageDialog(null, "You can't select any more projects. All project ideas are already filled.");
                    return;
                }

                // Execute the update query if a slot was found
                if (updateQuery != null) {
                    try (PreparedStatement updateStmt = conn.prepareStatement(updateQuery)) {
                        updateStmt.setString(1, projectName);  // Set the project name
                        updateStmt.setString(2, username);  // Set the username

                        int rowsUpdated = updateStmt.executeUpdate();

                        if (rowsUpdated > 0) {
                            JOptionPane.showMessageDialog(null, "Project submitted successfully!");
                            StudentHomepage.createAndShowGUI(username);
                            dispose();  // Close the window after successful submission
                        } else {
                            JOptionPane.showMessageDialog(null, "Failed to submit the project.");
                        }
                    }
                }
            } else {
                System.out.println("No match found for the username in the database.");
                JOptionPane.showMessageDialog(null, "Invalid Username. Please try again.");
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error submitting project: " + e.getMessage());
            e.printStackTrace();
        }
    }
}