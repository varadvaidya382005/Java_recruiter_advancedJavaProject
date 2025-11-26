import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class ProviderHomePage {

    public ProviderHomePage(String username) {
        // Create the frame
        JFrame frame = new JFrame("Provider Home Page");
        frame.setSize(600, 500);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Set the window to open at the center of the screen
        frame.setLocationRelativeTo(null);

        // Create the panel with sky blue background
        JPanel panel = new JPanel();
        panel.setBackground(new Color(135, 206, 250)); // Sky blue color
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS)); // Use BoxLayout for vertical alignment

        // Create buttons with the desired colors
        JButton fillDetailsButton = new JButton("Fill Details");
        fillDetailsButton.setBackground(Color.YELLOW); // Yellow background
        fillDetailsButton.setOpaque(true); // Ensure the color is applied
        fillDetailsButton.setBorderPainted(false); // Remove the border to focus on the color
        fillDetailsButton.setForeground(Color.BLACK);  // Black text

        JButton seeProfileButton = new JButton("See Your Profile");
        seeProfileButton.setBackground(new Color(138, 43, 226)); // Purple background
        seeProfileButton.setOpaque(true); // Ensure the color is applied
        seeProfileButton.setBorderPainted(false); // Remove the border
        seeProfileButton.setForeground(Color.WHITE);   // White text

        JButton seeStudentsButton = new JButton("See Who Enrolled");
        seeStudentsButton.setBackground(Color.PINK);   // Pink background
        seeStudentsButton.setOpaque(true); // Ensure the color is applied
        seeStudentsButton.setBorderPainted(false); // Remove the border
        seeStudentsButton.setForeground(Color.BLACK);  // Black text

        // Set button sizes
        Dimension buttonSize = new Dimension(200, 100);
        fillDetailsButton.setMaximumSize(buttonSize); // Ensure consistent sizing
        seeProfileButton.setMaximumSize(buttonSize);
        seeStudentsButton.setMaximumSize(buttonSize);

        // Add action listeners to buttons
        fillDetailsButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    new ProviderSignUpFrame(username);
                } catch (Exception e1) {
                    e1.printStackTrace();
                }
            }
        });

        seeProfileButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new ProviderSeeData(username);
            }
        });

        seeStudentsButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new ProviderSeeWhoEnrolled(username);
            }
        });

        // Add padding and alignment for the buttons
        panel.add(Box.createVerticalStrut(50)); // Add space above the first button
        panel.add(fillDetailsButton);
        panel.add(Box.createVerticalStrut(20)); // Space between buttons
        panel.add(seeProfileButton);
        panel.add(Box.createVerticalStrut(20)); // Space between buttons
        panel.add(seeStudentsButton);
        panel.add(Box.createVerticalGlue()); // Add space at the bottom

        // Add panel to frame
        frame.add(panel);

        // Repaint the panel to apply changes
        panel.repaint();

        // Make frame visible
        frame.setVisible(true);
    }

}