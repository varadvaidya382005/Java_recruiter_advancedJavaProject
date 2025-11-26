import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ProviderSeeWhoEnrolled extends JFrame {

    private JTable table;
    private JScrollPane scrollPane;
    private String username;

    public ProviderSeeWhoEnrolled(String username) {
        this.username = username;

        setTitle("See Who Enrolled");
        setSize(1000, 600);  // Make it wide enough for scrolling
        setLayout(new BorderLayout());

        // Fetch and display the data
        fetchAndDisplayData(username);

        // Add "OK" button
        JButton okButton = new JButton("OK");
        okButton.addActionListener(e -> {
            // Redirect to homepage with username
            dispose();
            redirectToHomePage(username);
        });
        add(okButton, BorderLayout.SOUTH);

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setVisible(true);
    }

    private void fetchAndDisplayData(String username) {
        Connection conn = DBConnection.getConnection();  // Assuming DBConnection class exists and returns a valid connection
        if (conn == null) {
            JOptionPane.showMessageDialog(null, "Database connection failed.");
            return;
        }

        String getProjectNameQuery = "SELECT project_name FROM provider_information WHERE provider_username = ?";
        String getStudentsQuery = "SELECT student_name, member_2, member_3, member_4, leader_mail, alternate_mail, " +
                "contac_no, alternate_contact, project_idea_1, project_idea_2, project_idea_3, s_username, " +
                "submission_1, submission_2, submission_3 " +  // Added columns for submission links
                "FROM student_information WHERE project_idea_1 = ? OR project_idea_2 = ? OR project_idea_3 = ?";

        try (PreparedStatement projectStmt = conn.prepareStatement(getProjectNameQuery)) {
            // Retrieve project_name from provider_information
            projectStmt.setString(1, username);
            ResultSet projectRs = projectStmt.executeQuery();

            if (projectRs.next()) {
                String projectName = projectRs.getString("project_name");

                // Now retrieve the students based on the project name
                try (PreparedStatement studentsStmt = conn.prepareStatement(getStudentsQuery)) {
                    studentsStmt.setString(1, projectName);
                    studentsStmt.setString(2, projectName);
                    studentsStmt.setString(3, projectName);

                    ResultSet studentsRs = studentsStmt.executeQuery();

                    // Columns of the table
                    String[] columns = {"Team Lead", "Member 2", "Member 3", "Member 4", "Lead Email", "Alt. Email",
                            "Lead MOB.", "Alt MOB.", "Username", "Submission Link"};  // Added "Submission Link" column

                    // Fetch data for the table
                    Object[][] data = fetchStudentData(studentsRs, projectName);

                    // Create table
                    table = new JTable(data, columns) {
                        // Enable tooltip on hover
                        @Override
                        public String getToolTipText(MouseEvent e) {
                            int row = rowAtPoint(e.getPoint());
                            int col = columnAtPoint(e.getPoint());
                            return getValueAt(row, col).toString();
                        }
                    };

                    // Customize table look and feel
                    styleTable();

                    // Add the table to the scrollable pane
                    scrollPane = new JScrollPane(table, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
                    add(scrollPane, BorderLayout.CENTER);

                } catch (SQLException e) {
                    JOptionPane.showMessageDialog(null, "Error retrieving student data: " + e.getMessage());
                    e.printStackTrace();
                }
            } else {
                JOptionPane.showMessageDialog(null, "No project found for this provider.");
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error retrieving project name: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private Object[][] fetchStudentData(ResultSet rs, String projectName) throws SQLException {
        // Assuming a max of 100 students for simplicity
        Object[][] data = new Object[100][10];  // Added one more column for submission links
        int rowCount = 0;

        while (rs.next()) {
            data[rowCount][0] = rs.getString("student_name");
            data[rowCount][1] = rs.getString("member_2");
            data[rowCount][2] = rs.getString("member_3");
            data[rowCount][3] = rs.getString("member_4");
            data[rowCount][4] = rs.getString("leader_mail");
            data[rowCount][5] = rs.getString("alternate_mail");
            data[rowCount][6] = rs.getString("contac_no");  // It's 'contac_no' as per your request
            data[rowCount][7] = rs.getString("alternate_contact");
            data[rowCount][8] = rs.getString("s_username");

            // Determine the correct submission link based on the project idea
            String submissionLink = "Not Submitted";
            if (projectName.equals(rs.getString("project_idea_1")) && rs.getString("submission_1") != null) {
                submissionLink = rs.getString("submission_1");
            } else if (projectName.equals(rs.getString("project_idea_2")) && rs.getString("submission_2") != null) {
                submissionLink = rs.getString("submission_2");
            } else if (projectName.equals(rs.getString("project_idea_3")) && rs.getString("submission_3") != null) {
                submissionLink = rs.getString("submission_3");
            }

            data[rowCount][9] = submissionLink;  // Set submission link
            rowCount++;
        }

        // Resize array to actual row count
        Object[][] trimmedData = new Object[rowCount][10];
        System.arraycopy(data, 0, trimmedData, 0, rowCount);

        return trimmedData;
    }

    private void styleTable() {
        // Center align all cells and set font
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        centerRenderer.setVerticalAlignment(SwingConstants.CENTER);
        centerRenderer.setFont(new Font("Arial", Font.PLAIN, 16));  // Adjusted font size

        // Set the row height to 40px
        table.setRowHeight(40);

        // Apply the center renderer to all columns
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        // Set table header style
        JTableHeader header = table.getTableHeader();
        header.setBackground(new Color(135, 206, 250));  // Sky blue color
        header.setFont(new Font("Arial", Font.BOLD, 18));  // Adjusted font size
        header.setPreferredSize(new Dimension(header.getWidth(), 40));  // Adjusted header height

        // Set table borders
        table.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
    }

    private void redirectToHomePage(String username) {
        // Logic to redirect to the homepage with the username parameter
        // You can replace this with actual code that navigates to the homepage
        JOptionPane.showMessageDialog(this, "Redirecting to homepage with username: " + username);
        this.dispose();  // Close the current window
    }
}