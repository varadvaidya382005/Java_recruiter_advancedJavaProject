import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ProviderLoginPanel extends JPanel {
    private JTextField usernameField;
    private JPasswordField passwordField;

    public ProviderLoginPanel() {
        setLayout(null);

        // Login components
        JLabel userLabel = new JLabel("Username:");
        userLabel.setBounds(10, 20, 80, 25);
        add(userLabel);

        usernameField = new JTextField(20);
        usernameField.setBounds(100, 20, 165, 25);
        add(usernameField);

        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setBounds(10, 50, 80, 25);
        add(passwordLabel);

        passwordField = new JPasswordField(20);
        passwordField.setBounds(100, 50, 165, 25);
        add(passwordField);

        JButton loginButton = new JButton("Login");
        loginButton.setBounds(10, 80, 80, 25);
        add(loginButton);

        JButton signUpButton = new JButton("Sign Up");
        signUpButton.setBounds(100, 80, 80, 25);
        add(signUpButton);

        // Add action listener for login button
        signUpButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    new ProviderNewAccount();  // Assuming StudentNewAccount handles the sign-up process
                 
                } catch (Exception ex) {
                    // Catch any unexpected exceptions during sign-up
                    JOptionPane.showMessageDialog(null, "An error occurred: " + ex.getMessage());
                    ex.printStackTrace();
                }
            }
            
        });

        // Add action listener for sign-up button
        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String username = usernameField.getText();
                String password = new String(passwordField.getPassword());
                try {
                    
                    if (authenticateStudent(username, password)) {
                        JOptionPane.showMessageDialog(null, "Login Successful!");
                        new ProviderHomePage(username);
                        // SwingUtilities.getWindowAncestor(StudentLoginPanel.this).dispose();  // Close the login window
                        
                    } else {
                        JOptionPane.showMessageDialog(null, "Invalid username or password.");
                    }
                } catch (Exception ex) {
                    // Catch any unexpected exceptions and display an error message
                    JOptionPane.showMessageDialog(null, "An error occurred: " + ex.getMessage());
                    ex.printStackTrace();
                }
            }
        });
    }

    private boolean authenticateStudent(String username, String password) {
        Connection conn = DBConnection.getConnection();
        String query = "SELECT * FROM provider_user_login WHERE provider_username = ? AND provider_password = ?";
        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setString(1, username);
            stmt.setString(2, password);
            ResultSet rs = stmt.executeQuery();
            return rs.next();  // Returns true if a matching record is found
        } catch (SQLException e) {
            // Catch SQL-related exceptions and log them
            JOptionPane.showMessageDialog(null, "Database error: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
} 
