import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ProviderSeeData extends JFrame {
    private String username;
    private JLabel headLabel, orgLabel, sponsorLabel, coOrgLabel, coSponsorLabel, submissionDateLabel;
    private JLabel tech1Label, tech2Label, tech3Label, tech4Label, tech5Label;
    private JLabel projNameLabel, projDescLabel, othersLabel;

    public ProviderSeeData(String username) {
        this.username = username;

        setTitle("Provider Information");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // Set layout manager
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);  // Add padding between components
        gbc.fill = GridBagConstraints.HORIZONTAL;  // Stretch components horizontally

        // Set light blue background for the main panel
        getContentPane().setBackground(new Color(173, 216, 230)); // Light blue color

        // Create and customize labels
        headLabel = new JLabel();
        orgLabel = new JLabel();
        sponsorLabel = new JLabel();
        coOrgLabel = new JLabel();
        coSponsorLabel = new JLabel();
        submissionDateLabel = new JLabel();
        tech1Label = new JLabel();
        tech2Label = new JLabel();
        tech3Label = new JLabel();
        tech4Label = new JLabel();
        tech5Label = new JLabel();
        projNameLabel = new JLabel();
        projDescLabel = new JLabel();
        othersLabel = new JLabel();

        // Set label font to make them stand out
        Font labelFont = new Font("Arial", Font.PLAIN, 14);
        JLabel[] labels = {headLabel, orgLabel, sponsorLabel, coOrgLabel, coSponsorLabel, submissionDateLabel, 
                           tech1Label, tech2Label, tech3Label, tech4Label, tech5Label, projNameLabel, projDescLabel, othersLabel};
        for (JLabel label : labels) {
            label.setFont(labelFont);
        }

        // Set up the form layout using GridBagLayout
        addLabelToGrid(gbc, "Head:", headLabel, 0);
        addLabelToGrid(gbc, "Organization:", orgLabel, 1);
        addLabelToGrid(gbc, "Sponsored By:", sponsorLabel, 2);
        addLabelToGrid(gbc, "Co-Organizer:", coOrgLabel, 3);
        addLabelToGrid(gbc, "Co-Sponsored:", coSponsorLabel, 4);
        addLabelToGrid(gbc, "Last Date of Submission:", submissionDateLabel, 5);
        addLabelToGrid(gbc, "Expected Technology 1:", tech1Label, 6);
        addLabelToGrid(gbc, "Expected Technology 2:", tech2Label, 7);
        addLabelToGrid(gbc, "Expected Technology 3:", tech3Label, 8);
        addLabelToGrid(gbc, "Expected Technology 4:", tech4Label, 9);
        addLabelToGrid(gbc, "Expected Technology 5:", tech5Label, 10);
        addLabelToGrid(gbc, "Project Name:", projNameLabel, 11);
        addLabelToGrid(gbc, "Project Description:", projDescLabel, 12);
        addLabelToGrid(gbc, "Others:", othersLabel, 13);

        // Add edit and done buttons with custom styling
        JButton editButton = createStyledButton("Edit", Color.ORANGE);
        JButton doneButton = createStyledButton("Done", Color.GREEN);
        editButton.setForeground(Color.BLACK);
        doneButton.setForeground(Color.BLACK);
        gbc.gridx = 0; gbc.gridy = 14;
        gbc.gridwidth = 1;
        add(editButton, gbc);

        gbc.gridx = 1;
        add(doneButton, gbc);

        // Add action listeners to buttons
        editButton.addActionListener(e -> {
            dispose();  // Close current frame
            new ProviderSignUpFrame(username);  // Redirect to ProviderSignUpFrame
        });

        doneButton.addActionListener(e -> {
            dispose();  // Close current frame
            new ProviderHomePage(username);  // Redirect to ProviderHomePage
        });

        // Retrieve and display the provider's data
        retrieveProviderData();
        setVisible(true);
    }

    // Method to simplify adding labels to the grid
    private void addLabelToGrid(GridBagConstraints gbc, String labelText, JLabel label, int gridY) {
        gbc.gridx = 0; gbc.gridy = gridY;
        add(new JLabel(labelText), gbc);
        gbc.gridx = 1;
        add(label, gbc);
    }

    // Method to create a styled button with hover effect
    private JButton createStyledButton(String text, Color baseColor) {
        JButton button = new JButton(text);
        button.setBackground(baseColor);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setPreferredSize(new Dimension(120, 40)); // Increase button size

        // Add hover effect to button
        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                button.setBackground(baseColor.darker());
            }
            public void mouseExited(MouseEvent e) {
                button.setBackground(baseColor);
            }
        });

        return button;
    }

    private void retrieveProviderData() {
        // Query to fetch data from the provider_information table
        String query = "SELECT head, organization, sponsoredBy, co_organizer, co_sponsored, last_date_of_submission, " +
                "ExpectedTechnology1, ExpectedTechnology2, ExpectedTechnology3, ExpectedTechnology4, ExpectedTechnology5, " +
                "project_name, project_description, others " +
                "FROM provider_information WHERE provider_username = ?";

        // Database connection and data retrieval
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                // Retrieve data from ResultSet and populate the labels
                headLabel.setText(rs.getString("head"));
                orgLabel.setText(rs.getString("organization"));
                sponsorLabel.setText(rs.getString("sponsoredBy"));
                coOrgLabel.setText(rs.getString("co_organizer"));
                coSponsorLabel.setText(rs.getString("co_sponsored"));
                submissionDateLabel.setText(rs.getString("last_date_of_submission"));
                tech1Label.setText(rs.getString("ExpectedTechnology1"));
                tech2Label.setText(rs.getString("ExpectedTechnology2"));
                tech3Label.setText(rs.getString("ExpectedTechnology3"));
                tech4Label.setText(rs.getString("ExpectedTechnology4"));
                tech5Label.setText(rs.getString("ExpectedTechnology5"));
                projNameLabel.setText(rs.getString("project_name"));
                projDescLabel.setText(rs.getString("project_description"));
                othersLabel.setText(rs.getString("others"));
            } else {
                JOptionPane.showMessageDialog(null, "No data found for username: " + username);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Database error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}