import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class StudentSignUpFrame extends JFrame implements ActionListener {
    // Declare Swing components
    private JTextField studentName, member2, member3, member4, leaderMail, alternateMail, contactNo, alternateContact;
    private JButton submitButton, doneButton, logoutButton, homeButton;
    private String username;  // Store the logged-in username

    public StudentSignUpFrame(String username) {
        this.username = username;  // Initialize the username

        // Set up the JFrame
        setTitle("Student Information Panel");
        setSize(500, 700);  // Increased size for better layout
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());  // Use BorderLayout for layout management

        // Create a panel for the form fields with sky blue background
        JPanel formPanel = new JPanel(new GridLayout(12, 2, 10, 10));  // Add spacing between components
        formPanel.setBackground(new Color(135, 206, 250));  // Sky blue color background

        // Create Font for labels
        Font labelFont = new Font("Arial", Font.BOLD, 20);

        // Initialize components
        studentName = new JTextField(username);  // Prefill the student name with the username
        member2 = new JTextField();
        member3 = new JTextField();
        member4 = new JTextField();
        leaderMail = new JTextField();
        alternateMail = new JTextField();
        contactNo = new JTextField();
        alternateContact = new JTextField();

        // Initialize buttons with colors
        submitButton = new JButton("Submit");
        submitButton.setBackground(Color.RED);
        submitButton.setForeground(Color.BLACK);
        submitButton.addActionListener(this);

        doneButton = new JButton("Done");
        doneButton.setBackground(Color.YELLOW);
        doneButton.setForeground(Color.BLACK);
        doneButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                redirectToHomePage();
            }
        });

        // Add form fields and labels to the panel with updated font size
        addLabelAndField(formPanel, "Student Name: ", studentName, labelFont);
        addLabelAndField(formPanel, "Member 2: ", member2, labelFont);
        addLabelAndField(formPanel, "Member 3: ", member3, labelFont);
        addLabelAndField(formPanel, "Member 4: ", member4, labelFont);
        addLabelAndField(formPanel, "Leader Email: ", leaderMail, labelFont);
        addLabelAndField(formPanel, "Alternate Email: ", alternateMail, labelFont);
        addLabelAndField(formPanel, "Contact No: ", contactNo, labelFont);
        addLabelAndField(formPanel, "Alternate Contact: ", alternateContact, labelFont);

        // Add buttons at the bottom of the form panel
        formPanel.add(submitButton);
        formPanel.add(doneButton);

        // Create a panel for the top-right buttons (Logout and Home)
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        // "Logout" button with Blue color
        logoutButton = new JButton("Logout");
        logoutButton.setBackground(Color.BLUE);
        logoutButton.setForeground(Color.BLACK);
        logoutButton.setPreferredSize(new Dimension(80, 30));
        logoutButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Assuming Main.java handles the logout functionality
                Main.main(null);  
                dispose();  // Close current window
            }
        });

        // "Home" button with Green color
        homeButton = new JButton("Home");
        homeButton.setBackground(Color.BLACK);
        homeButton.setForeground(Color.BLACK);
        homeButton.setPreferredSize(new Dimension(80, 30));
        homeButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Redirect to StudentHomePage with the username
                redirectToHomePage();
            }
        });

        // Add buttons to button panel
        buttonPanel.add(homeButton);
        buttonPanel.add(logoutButton);

        // Add components to the frame
        add(buttonPanel, BorderLayout.NORTH);  // Top-right button panel
        add(formPanel, BorderLayout.CENTER);  // Form panel

        setVisible(true);
    }

    // Helper method to add labels and fields to the form panel
    private void addLabelAndField(JPanel panel, String labelText, JTextField textField, Font font) {
        JLabel label = new JLabel(labelText);
        label.setFont(font);  // Set the font size to 20px
        panel.add(label);
        panel.add(textField);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == submitButton) {
            // Fetch data from text fields
            String student_name = studentName.getText();
            String member_2 = member2.getText();
            String member_3 = member3.getText();
            String member_4 = member4.getText();
            String leader_mail = leaderMail.getText();
            String alternate_mail = alternateMail.getText();
            String contact_no = contactNo.getText();
            String alternate_contact = alternateContact.getText();

            Connection conn = null;
            PreparedStatement pstmt = null;

            try {
                // Establish the database connection
                conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/jdbc_recruiter_project", "root", "localhost");

                // Disable auto-commit to handle transaction manually
                conn.setAutoCommit(false);

                // Check if the record exists
                String checkQuery = "SELECT COUNT(*) FROM student_information WHERE s_username = ?";
                pstmt = conn.prepareStatement(checkQuery);
                pstmt.setString(1, this.username);
                ResultSet rs = pstmt.executeQuery();

                rs.next();
                int count = rs.getInt(1);
                rs.close();
                pstmt.close();

                if (count > 0) {
                    // Record exists, update data
                    String updateQuery = "UPDATE student_information SET student_name = ?, member_2 = ?, member_3 = ?, member_4 = ?, leader_mail = ?, alternate_mail = ?, contac_no = ?, alternate_contact = ? WHERE s_username = ?";
                    pstmt = conn.prepareStatement(updateQuery);

                    pstmt.setString(1, student_name);
                    pstmt.setString(2, member_2);
                    pstmt.setString(3, member_3);
                    pstmt.setString(4, member_4);
                    pstmt.setString(5, leader_mail);
                    pstmt.setString(6, alternate_mail);
                    pstmt.setString(7, contact_no);
                    pstmt.setString(8, alternate_contact);
                    pstmt.setString(9, this.username);

                    pstmt.executeUpdate();
                    JOptionPane.showMessageDialog(this, "Information updated successfully!");

                } else {
                    // Record does not exist, insert new data
                    String insertQuery = "INSERT INTO student_information (student_name, member_2, member_3, member_4, leader_mail, alternate_mail, contac_no, alternate_contact, s_username) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
                    pstmt = conn.prepareStatement(insertQuery);

                    pstmt.setString(1, student_name);
                    pstmt.setString(2, member_2);
                    pstmt.setString(3, member_3);
                    pstmt.setString(4, member_4);
                    pstmt.setString(5, leader_mail);
                    pstmt.setString(6, alternate_mail);
                    pstmt.setString(7, contact_no);
                    pstmt.setString(8, alternate_contact);
                    pstmt.setString(9, this.username);

                    pstmt.executeUpdate();
                    JOptionPane.showMessageDialog(this, "Information inserted successfully!");
                }

                // Commit the transaction
                conn.commit();

                // Redirect to StudentHomePage after the successful operation
                redirectToHomePage();

            } catch (SQLException ex) {
                ex.printStackTrace();
                try {
                    if (conn != null) {
                        conn.rollback();  // Rollback transaction in case of failure
                    }
                } catch (SQLException rollbackEx) {
                    rollbackEx.printStackTrace();
                }
            } finally {
                // Close resources
                try {
                    if (pstmt != null) pstmt.close();
                    if (conn != null) conn.close();
                } catch (SQLException closeEx) {
                    closeEx.printStackTrace();
                }
            }
        }
    }

    private void redirectToHomePage() {
        // Redirect to StudentHomePage with the username
        StudentHomepage.createAndShowGUI(username);  
        dispose();  // Close the current window
    }
}