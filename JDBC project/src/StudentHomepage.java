import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class StudentHomepage {

    public static void createAndShowGUI(String username) {
        // Create the frame
        JFrame frame = new JFrame("Student Home Page");
        frame.setSize(600, 500);  // Increased size for better UI
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);  // Center the window on screen

        // Create the panel with peach color background
        JPanel panel = new JPanel();
        panel.setBackground(new Color(255, 218, 185));  // Peach color background
        panel.setLayout(new GridBagLayout());  // Using GridBagLayout for easy button alignment

        // Create buttons with specified colors
        JButton fillDetailsButton = new JButton("Fill Details");
        fillDetailsButton.setBackground(new Color(138, 43, 226));  // Purple button
        fillDetailsButton.setForeground(Color.BLACK);  // White text

        JButton chooseProjectButton = new JButton("Choose Project");
        chooseProjectButton.setBackground(new Color(255, 182, 193));  // Pink button
        chooseProjectButton.setForeground(Color.BLACK);  // Black text

        JButton viewProfileButton = new JButton("View Project");
        viewProfileButton.setBackground(new Color(144, 238, 144));  // Light green button
        viewProfileButton.setForeground(Color.BLACK);  // Black text

        // Set button sizes
        Dimension buttonSize = new Dimension(200, 50);
        fillDetailsButton.setPreferredSize(buttonSize);
        chooseProjectButton.setPreferredSize(buttonSize);
        viewProfileButton.setPreferredSize(buttonSize);

        // Add action listeners to buttons
        fillDetailsButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Open the StudentSignUpFrame, passing the logged-in username
                SwingUtilities.invokeLater(() -> {
                    new StudentSignUpFrame(username);  // Pass username to signup frame
                });
            }
        });

        chooseProjectButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new StudentSeeProjects(username);  // Open project selection frame
            }
        });

        viewProfileButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new StudentViewProfile(username);  // Open view profile frame
            }
        });

        // Use GridBagConstraints to position the buttons centrally with padding
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(20, 20, 20, 20);  // Padding around buttons
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(fillDetailsButton, gbc);

        gbc.gridy++;
        panel.add(chooseProjectButton, gbc);

        gbc.gridy++;
        panel.add(viewProfileButton, gbc);

        // Add panel to frame
        frame.add(panel);

        // Make frame visible
        frame.setVisible(true);
    }

    public static void main(String[] args) {
        // Dummy username for testing
        String username = "student1";
        SwingUtilities.invokeLater(() -> createAndShowGUI(username));
    }
}