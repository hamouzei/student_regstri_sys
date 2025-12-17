import javax.swing.*;

import ui.DatabaseManager;
import ui.MainFrame;

public class MainApp {
  public static void main(String[] args) {
    // Set look and feel to system default
    try {
      UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
    } catch (Exception e) {
      e.printStackTrace();
    }

    // Run the application
    SwingUtilities.invokeLater(() -> {
      DatabaseManager dbManager = new DatabaseManager();
      if (dbManager.connect()) {
        new MainFrame(dbManager);
      } else {
        JOptionPane.showMessageDialog(null,
            "Failed to connect to database!\n" +
                "Make sure XAMPP MySQL is running on port 3306.",
            "Database Connection Error",
            JOptionPane.ERROR_MESSAGE);
        System.exit(1);
      }
    });
  }
}