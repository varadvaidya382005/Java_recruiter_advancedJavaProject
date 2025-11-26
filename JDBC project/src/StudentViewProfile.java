import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class StudentViewProfile extends JFrame {
    private String username;  // Store the username
    private JLabel studentNameLabelValue, member2LabelValue, member3LabelValue, member4LabelValue, leaderMailLabelValue, alternateMailLabelValue, contactNoLabelValue, alternateContactLabelValue;
    private JLabel projectIdea1LabelValue, projectIdea2LabelValue, projectIdea3LabelValue;
    
    public StudentViewProfile(String username) {
        this.username = username;  // Initialize the username
        setTitle("Student Profile");
        setSize(500, 700);  // Adjusted the size for better fit
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Set the background color to sky blue
        JPanel panel = new JPanel();
        panel.setBackground(new Color(135, 206, 235));  // SkyBlue color
        panel.setLayout(new GridLayout(14, 2, 10, 10));  // Adjusted for additional rows
        getContentPane().add(panel);  // Add the panel to the content pane

        // Create labels for the fields
        JLabel studentNameLabel = new JLabel("Student Name:");
        JLabel member2Label = new JLabel("Member 2:");
        JLabel member3Label = new JLabel("Member 3:");
        JLabel member4Label = new JLabel("Member 4:");
        JLabel leaderMailLabel = new JLabel("Leader Email:");
        JLabel alternateMailLabel = new JLabel("Alternate Email:");
        JLabel contactNoLabel = new JLabel("Contact No:");
        JLabel alternateContactLabel = new JLabel("Alternate Contact:");
        JLabel projectIdea1Label = new JLabel("Project Idea 1:");
        JLabel projectIdea2Label = new JLabel("Project Idea 2:");
        JLabel projectIdea3Label = new JLabel("Project Idea 3:");

        // Labels to show the fetched data (non-editable)
        studentNameLabelValue = new JLabel();
        member2LabelValue = new JLabel();
        member3LabelValue = new JLabel();
        member4LabelValue = new JLabel();
        leaderMailLabelValue = new JLabel();
        alternateMailLabelValue = new JLabel();
        contactNoLabelValue = new JLabel();
        alternateContactLabelValue = new JLabel();
        projectIdea1LabelValue = new JLabel();
        projectIdea2LabelValue = new JLabel();
        projectIdea3LabelValue = new JLabel();

        // Add components to panel
        panel.add(studentNameLabel);
        panel.add(studentNameLabelValue);
        panel.add(member2Label);
        panel.add(member2LabelValue);
        panel.add(member3Label);
        panel.add(member3LabelValue);
        panel.add(member4Label);
        panel.add(member4LabelValue);
        panel.add(leaderMailLabel);
        panel.add(leaderMailLabelValue);
        panel.add(alternateMailLabel);
        panel.add(alternateMailLabelValue);
        panel.add(contactNoLabel);
        panel.add(contactNoLabelValue);
        panel.add(alternateContactLabel);
        panel.add(alternateContactLabelValue);
        panel.add(projectIdea1Label);
        panel.add(projectIdea1LabelValue);
        panel.add(projectIdea2Label);
        panel.add(projectIdea2LabelValue);
        panel.add(projectIdea3Label);
        panel.add(projectIdea3LabelValue);

        // Retrieve data from the database and populate labels
        retrieveProfileData();

        // Create "Edit" and "OK" buttons
        JButton editButton = new JButton("Edit");
        JButton okButton = new JButton("OK");
        JButton submitProjectButton = new JButton("Submit Links");

        // Add action listeners for buttons
        editButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Redirect to StudentSignUpFrame with the username
                dispose();  // Close the current window
                new StudentSignUpFrame(username);
            }
        });

        submitProjectButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Redirect to StudentSubmitProjectLinks with the username
                dispose();  // Close the current window
                new StudentSubmitProjectLinks(username);
            }
        });

        okButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Close the profile window (you can redirect to the home page here)
                dispose();  // Close the current window
                StudentHomepage.createAndShowGUI(username);
            }
        });

        // Add buttons to the panel
        panel.add(submitProjectButton);
        panel.add(editButton);
        panel.add(okButton);

        // Make the frame visible
        setVisible(true);
    }

    private void retrieveProfileData() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            // Establish database connection
            conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/jdbc_recruiter_project", "root", "localhost");

            // Prepare the SQL query
            String query = "SELECT * FROM student_information WHERE s_username = ?";
            pstmt = conn.prepareStatement(query);
            pstmt.setString(1, username);

            // Execute the query
            rs = pstmt.executeQuery();

            // Populate labels with data from the database
            if (rs.next()) {
                studentNameLabelValue.setText(rs.getString("student_name"));
                member2LabelValue.setText(rs.getString("member_2"));
                member3LabelValue.setText(rs.getString("member_3"));
                member4LabelValue.setText(rs.getString("member_4"));
                leaderMailLabelValue.setText(rs.getString("leader_mail"));
                alternateMailLabelValue.setText(rs.getString("alternate_mail"));
                contactNoLabelValue.setText(rs.getString("contac_no"));
                alternateContactLabelValue.setText(rs.getString("alternate_contact"));

                // Check if project ideas are null
                String projectIdea1 = rs.getString("project_idea_1");
                String projectIdea2 = rs.getString("project_idea_2");
                String projectIdea3 = rs.getString("project_idea_3");

                if (projectIdea1 == null || projectIdea1.isEmpty()) {
                    projectIdea1LabelValue.setText("<html><a href=''>Select Project 1</a></html>");
                    projectIdea1LabelValue.setCursor(new Cursor(Cursor.HAND_CURSOR));
                    projectIdea1LabelValue.addMouseListener(new MouseAdapter() {
                        public void mouseClicked(MouseEvent e) {
                            // Redirect to StudentSeeProjects to select project idea 1
                            dispose();  // Close the current window
                            new StudentSeeProjects(username);
                        }
                    });
                } else {
                    projectIdea1LabelValue.setText(projectIdea1);
                }

                if (projectIdea2 == null || projectIdea2.isEmpty()) {
                    projectIdea2LabelValue.setText("<html><a href=''>Select Project 2</a></html>");
                    projectIdea2LabelValue.setCursor(new Cursor(Cursor.HAND_CURSOR));
                    projectIdea2LabelValue.addMouseListener(new MouseAdapter() {
                        public void mouseClicked(MouseEvent e) {
                            // Redirect to StudentSeeProjects to select project idea 2
                            dispose();  // Close the current window
                            new StudentSeeProjects(username);
                        }
                    });
                } else {
                    projectIdea2LabelValue.setText(projectIdea2);
                }

                if (projectIdea3 == null || projectIdea3.isEmpty()) {
                    projectIdea3LabelValue.setText("<html><a href=''>Select Project 3</a></html>");
                    projectIdea3LabelValue.setCursor(new Cursor(Cursor.HAND_CURSOR));
                    projectIdea3LabelValue.addMouseListener(new MouseAdapter() {
                        public void mouseClicked(MouseEvent e) {
                            // Redirect to StudentSeeProjects to select project idea 3
                            dispose();  // Close the current window
                            new StudentSeeProjects(username);
                        }
                    });
                } else {
                    projectIdea3LabelValue.setText(projectIdea3);
                }
            } else {
                JOptionPane.showMessageDialog(this, "No profile data found for the user.");
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error retrieving profile data: " + ex.getMessage());
        } finally {
            // Close resources
            try {
                if (rs != null) rs.close();
                if (pstmt != null) pstmt.close();
                if (conn != null) conn.close();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
    }

}