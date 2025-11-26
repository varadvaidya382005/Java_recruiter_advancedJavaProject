import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import java.util.UUID;

public class StudentSeeProjects extends JFrame {

    private JTable projectTable;
    private JButton selectProjectButton;
    private JButton homeButton; // Home button
    private JButton logoutButton; // Logout button
    private String selectedProjectName = null;
    private String selectedPassKey = null;

    public StudentSeeProjects(String username) {
        setTitle("Student View Projects");
        setSize(1000, 400); // Window size
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Center the window

        // Set background color of the frame to light purple
        getContentPane().setBackground(new Color(230, 230, 250)); // Light purple

        // Create the table model and override isCellEditable to make the table non-editable
        DefaultTableModel tableModel = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make all cells non-editable
            }
        };

        // Define column names
        String[] columnNames = {
            "Project Name", "Head", "Organization", "Sponsored By", "Co-Organizer",
            "Last Date of Submission", "Expected Technology 1", "Expected Technology 2",
            "Expected Technology 3", "Expected Technology 4", "Expected Technology 5",
            "Project Description", "Others"
        };

        // Add columns to the table model
        for (String columnName : columnNames) {
            tableModel.addColumn(columnName);
        }

        // Initialize the JTable with the model
        projectTable = new JTable(tableModel) {
            @Override
            public String getToolTipText(java.awt.event.MouseEvent e) {
                java.awt.Point point = e.getPoint();
                int row = rowAtPoint(point);
                int column = columnAtPoint(point);

                if (row != -1 && column != -1) {
                    Object value = getValueAt(row, column);
                    if (value != null) {
                        return value.toString(); // Show the content of the cell as the tooltip
                    }
                }
                return null; // No tooltip if the cell is empty
            }
        };

        // Set preferred widths for columns (optional)
        projectTable.getColumnModel().getColumn(0).setPreferredWidth(200); // "Project Name"
        projectTable.getColumnModel().getColumn(11).setPreferredWidth(300); // "Project Description"

        // Add table to a scroll pane with vertical scrolling
        JScrollPane scrollPane = new JScrollPane(projectTable, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setBorder(BorderFactory.createLineBorder(Color.BLACK)); // Add black border to scroll pane

        // Set table header styling (sky blue color, larger font, and bold)
        JTableHeader tableHeader = projectTable.getTableHeader();
        tableHeader.setBackground(new Color(135, 206, 250)); // Sky blue color
        tableHeader.setFont(new Font("Arial", Font.BOLD, 16)); // Larger font and bold
        tableHeader.setPreferredSize(new Dimension(tableHeader.getWidth(), 35)); // Increase header height

        // Set table cell renderer for padding and custom row height
        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer();
        cellRenderer.setHorizontalAlignment(SwingConstants.CENTER); // Center-align text
        projectTable.setRowHeight(30); // Increase row height

        // Apply the cell renderer to each column
        for (int i = 0; i < projectTable.getColumnCount(); i++) {
            projectTable.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);
        }

        // Set font for table content
        projectTable.setFont(new Font("Arial", Font.PLAIN, 14)); // Set table font and size
        projectTable.setGridColor(Color.BLACK); // Set grid color to black
        projectTable.setShowGrid(true); // Enable grid display

        // Create and add Select Project button
        selectProjectButton = new JButton("Select Project");
        selectProjectButton.setFont(new Font("Arial", Font.BOLD, 14)); // Set button font size
        selectProjectButton.setBackground(Color.LIGHT_GRAY); // Set button background color
        selectProjectButton.setPreferredSize(new Dimension(200, 40)); // Increase button size

        // Create Home button
        homeButton = new JButton("Home");
        homeButton.setFont(new Font("Arial", Font.BOLD, 14));
        homeButton.setBackground(Color.YELLOW); // Set background color to yellow
        homeButton.setPreferredSize(new Dimension(200, 40)); // Increase button size

        // Create Logout button
        logoutButton = new JButton("Logout");
        logoutButton.setFont(new Font("Arial", Font.BOLD, 14));
        logoutButton.setBackground(Color.RED); // Set background color to red
        logoutButton.setPreferredSize(new Dimension(200, 40)); // Increase button size

        // Layout settings for the frame
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT)); // Panel for buttons
        buttonPanel.setBackground(new Color(230, 230, 250)); // Set light purple background for button panel
        buttonPanel.add(homeButton);
        buttonPanel.add(logoutButton);
        
        setLayout(new BorderLayout());
        add(scrollPane, BorderLayout.CENTER); // Add scroll pane to the center
        add(buttonPanel, BorderLayout.NORTH); // Add button panel to the top
        add(selectProjectButton, BorderLayout.SOUTH); // Add Select Project button to the bottom

        // Load project data from the database
        loadProjectData(tableModel);

        // Add button click listener for Select Project button
        selectProjectButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int selectedRow = projectTable.getSelectedRow();
                if (selectedRow != -1) {
                    selectedProjectName = (String) projectTable.getValueAt(selectedRow, 0); // Get project name

                    // Generate a random passkey
                    selectedPassKey = UUID.randomUUID().toString().substring(0, 8);

                    JOptionPane.showMessageDialog(null, "Project Selected: " + selectedProjectName + "\nPasskey: " + selectedPassKey);

                    // Navigate to the next page (StudentSubmitProject)
                    new StudentSubmitProject(selectedProjectName, selectedPassKey, username);
                    dispose(); // Close the current frame
                } else {
                    JOptionPane.showMessageDialog(null, "Please select a project to submit.");
                }
            }
        });

        // Add action listeners for Home and Logout buttons
        homeButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Redirect to the home page
                StudentHomepage.createAndShowGUI(username);
                dispose(); // Close current frame
            }
        });

        logoutButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Logout logic (if any) can be added here
                dispose(); // Close current frame
                System.exit(0); // Exit the application
            }
        });

        setVisible(true); // Make the frame visible
    }

    // Method to load project data from the database
    private void loadProjectData(DefaultTableModel tableModel) {
        Connection conn = DBConnection.getConnection();
        String query = "SELECT project_name, head, organization, sponsoredBy, co_organizer, last_date_of_submission, " +
                "ExpectedTechnology1, ExpectedTechnology2, ExpectedTechnology3, ExpectedTechnology4, ExpectedTechnology5, " +
                "project_description, others FROM provider_information";

        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            ResultSet rs = stmt.executeQuery();

            // Add rows to the table model
            while (rs.next()) {
                String projectName = rs.getString("project_name");
                String head = rs.getString("head");
                String organization = rs.getString("organization");
                String sponsoredBy = rs.getString("sponsoredBy");
                String coOrganizer = rs.getString("co_organizer");
                String lastDate = rs.getString("last_date_of_submission");
                String tech1 = rs.getString("ExpectedTechnology1");
                String tech2 = rs.getString("ExpectedTechnology2");
                String tech3 = rs.getString("ExpectedTechnology3");
                String tech4 = rs.getString("ExpectedTechnology4");
                String tech5 = rs.getString("ExpectedTechnology5");
                String projectDesc = rs.getString("project_description");
                String others = rs.getString("others");

                tableModel.addRow(new Object[]{projectName, head, organization, sponsoredBy, coOrganizer, lastDate, 
                        tech1, tech2, tech3, tech4, tech5, projectDesc, others});
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}