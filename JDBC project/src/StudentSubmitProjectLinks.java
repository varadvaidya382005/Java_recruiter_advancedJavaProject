import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class StudentSubmitProjectLinks extends JFrame {
    private JTextField projectIdea1Field, projectIdea2Field, projectIdea3Field;
    private JTextField submission1Field, submission2Field, submission3Field;
    private JButton editButton1, editButton2, editButton3;
    private JButton homeButton, logoutButton; // Declare buttons
    private String username;

    public StudentSubmitProjectLinks(String username) {
        this.username = username;

        setTitle("Student Submit Project Links");
        setSize(600, 400);
        setLayout(new GridLayout(0, 2, 10, 10));

        // Set the background color
        getContentPane().setBackground(new Color(135, 206, 235));

        // Create UI fields
        projectIdea1Field = new JTextField(20);
        projectIdea2Field = new JTextField(20);
        projectIdea3Field = new JTextField(20);
        submission1Field = new JTextField(20);
        submission2Field = new JTextField(20);
        submission3Field = new JTextField(20);

        projectIdea1Field.setEditable(false);
        projectIdea2Field.setEditable(false);
        projectIdea3Field.setEditable(false);

        // Load student data from the database
        loadStudentData();

        // Add UI components
        add(new JLabel("Project Idea 1:")); add(projectIdea1Field);
        add(new JLabel("Submission 1:")); add(createSubmissionPanel(submission1Field, editButton1, 1));

        add(new JLabel("Project Idea 2:")); add(projectIdea2Field);
        add(new JLabel("Submission 2:")); add(createSubmissionPanel(submission2Field, editButton2, 2));

        add(new JLabel("Project Idea 3:")); add(projectIdea3Field);
        add(new JLabel("Submission 3:")); add(createSubmissionPanel(submission3Field, editButton3, 3));

        JButton submitButton = new JButton("Submit");
        add(new JLabel("")); // Empty label for layout
        add(submitButton);

        // Home Button
        homeButton = new JButton("Home");
        homeButton.setBackground(Color.YELLOW); // Set background color to yellow
        homeButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                redirectToHomePage(); // Redirect to home page
            }
        });

        // Logout Button
        logoutButton = new JButton("Logout");
        logoutButton.setBackground(Color.RED); // Set background color to red
        logoutButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Close all windows and exit the application
                dispose();
                System.exit(0);
            }
        });

        // Add buttons to the top right corner
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(homeButton);
        buttonPanel.add(logoutButton);
        add(buttonPanel); // Add the button panel to the frame

        submitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                saveStudentSubmissions();  // Save data and redirect
            }
        });

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Center the frame on the screen
        setVisible(true);
    }

    // Method to create submission field with edit button
    private JPanel createSubmissionPanel(JTextField submissionField, JButton editButton, int submissionNumber) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(submissionField, BorderLayout.CENTER);

        editButton = new JButton("Edit");
        editButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                authenticateAndEdit(submissionField, submissionNumber);
            }
        });
        panel.add(editButton, BorderLayout.EAST);

        // Initially hide edit button if the submission field is empty
        if (submissionField.getText().isEmpty()) {
            editButton.setVisible(false);
        }

        return panel;
    }

    // Method to authenticate user when clicking on edit
    private void authenticateAndEdit(JTextField submissionField, int submissionNumber) {
        // Show dialog for username and password
        JPanel panel = new JPanel(new GridLayout(0, 2));
        JTextField usernameField = new JTextField();
        JPasswordField passwordField = new JPasswordField();
        panel.add(new JLabel("Username:"));
        panel.add(usernameField);
        panel.add(new JLabel("Password:"));
        panel.add(passwordField);

        int result = JOptionPane.showConfirmDialog(null, panel, "Authenticate", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            String enteredUsername = usernameField.getText();
            String enteredPassword = new String(passwordField.getPassword());

            if (authenticateUser(enteredUsername, enteredPassword)) {
                submissionField.setEditable(true);  // Make field editable on successful authentication
            } else {
                JOptionPane.showMessageDialog(null, "Authentication failed!");
            }
        }
    }

    // Method to authenticate user from the student_user_login table
    private boolean authenticateUser(String enteredUsername, String enteredPassword) {
        Connection conn = DBConnection.getConnection();
        if (conn == null) {
            JOptionPane.showMessageDialog(null, "Database connection failed.");
            return false;
        }

        String query = "SELECT * FROM student_user_login WHERE s_username = ? AND s_password = ?";
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, enteredUsername);
            stmt.setString(2, enteredPassword);

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return enteredUsername.equals(this.username);  // Ensure the authenticated user matches the passed username
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    // Method to load student data from the student_information table
    private void loadStudentData() {
        Connection conn = DBConnection.getConnection();
        if (conn == null) {
            JOptionPane.showMessageDialog(null, "Database connection failed.");
            return;
        }

        String query = "SELECT * FROM student_information WHERE s_username = ?";
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, username);

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                projectIdea1Field.setText(rs.getString("project_idea_1"));
                projectIdea2Field.setText(rs.getString("project_idea_2"));
                projectIdea3Field.setText(rs.getString("project_idea_3"));

                submission1Field.setText(rs.getString("submission_1"));
                submission2Field.setText(rs.getString("submission_2"));
                submission3Field.setText(rs.getString("submission_3"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Method to save student submissions to the student_information table
    private void saveStudentSubmissions() {
        Connection conn = DBConnection.getConnection();
        if (conn == null) {
            JOptionPane.showMessageDialog(null, "Database connection failed.");
            return;
        }

        String query = "UPDATE student_information SET submission_1 = ?, submission_2 = ?, submission_3 = ? WHERE s_username = ?";
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, submission1Field.getText());
            stmt.setString(2, submission2Field.getText());
            stmt.setString(3, submission3Field.getText());
            stmt.setString(4, username);

            stmt.executeUpdate();
            JOptionPane.showMessageDialog(null, "Submissions saved successfully!");
            redirectToHomePage();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Method to redirect to StudentHomePage
    private void redirectToHomePage() {
        this.dispose();  // Close the current frame
        StudentHomepage.createAndShowGUI(username);  // Redirect to StudentHomePage (assumed to take username as a parameter)
    }
}