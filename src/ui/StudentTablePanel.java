package ui;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;

public class StudentTablePanel extends JPanel {
  private JTable studentTable;
  private JButton viewButton;
  private JButton editButton;
  private JButton deleteButton;

  public StudentTablePanel() {
    initComponents();
    layoutComponents();
    styleTable();
  }

  private void initComponents() {
    // Create table with sample data
    String[] columns = { "ID", "Name", "Email", "Course" };
    Object[][] data = {
        { "1", "John Doe", "john@example.com", "Computer Science" },
        { "2", "Jane Smith", "jane@example.com", "Engineering" },
        { "3", "Bob Johnson", "bob@example.com", "Business" }
    };

    studentTable = new JTable(data, columns);

    // Create buttons
    viewButton = createStyledButton("View", new Color(40, 167, 69));
    editButton = createStyledButton("Edit", new Color(255, 193, 7), Color.BLACK);
    deleteButton = createStyledButton("Delete", new Color(220, 53, 69));
  }

  private void layoutComponents() {
    setLayout(new BorderLayout(10, 10));
    setBorder(BorderFactory.createTitledBorder(
        BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1),
        "Registered Students"));

    // Table with scroll pane
    JScrollPane scrollPane = new JScrollPane(studentTable);
    scrollPane.setPreferredSize(new Dimension(800, 200));
    add(scrollPane, BorderLayout.CENTER);

    // Button panel at bottom
    JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
    buttonPanel.add(viewButton);
    buttonPanel.add(editButton);
    buttonPanel.add(deleteButton);

    add(buttonPanel, BorderLayout.SOUTH);
  }

  private void styleTable() {
    // Table styling
    studentTable.setFont(new Font("Arial", Font.PLAIN, 12));
    studentTable.setRowHeight(30);
    studentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    studentTable.setGridColor(new Color(240, 240, 240));

    // Header styling
    JTableHeader header = studentTable.getTableHeader();
    header.setFont(new Font("Arial", Font.BOLD, 13));
    header.setBackground(new Color(230, 240, 255));
    header.setForeground(new Color(0, 90, 180));

    // Center align ID column
    DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
    centerRenderer.setHorizontalAlignment(JLabel.CENTER);
    studentTable.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);

    // Alternate row colors
    studentTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
      @Override
      public Component getTableCellRendererComponent(JTable table, Object value,
          boolean isSelected, boolean hasFocus, int row, int column) {
        Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

        if (!isSelected) {
          if (row % 2 == 0) {
            c.setBackground(Color.WHITE);
          } else {
            c.setBackground(new Color(248, 248, 248));
          }
        }

        return c;
      }
    });
  }

  private JButton createStyledButton(String text, Color bgColor) {
    return createStyledButton(text, bgColor, Color.WHITE);
  }

  private JButton createStyledButton(String text, Color bgColor, Color textColor) {
    JButton button = new JButton(text);
    button.setBackground(bgColor);
    button.setForeground(textColor);
    button.setFont(new Font("Arial", Font.BOLD, 12));
    button.setFocusPainted(false);
    button.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(bgColor.darker(), 1),
        BorderFactory.createEmptyBorder(6, 15, 6, 15)));
    button.setCursor(new Cursor(Cursor.HAND_CURSOR));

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

  // Getter methods
  public JTable getStudentTable() {
    return studentTable;
  }

  public JButton getViewButton() {
    return viewButton;
  }

  public JButton getEditButton() {
    return editButton;
  }

  public JButton getDeleteButton() {
    return deleteButton;
  }

  // Get selected student data
  public String[] getSelectedStudentData() {
    int selectedRow = studentTable.getSelectedRow();
    if (selectedRow >= 0) {
      String[] data = new String[studentTable.getColumnCount()];
      for (int i = 0; i < data.length; i++) {
        data[i] = studentTable.getValueAt(selectedRow, i).toString();
      }
      return data;
    }
    return null;
  }

  // Get selected student ID
  public String getSelectedStudentId() {
    int selectedRow = studentTable.getSelectedRow();
    if (selectedRow >= 0) {
      return studentTable.getValueAt(selectedRow, 0).toString();
    }
    return null;
  }

  // Update table data
  public void updateTableData(Object[][] newData, String[] columns) {
    studentTable.setModel(new javax.swing.table.DefaultTableModel(newData, columns));
    styleTable();
  }
}