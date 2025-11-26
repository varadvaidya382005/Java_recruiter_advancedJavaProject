import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Create the frame
        JFrame frame = new JFrame("SHARE, LEARN, AND EXPLORE");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(400, 300);
        
        // Create the tabbed pane
        JTabbedPane tabbedPane = new JTabbedPane();

        // Add the tabs (Make sure the panels are defined in separate classes)
        tabbedPane.addTab("Student Login", new StudentLoginPanel());
        tabbedPane.addTab("Provider Login", new ProviderLoginPanel());
        
        // Add the tabbed pane to the frame
        frame.add(tabbedPane);

        // Set the frame to visible
        frame.setVisible(true);
    }
}