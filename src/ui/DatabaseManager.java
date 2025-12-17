package ui;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DatabaseManager {
  private Connection connection;
  private static final String DATABASE_NAME = "Student";
  private static final String TABLE_NAME = "studentinfo";

  public boolean connect() {
    try {
      // Load MySQL driver
      Class.forName("com.mysql.cj.jdbc.Driver");

      // Connect to XAMPP MySQL
      String url = "jdbc:mysql://localhost:3306/" + DATABASE_NAME +
          "?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
      String user = "root";
      String password = "";

      connection = DriverManager.getConnection(url, user, password);
      System.out.println("✅ Connected to MySQL database: " + DATABASE_NAME);

      // Verify table exists
      verifyTable();
      return true;

    } catch (ClassNotFoundException e) {
      System.err.println("❌ MySQL Driver not found!");
      e.printStackTrace();
      return false;
    } catch (SQLException e) {
      System.err.println("❌ Database connection failed!");

      // Try to create database if it doesn't exist
      try {
        createDatabaseAndTable();
        return true;
      } catch (SQLException ex) {
        ex.printStackTrace();
        return false;
      }
    }
  }

  private void createDatabaseAndTable() throws SQLException {
    // First connect without database
    String url = "jdbc:mysql://localhost:3306/?useSSL=false&serverTimezone=UTC";
    connection = DriverManager.getConnection(url, "root", "");

    Statement stmt = connection.createStatement();

    // Create database
    stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS " + DATABASE_NAME);
    stmt.executeUpdate("USE " + DATABASE_NAME);

    // Create table
    String createTableSQL = String.format("""
        CREATE TABLE IF NOT EXISTS %s (
            id INT PRIMARY KEY AUTO_INCREMENT,
            name VARCHAR(100) NOT NULL,
            email VARCHAR(100) UNIQUE NOT NULL,
            course VARCHAR(100) NOT NULL
        )
        """, TABLE_NAME);
    stmt.executeUpdate(createTableSQL);

    System.out.println("✅ Created database '" + DATABASE_NAME + "' and table '" + TABLE_NAME + "'");
    stmt.close();
  }

  private void verifyTable() throws SQLException {
    DatabaseMetaData meta = connection.getMetaData();
    ResultSet tables = meta.getTables(null, null, TABLE_NAME, null);

    if (!tables.next()) {
      // Table doesn't exist, create it
      Statement stmt = connection.createStatement();
      String createTableSQL = String.format("""
          CREATE TABLE %s (
              id INT PRIMARY KEY AUTO_INCREMENT,
              name VARCHAR(100) NOT NULL,
              email VARCHAR(100) UNIQUE NOT NULL,
              course VARCHAR(100) NOT NULL
          )
          """, TABLE_NAME);
      stmt.executeUpdate(createTableSQL);
      stmt.close();
      System.out.println("✅ Created table '" + TABLE_NAME + "'");
    } else {
      System.out.println("✅ Table '" + TABLE_NAME + "' exists");
    }
    tables.close();
  }

  // CRUD Operations

  public boolean addStudent(Student student) throws SQLException {
    String sql = String.format("INSERT INTO %s (name, email, course) VALUES (?, ?, ?)", TABLE_NAME);
    try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
      pstmt.setString(1, student.getName());
      pstmt.setString(2, student.getEmail());
      pstmt.setString(3, student.getCourse());

      int rowsAffected = pstmt.executeUpdate();
      return rowsAffected > 0;
    }
  }

  public List<Student> getAllStudents() throws SQLException {
    List<Student> students = new ArrayList<>();
    String sql = String.format("SELECT id, name, email, course FROM %s ORDER BY id DESC", TABLE_NAME);

    try (Statement stmt = connection.createStatement();
        ResultSet rs = stmt.executeQuery(sql)) {

      while (rs.next()) {
        Student student = new Student(
            rs.getInt("id"),
            rs.getString("name"),
            rs.getString("email"),
            rs.getString("course"),
            null // Your table doesn't have created_at column
        );
        students.add(student);
      }
    }
    return students;
  }

  public boolean updateStudent(Student student) throws SQLException {
    String sql = String.format("UPDATE %s SET name = ?, email = ?, course = ? WHERE id = ?", TABLE_NAME);
    try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
      pstmt.setString(1, student.getName());
      pstmt.setString(2, student.getEmail());
      pstmt.setString(3, student.getCourse());
      pstmt.setInt(4, student.getId());

      int rowsAffected = pstmt.executeUpdate();
      return rowsAffected > 0;
    }
  }

  public boolean deleteStudent(int studentId) throws SQLException {
    String sql = String.format("DELETE FROM %s WHERE id = ?", TABLE_NAME);
    try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
      pstmt.setInt(1, studentId);

      int rowsAffected = pstmt.executeUpdate();
      return rowsAffected > 0;
    }
  }

  public Student getStudentById(int studentId) throws SQLException {
    String sql = String.format("SELECT id, name, email, course FROM %s WHERE id = ?", TABLE_NAME);
    try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
      pstmt.setInt(1, studentId);
      ResultSet rs = pstmt.executeQuery();

      if (rs.next()) {
        return new Student(
            rs.getInt("id"),
            rs.getString("name"),
            rs.getString("email"),
            rs.getString("course"),
            null);
      }
    }
    return null;
  }

  public int getStudentCount() throws SQLException {
    String sql = String.format("SELECT COUNT(*) as count FROM %s", TABLE_NAME);
    try (Statement stmt = connection.createStatement();
        ResultSet rs = stmt.executeQuery(sql)) {

      if (rs.next()) {
        return rs.getInt("count");
      }
    }
    return 0;
  }

  public void close() {
    try {
      if (connection != null && !connection.isClosed()) {
        connection.close();
        System.out.println("Database connection closed.");
      }
    } catch (SQLException e) {
      e.printStackTrace();
    }
  }
}