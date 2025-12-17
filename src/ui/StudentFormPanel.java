package ui;

import javax.swing.*;
import java.awt.*;

public class StudentFormPanel extends JPanel {
  private JTextField nameField;
  private JTextField emailField;
  private JTextField courseField;
  private JButton addButton;
  private JButton saveButton;
  private JButton clearButton;

  public StudentFormPanel() {
    initComponents();
    layoutComponents();
    styleComponents();
  }

  private void initComponents() {
    nameField = new JTextField(25);
    emailField = new JTextField(25);
    courseField = new JTextField(25);

    addButton = createStyledButton("Add", new Color(0, 120, 215));
    saveButton = createStyledButton("Save", new Color(40, 167, 69));
    clearButton = createStyledButton("Clear", new Color(108, 117, 125));
  }

  private void layoutComponents() {
    setLayout(new GridBagLayout());
    setBorder(BorderFactory.createTitledBorder(
        BorderFactory.createLineBorder(new Color(0, 120, 215), 2),
        "Student Registration"));

    GridBagConstraints gbc = new GridBagConstraints();
    gbc.fill = GridBagConstraints.HORIZONTAL;
    gbc.insets = new Insets(5, 10, 5, 10);

    // Name
    gbc.gridx = 0;
    gbc.gridy = 0;
    gbc.weightx = 0.1;
    add(new JLabel("Name:"), gbc);

    gbc.gridx = 1;
    gbc.gridy = 0;
    gbc.weightx = 0.9;
    add(nameField, gbc);

    // Email
    gbc.gridx = 0;
    gbc.gridy = 1;
    add(new JLabel("Email:"), gbc);

    gbc.gridx = 1;
    gbc.gridy = 1;
    add(emailField, gbc);

    // Course
    gbc.gridx = 0;
    gbc.gridy = 2;
    add(new JLabel("Course:"), gbc);

    gbc.gridx = 1;
    gbc.gridy = 2;
    add(courseField, gbc);

    // Buttons Panel
    JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
    buttonPanel.add(addButton);
    buttonPanel.add(saveButton);
    buttonPanel.add(clearButton);

    gbc.gridx = 0;
    gbc.gridy = 3;
    gbc.gridwidth = 2;
    add(buttonPanel, gbc);
  }

  private void styleComponents() {
    // Font for labels
    Font labelFont = new Font("Arial", Font.BOLD, 12);
    Component[] components = getComponents();
    for (Component comp : components) {
      if (comp instanceof JLabel) {
        ((JLabel) comp).setFont(labelFont);
      }
    }

    // Font for text fields
    Font fieldFont = new Font("Arial", Font.PLAIN, 14);
    nameField.setFont(fieldFont);
    emailField.setFont(fieldFont);
    courseField.setFont(fieldFont);
  }

  private JButton createStyledButton(String text, Color bgColor) {
    JButton button = new JButton(text);
    button.setBackground(bgColor);
    button.setForeground(Color.WHITE);
    button.setFont(new Font("Arial", Font.BOLD, 12));
    button.setFocusPainted(false);
    button.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(bgColor.darker(), 1),
        BorderFactory.createEmptyBorder(8, 20, 8, 20)));
    button.setCursor(new Cursor(Cursor.HAND_CURSOR));

    // Hover effect
    button.addMouseListener(new java.awt.event.MouseAdapter() {
      public void mouseEntered(java.awt.event.MouseEvent evt) {
        button.setBackground(bgColor.brighter());
      }

      public void mouseExited(java.awt.event.MouseEvent evt) {
        button.setBackground(bgColor);
      }
    });

    return button;
  }

  // Getter methods for form data
  public String getStudentName() {
    return nameField.getText();
  }

  public String getStudentEmail() {
    return emailField.getText();
  }

  public String getStudentCourse() {
    return courseField.getText();
  }

  // Setter methods for form data
  public void setStudentName(String name) {
    nameField.setText(name);
  }

  public void setStudentEmail(String email) {
    emailField.setText(email);
  }

  public void setStudentCourse(String course) {
    courseField.setText(course);
  }

  // Clear form
  public void clearForm() {
    nameField.setText("");
    emailField.setText("");
    courseField.setText("");
  }

  // Getter methods for buttons
  public JButton getAddButton() {
    return addButton;
  }

  public JButton getSaveButton() {
    return saveButton;
  }

  public JButton getClearButton() {
    return clearButton;
  }
}