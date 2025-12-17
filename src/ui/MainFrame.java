package ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.SQLException;
import java.util.List;

public class MainFrame extends JFrame {
  private StudentFormPanel formPanel;
  private StudentTablePanel tablePanel;
  private DatabaseManager dbManager;
  private int currentStudentId = -1;

  public MainFrame(DatabaseManager dbManager) {
    this.dbManager = dbManager;
    initComponents();
    setupUI();
    setupListeners();
    loadStudents();
    updateStatusBar();
    setVisible(true);
  }

  private void initComponents() {
    setTitle("Student Registration System");
    setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
    setSize(900, 600);
    setLocationRelativeTo(null);

    // Create panels
    formPanel = new StudentFormPanel();
    tablePanel = new StudentTablePanel();
  }

  private void setupUI() {
    // Main panel with BorderLayout
    JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
    mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
    mainPanel.setBackground(new Color(245, 245, 245));

    // Add title panel
    mainPanel.add(createTitlePanel(), BorderLayout.NORTH);

    // Add form and table panels
    JPanel contentPanel = new JPanel(new GridLayout(2, 1, 10, 10));
    contentPanel.add(formPanel);
    contentPanel.add(tablePanel);

    mainPanel.add(contentPanel, BorderLayout.CENTER);

    // Add status bar
    mainPanel.add(createStatusBar(), BorderLayout.SOUTH);

    add(mainPanel);
  }

  private void setupListeners() {
    // Form panel button listeners
    formPanel.getAddButton().addActionListener(e -> addStudent());
    formPanel.getSaveButton().addActionListener(e -> saveStudent());
    formPanel.getClearButton().addActionListener(e -> clearForm());

    // Table panel button listeners
    tablePanel.getViewButton().addActionListener(e -> loadStudents());
    tablePanel.getEditButton().addActionListener(e -> editStudent());
    tablePanel.getDeleteButton().addActionListener(e -> deleteStudent());

    // Table selection listener
    tablePanel.getStudentTable().getSelectionModel().addListSelectionListener(e -> {
      if (!e.getValueIsAdjusting()) {
        String[] selectedData = tablePanel.getSelectedStudentData();
        if (selectedData != null && selectedData.length >= 4) {
          currentStudentId = Integer.parseInt(selectedData[0]);
          formPanel.setStudentName(selectedData[1]);
          formPanel.setStudentEmail(selectedData[2]);
          formPanel.setStudentCourse(selectedData[3]);
        }
      }
    });

    // Window close listener
    addWindowListener(new WindowAdapter() {
      @Override
      public void windowClosing(WindowEvent e) {
        closeApplication();
      }
    });
  }

  private JPanel createTitlePanel() {
    JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
    titlePanel.setBackground(new Color(245, 245, 245));

    JLabel titleLabel = new JLabel("STUDENT REGISTRATION SYSTEM");
    titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
    titleLabel.setForeground(new Color(0, 90, 180));

    titlePanel.add(titleLabel);
    return titlePanel;
  }

  private JPanel createStatusBar() {
    JPanel statusPanel = new JPanel(new BorderLayout());
    statusPanel.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createMatteBorder(1, 0, 0, 0, Color.LIGHT_GRAY),
        BorderFactory.createEmptyBorder(5, 10, 5, 10)));
    statusPanel.setBackground(new Color(240, 240, 240));

    JLabel statusLabel = new JLabel(" Connected to MySQL Database 'Student'");
    statusLabel.setFont(new Font("Arial", Font.PLAIN, 12));
    statusLabel.setForeground(new Color(0, 90, 180));

    JLabel infoLabel = new JLabel("Total Students: 0");
    infoLabel.setFont(new Font("Arial", Font.PLAIN, 12));
    infoLabel.setForeground(new Color(0, 90, 180));
    infoLabel.setHorizontalAlignment(SwingConstants.RIGHT);
    infoLabel.setName("studentCountLabel"); // For easy reference

    statusPanel.add(statusLabel, BorderLayout.WEST);
    statusPanel.add(infoLabel, BorderLayout.EAST);

    return statusPanel;
  }

  private void updateStatusBar() {
    try {
      int count = dbManager.getStudentCount();
      Component[] components = getContentPane().getComponents();
      for (Component comp : components) {
        if (comp instanceof JPanel) {
          Component[] subComps = ((JPanel) comp).getComponents();
          for (Component subComp : subComps) {
            if (subComp instanceof JLabel && "studentCountLabel".equals(subComp.getName())) {
              ((JLabel) subComp).setText("Total Students: " + count);
              return;
            }
          }
        }
      }
    } catch (SQLException e) {
      System.err.println("Error getting student count: " + e.getMessage());
    }
  }

  // Database Operations

  private void addStudent() {
    String name = formPanel.getStudentName().trim();
    String email = formPanel.getStudentEmail().trim();
    String course = formPanel.getStudentCourse().trim();

    // Validation
    if (name.isEmpty() || email.isEmpty() || course.isEmpty()) {
      JOptionPane.showMessageDialog(this,
          "Please fill in all fields!",
          "Validation Error",
          JOptionPane.WARNING_MESSAGE);
      return;
    }

    if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
      JOptionPane.showMessageDialog(this,
          "Please enter a valid email address!",
          "Validation Error",
          JOptionPane.WARNING_MESSAGE);
      return;
    }

    Student student = new Student(name, email, course);

    try {
      if (dbManager.addStudent(student)) {
        JOptionPane.showMessageDialog(this,
            "Student added successfully!",
            "Success",
            JOptionPane.INFORMATION_MESSAGE);
        clearForm();
        loadStudents();
        updateStatusBar();
      } else {
        JOptionPane.showMessageDialog(this,
            "Failed to add student.",
            "Error",
            JOptionPane.ERROR_MESSAGE);
      }
    } catch (SQLException e) {
      String errorMsg = e.getMessage();
      if (errorMsg.contains("Duplicate entry")) {
        JOptionPane.showMessageDialog(this,
            "Email already exists! Please use a different email.",
            "Duplicate Email",
            JOptionPane.WARNING_MESSAGE);
      } else {
        JOptionPane.showMessageDialog(this,
            "Database error: " + errorMsg,
            "Error",
            JOptionPane.ERROR_MESSAGE);
      }
    }
  }

  private void saveStudent() {
    if (currentStudentId == -1) {
      JOptionPane.showMessageDialog(this,
          "Please select a student to edit first.",
          "No Selection",
          JOptionPane.WARNING_MESSAGE);
      return;
    }

    String name = formPanel.getStudentName().trim();
    String email = formPanel.getStudentEmail().trim();
    String course = formPanel.getStudentCourse().trim();

    // Validation
    if (name.isEmpty() || email.isEmpty() || course.isEmpty()) {
      JOptionPane.showMessageDialog(this,
          "Please fill in all fields!",
          "Validation Error",
          JOptionPane.WARNING_MESSAGE);
      return;
    }

    if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
      JOptionPane.showMessageDialog(this,
          "Please enter a valid email address!",
          "Validation Error",
          JOptionPane.WARNING_MESSAGE);
      return;
    }

    try {
      Student student = dbManager.getStudentById(currentStudentId);
      if (student == null) {
        JOptionPane.showMessageDialog(this,
            "Student not found!",
            "Error",
            JOptionPane.ERROR_MESSAGE);
        return;
      }

      student.setName(name);
      student.setEmail(email);
      student.setCourse(course);

      if (dbManager.updateStudent(student)) {
        JOptionPane.showMessageDialog(this,
            "Student updated successfully!",
            "Success",
            JOptionPane.INFORMATION_MESSAGE);
        clearForm();
        loadStudents();
        updateStatusBar();
        currentStudentId = -1;
      } else {
        JOptionPane.showMessageDialog(this,
            "Failed to update student.",
            "Error",
            JOptionPane.ERROR_MESSAGE);
      }
    } catch (SQLException e) {
      String errorMsg = e.getMessage();
      if (errorMsg.contains("Duplicate entry")) {
        JOptionPane.showMessageDialog(this,
            "Email already exists! Please use a different email.",
            "Duplicate Email",
            JOptionPane.WARNING_MESSAGE);
      } else {
        JOptionPane.showMessageDialog(this,
            "Database error: " + errorMsg,
            "Error",
            JOptionPane.ERROR_MESSAGE);
      }
    }
  }

  private void clearForm() {
    formPanel.clearForm();
    tablePanel.getStudentTable().clearSelection();
    currentStudentId = -1;
  }

  private void loadStudents() {
    try {
      List<Student> students = dbManager.getAllStudents();

      // Convert to 2D array for table
      Object[][] data = new Object[students.size()][4];
      String[] columns = { "ID", "Name", "Email", "Course" };

      for (int i = 0; i < students.size(); i++) {
        Student student = students.get(i);
        data[i][0] = student.getId();
        data[i][1] = student.getName();
        data[i][2] = student.getEmail();
        data[i][3] = student.getCourse();
      }

      // Update table with non-editable model
      DefaultTableModel model = new DefaultTableModel(data, columns) {
        @Override
        public boolean isCellEditable(int row, int column) {
          return false; // Make all cells non-editable
        }
      };

      tablePanel.getStudentTable().setModel(model);

      // Reapply styling
      tablePanel.getStudentTable().setRowHeight(30);
      tablePanel.getStudentTable().getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
      tablePanel.getStudentTable().getTableHeader().setBackground(new Color(230, 240, 255));
      tablePanel.getStudentTable().getTableHeader().setForeground(new Color(0, 90, 180));

      System.out.println("Loaded " + students.size() + " students from database");

    } catch (SQLException e) {
      JOptionPane.showMessageDialog(this,
          "Failed to load students: " + e.getMessage(),
          "Database Error",
          JOptionPane.ERROR_MESSAGE);
    }
  }

  private void editStudent() {
    String[] selectedData = tablePanel.getSelectedStudentData();
    if (selectedData == null) {
      JOptionPane.showMessageDialog(this,
          "Please select a student to edit.",
          "No Selection",
          JOptionPane.WARNING_MESSAGE);
      return;
    }

    currentStudentId = Integer.parseInt(selectedData[0]);
    formPanel.setStudentName(selectedData[1]);
    formPanel.setStudentEmail(selectedData[2]);
    formPanel.setStudentCourse(selectedData[3]);

    JOptionPane.showMessageDialog(this,
        "Student loaded for editing. Make changes and click 'Save' button.",
        "Edit Mode",
        JOptionPane.INFORMATION_MESSAGE);
  }

  private void deleteStudent() {
    String[] selectedData = tablePanel.getSelectedStudentData();
    if (selectedData == null) {
      JOptionPane.showMessageDialog(this,
          "Please select a student to delete.",
          "No Selection",
          JOptionPane.WARNING_MESSAGE);
      return;
    }

    int studentId = Integer.parseInt(selectedData[0]);
    String studentName = selectedData[1];

    int confirm = JOptionPane.showConfirmDialog(this,
        "Are you sure you want to delete student: " + studentName + "?\n(ID: " + studentId + ")",
        "Confirm Delete",
        JOptionPane.YES_NO_OPTION,
        JOptionPane.WARNING_MESSAGE);

    if (confirm == JOptionPane.YES_OPTION) {
      try {
        if (dbManager.deleteStudent(studentId)) {
          JOptionPane.showMessageDialog(this,
              "Student deleted successfully!",
              "Success",
              JOptionPane.INFORMATION_MESSAGE);
          clearForm();
          loadStudents();
          updateStatusBar();
          currentStudentId = -1;
        } else {
          JOptionPane.showMessageDialog(this,
              "Failed to delete student.",
              "Error",
              JOptionPane.ERROR_MESSAGE);
        }
      } catch (SQLException e) {
        JOptionPane.showMessageDialog(this,
            "Database error: " + e.getMessage(),
            "Error",
            JOptionPane.ERROR_MESSAGE);
      }
    }
  }

  private void closeApplication() {
    int confirm = JOptionPane.showConfirmDialog(this,
        "Are you sure you want to exit?",
        "Confirm Exit",
        JOptionPane.YES_NO_OPTION,
        JOptionPane.QUESTION_MESSAGE);

    if (confirm == JOptionPane.YES_OPTION) {
      dbManager.close();
      System.exit(0);
    }
  }

  // Getter methods for panels (if needed externally)
  public StudentFormPanel getFormPanel() {
    return formPanel;
  }

  public StudentTablePanel getTablePanel() {
    return tablePanel;
  }
}