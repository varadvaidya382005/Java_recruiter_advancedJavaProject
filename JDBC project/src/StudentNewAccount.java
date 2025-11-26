import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.concurrent.ThreadLocalRandom;
public class StudentNewAccount extends JFrame implements ActionListener {

    // Declare Swing components
    private JTextField usernameField;
    private JPasswordField passwordField, confirmPasswordField;
    private JButton createAccountButton;

    public StudentNewAccount() {
        // Set up the JFrame
        setTitle("Student Create Account");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new GridLayout(4, 2));

        // Initialize components
        usernameField = new JTextField();
        passwordField = new JPasswordField();
        confirmPasswordField = new JPasswordField();
        createAccountButton = new JButton("Create Account");
        createAccountButton.addActionListener(this);

        // Add components to JFrame
        add(new JLabel("Username: "));
        add(usernameField);
        add(new JLabel("Password: "));
        add(passwordField);
        add(new JLabel("Confirm Password: "));
        add(confirmPasswordField);
        add(new JLabel());
        add(createAccountButton);

        // Display the JFrame
        setVisible(true);
    }

    public static String generatePasskey() {
        // Generate a random UUID
        
        int randomNum = ThreadLocalRandom.current().nextInt(100000, 1000000);
        return String.valueOf(randomNum);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        
        if (e.getSource() == createAccountButton) {
            String username = usernameField.getText();
            String password = new String(passwordField.getPassword());
            String confirmPassword = new String(confirmPasswordField.getPassword());

            if (password.equals(confirmPassword)) {
                // Check if the username already exists
                try {
                    // Establish a database connection
                    Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/jdbc_recruiter_project", "root", "localhost");

                    // Check if the username already exists in the database
                    String checkQuery = "SELECT COUNT(*) FROM student_user_login WHERE s_username = ?";
                    PreparedStatement checkStmt = conn.prepareStatement(checkQuery);
                    checkStmt.setString(1, username);

                    ResultSet rs = checkStmt.executeQuery();
                    rs.next();
                    int userCount = rs.getInt(1);  // Retrieve the count

                    if (userCount > 0) {
                        // Username already exists
                        JOptionPane.showMessageDialog(this, "Username already exists. Please choose a different username.");
                    } else {
                        // Proceed with account creation
                        String passkey = generatePasskey();
                        String query = "INSERT INTO student_user_login (s_username, s_password, user_passkey) VALUES (?, ?, ?)";
                        PreparedStatement pstmt = conn.prepareStatement(query);

                        // Set the parameters
                        pstmt.setString(1, username);
                        pstmt.setString(2, password);
                        pstmt.setString(3, passkey); // Add passkey to the database

                        // Execute the insert
                        int rowsAffected = pstmt.executeUpdate();

                        if (rowsAffected > 0) {
                            JOptionPane.showMessageDialog(this, "Account created successfully!");
                            // JOptionPane.showMessageDialog(this, "Following is your passkey which is mandatory to submit your project idea or to contact with any recruiter. Make sure to save this in your documents or take a screenshot:\n" + passkey);

                            // Close the current window
                            this.dispose();

                            // Open the new page (e.g., StudentLoginPanel)
                            JFrame loginFrame = new JFrame("Student Login");
                            loginFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                            loginFrame.setSize(400, 300);
                            loginFrame.add(new StudentLoginPanel());
                            loginFrame.setVisible(true);
                        } else {
                            JOptionPane.showMessageDialog(this, "Account creation failed!");
                        }

                        // Close the prepared statements and connection
                        pstmt.close();
                    }

                    // Close the result set, check statement, and connection
                    rs.close();
                    checkStmt.close();
                    conn.close();

                } catch (SQLException ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
                }
            } else {
                JOptionPane.showMessageDialog(this, "Passwords do not match!");
            }
        }
    }

    public static void main(String[] args) {
        new StudentNewAccount();
    }
}