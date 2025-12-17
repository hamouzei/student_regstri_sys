
import java.sql.*;

public class TestConnection {
  public static void main(String[] args) {
    // XAMPP default configuration
    String url = "jdbc:mysql://localhost:3306/";
    String user = "root";
    String password = ""; // Empty password for XAMPP

    System.out.println("=== Testing XAMPP MySQL Connection ===\n");

    try {
      // 1. Load MySQL driver
      Class.forName("com.mysql.cj.jdbc.Driver");
      System.out.println("✅ MySQL Driver loaded successfully");

      // 2. Try to connect
      System.out.println("Attempting to connect to MySQL...");
      try (Connection conn = DriverManager.getConnection(url, user, password)) {
        System.out.println("✅ SUCCESS! Connected to XAMPP MySQL");
        System.out.println("   PID: 15976");
        System.out.println("   Port: 3306");
        System.out.println("   Username: root");
        System.out.println("   Password: [empty]");

        // 3. Create a statement
        Statement stmt = conn.createStatement();

        // 4. Show all databases
        System.out.println("\n📂 List of databases in your XAMPP:");
        ResultSet rs = stmt.executeQuery("SHOW DATABASES");

        int count = 0;
        while (rs.next()) {
          System.out.println("   " + (++count) + ". " + rs.getString(1));
        }

        System.out.println("\nTotal databases found: " + count);

        // 5. Check MySQL version
        rs = stmt.executeQuery("SELECT VERSION()");
        if (rs.next()) {
          System.out.println("\n🔧 MySQL Version: " + rs.getString(1));
        }

        rs.close();
        stmt.close();

      } catch (SQLException e) {
        System.out.println("❌ Connection failed!");
        System.out.println("Error: " + e.getMessage());
        System.out.println("SQL State: " + e.getSQLState());
        System.out.println("Error Code: " + e.getErrorCode());
      }

    } catch (ClassNotFoundException e) {
      System.out.println("❌ MySQL JDBC Driver not found!");
      System.out.println("Download: https://dev.mysql.com/downloads/connector/j/");
      System.out.println("Place the JAR file in a 'lib' folder in your project");
    }

    System.out.println("\n=== Test Complete ===");
  }
}