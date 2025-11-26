import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ProviderSignUpFrame extends JFrame {
    private JTextField headField, orgField, sponsorField, coOrgField, coSponsorField;
    private JTextField submissionDateField, projNameField, tech1Field, tech2Field, tech3Field, tech4Field, tech5Field;
    private JTextArea projDescArea, othersArea;
    private JPasswordField passkeyField;
    private String username;

    public ProviderSignUpFrame(String username) {
        this.username = username;  // Set the username from the previous page

        setTitle("Provider Sign Up/Update");
        setSize(600, 600);
        setLayout(new GridLayout(0, 2, 10, 10));  // Simple GridLayout for placing fields

        // Create UI fields
        headField = new JTextField(20);
        orgField = new JTextField(20);
        sponsorField = new JTextField(20);
        coOrgField = new JTextField(20);
        coSponsorField = new JTextField(20);
        submissionDateField = new JTextField(20);
        projNameField = new JTextField(20);
        tech1Field = new JTextField(20);
        tech2Field = new JTextField(20);
        tech3Field = new JTextField(20);
        tech4Field = new JTextField(20);
        tech5Field = new JTextField(20);
        projDescArea = new JTextArea(3, 20);
        othersArea = new JTextArea(3, 20);
        passkeyField = new JPasswordField(20);

        // Add UI Components
        add(new JLabel("Head:")); add(headField);
        add(new JLabel("Organization:")); add(orgField);
        add(new JLabel("Sponsored By:")); add(sponsorField);
        add(new JLabel("Co-Organizer:")); add(coOrgField);
        add(new JLabel("Co-Sponsored:")); add(coSponsorField);
        add(new JLabel("Last Date of Submission:")); add(submissionDateField);
        add(new JLabel("Project Name:")); add(projNameField);
        add(new JLabel("Project Description:")); add(new JScrollPane(projDescArea));
        add(new JLabel("Expected Technology 1:")); add(tech1Field);
        add(new JLabel("Expected Technology 2:")); add(tech2Field);
        add(new JLabel("Expected Technology 3:")); add(tech3Field);
        add(new JLabel("Expected Technology 4:")); add(tech4Field);
        add(new JLabel("Expected Technology 5:")); add(tech5Field);
        add(new JLabel("Others:")); add(new JScrollPane(othersArea));
        add(new JLabel("Passkey:")); add(passkeyField);

        // Add submit and ok buttons
        JButton submitButton = new JButton("Submit");
        JButton okButton = new JButton("OK");
        add(submitButton);
        add(okButton);

        // Action for Submit Button: Save data and redirect to ProviderHomePage with a message
        submitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                saveProviderInformation();  // Save data
                JOptionPane.showMessageDialog(null, "Data inserted successfully, redirecting to homepage.");
                redirectToHomePage();  // Redirect to ProviderHomePage
            }
        });

        // Action for OK Button: Simply redirect to ProviderHomePage without saving data
        okButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                redirectToHomePage();  // Redirect to ProviderHomePage
            }
        });

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
    }

    private void saveProviderInformation() {
        Connection conn = DBConnection.getConnection();  // Get the connection
        if (conn == null) {
            JOptionPane.showMessageDialog(null, "Database connection failed.");
            return;
        }

        String queryCheck = "SELECT * FROM provider_information WHERE provider_username = ?";
        String queryMaxPid = "SELECT MAX(pid) AS max_pid FROM provider_information"; // Query to get the max pid
        String queryInsert = "INSERT INTO provider_information (pid, provider_username, head, organization, sponsoredBy, co_organizer, " +
                "co_sponsored, last_date_of_submission, ExpectedTechnology1, ExpectedTechnology2, ExpectedTechnology3, " +
                "ExpectedTechnology4, ExpectedTechnology5, project_name, project_description, others, passkey) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?,?)";
        String queryUpdate = "UPDATE provider_information SET head = ?, organization = ?, sponsoredBy = ?, co_organizer = ?, " +
                "co_sponsored = ?, last_date_of_submission = ?, ExpectedTechnology1 = ?, ExpectedTechnology2 = ?, " +
                "ExpectedTechnology3 = ?, ExpectedTechnology4 = ?, ExpectedTechnology5 = ?, project_name = ?, " +
                "project_description = ?, others = ?, passkey = ? WHERE provider_username = ?";

        try (PreparedStatement checkStmt = conn.prepareStatement(queryCheck)) {
            checkStmt.setString(1, username);
            ResultSet rs = checkStmt.executeQuery();

            if (rs.next()) {
                // Update existing record
                try (PreparedStatement updateStmt = conn.prepareStatement(queryUpdate)) {
                    updateStmt.setString(1, headField.getText());
                    updateStmt.setString(2, orgField.getText());
                    updateStmt.setString(3, sponsorField.getText());
                    updateStmt.setString(4, coOrgField.getText());
                    updateStmt.setString(5, coSponsorField.getText());
                    updateStmt.setString(6, submissionDateField.getText());
                    updateStmt.setString(7, tech1Field.getText());
                    updateStmt.setString(8, tech2Field.getText());
                    updateStmt.setString(9, tech3Field.getText());
                    updateStmt.setString(10, tech4Field.getText());
                    updateStmt.setString(11, tech5Field.getText());
                    updateStmt.setString(12, projNameField.getText());
                    updateStmt.setString(13, projDescArea.getText());
                    updateStmt.setString(14, othersArea.getText());
                    updateStmt.setString(15, new String(passkeyField.getPassword()));
                    updateStmt.setString(16, username);

                    updateStmt.executeUpdate();
                    JOptionPane.showMessageDialog(null, "Data updated successfully!");
                }
            } else {
                // Insert new record
                int newPid = 1; // Default value for pid if no records exist

                // Retrieve the current maximum pid value
                try (PreparedStatement maxPidStmt = conn.prepareStatement(queryMaxPid)) {
                    ResultSet maxPidRs = maxPidStmt.executeQuery();
                    if (maxPidRs.next()) {
                        newPid = maxPidRs.getInt("max_pid") + 1; // Increment max pid by 1
                    }
                }

                try (PreparedStatement insertStmt = conn.prepareStatement(queryInsert)) {
                    insertStmt.setInt(1, newPid); // Set the incremented pid
                    insertStmt.setString(2, username);
                    insertStmt.setString(3, headField.getText());
                    insertStmt.setString(4, orgField.getText());
                    insertStmt.setString(5, sponsorField.getText());
                    insertStmt.setString(6, coOrgField.getText());
                    insertStmt.setString(7, coSponsorField.getText());
                    insertStmt.setString(8, submissionDateField.getText());
                    insertStmt.setString(9, tech1Field.getText());
                    insertStmt.setString(10, tech2Field.getText());
                    insertStmt.setString(11, tech3Field.getText());
                    insertStmt.setString(12, tech4Field.getText());
                    insertStmt.setString(13, tech5Field.getText());
                    insertStmt.setString(14, projNameField.getText());
                    insertStmt.setString(15, projDescArea.getText());
                    insertStmt.setString(16, othersArea.getText());
                    insertStmt.setString(17, new String(passkeyField.getPassword())); // This is the last parameter


                   


                    insertStmt.executeUpdate();
                    JOptionPane.showMessageDialog(null, "Data inserted successfully!");
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Database error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void redirectToHomePage() {
        // Redirect to ProviderHomePage and pass the username
        this.dispose();  // Close the current frame
        new ProviderHomePage(username);  // Assume ProviderHomePage takes the username as a parameter
    }

    
}