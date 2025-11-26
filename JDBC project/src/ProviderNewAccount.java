import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.UUID;

public class ProviderNewAccount extends JFrame implements ActionListener {

    // Declare Swing components
    private JTextField usernameField;
    private JPasswordField passwordField, confirmPasswordField;
    private JButton createAccountButton;

    public ProviderNewAccount() {
        // Set up the JFrame
        setTitle("Create Account");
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
        return UUID.randomUUID().toString().replace("-", ""); // Remove dashes for a compact key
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
                    String checkQuery = "SELECT COUNT(*) FROM provider_user_login WHERE provider_username = ?";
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
                        
                        String query = "INSERT INTO provider_user_login (provider_username, provider_password, p_passkey) VALUES (?, ?, ?)";
                        PreparedStatement pstmt = conn.prepareStatement(query);

                        // Set the parameters
                        pstmt.setString(1, username);
                        pstmt.setString(2, password);
                        pstmt.setString(3, passkey);  // Store the generated passkey

                        // Execute the insert
                        int rowsAffected = pstmt.executeUpdate();

                        if (rowsAffected > 0) {
                            JOptionPane.showMessageDialog(this, "Account created successfully!");
                            // JOptionPane.showMessageDialog(this, "Following is your passkey which is mandatory to submit your project idea or to contact with any recruiter. Make sure to save this in your documents or take a screenshot:\n" + passkey);
                            
                            // Close the current window
                            this.dispose();
                            new Main();  // Navigate to the next screen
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
        new ProviderNewAccount();
    }
}