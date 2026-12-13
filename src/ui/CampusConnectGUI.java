package ui;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.Student;
import service.StudentService;

public class CampusConnectGUI extends JFrame {
    private JTextField txtId, txtName, txtEmail, txtDepartment, txtInterests;
    private JTable studentTable;
    private DefaultTableModel tableModel;
    private StudentService studentService;

    public CampusConnectGUI() {
        studentService = new StudentService();
        setTitle("Campus Connect - Smart Study Buddy & Skill Matcher");
        setSize(1150, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        JLabel heading = new JLabel("CAMPUS CONNECT", SwingConstants.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 26));
        mainPanel.add(heading, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridLayout(5, 2, 10, 12));
        formPanel.setBorder(BorderFactory.createTitledBorder("Student Profile"));

        txtId = new JTextField();
        txtName = new JTextField();
        txtEmail = new JTextField();
        txtDepartment = new JTextField();
        txtInterests = new JTextField();

        formPanel.add(new JLabel("Student ID:"));
        formPanel.add(txtId);
        formPanel.add(new JLabel("Name:"));
        formPanel.add(txtName);
        formPanel.add(new JLabel("Email:"));
        formPanel.add(txtEmail);
        formPanel.add(new JLabel("Department:"));
        formPanel.add(txtDepartment);
        formPanel.add(new JLabel("Interests (comma separated):"));
        formPanel.add(txtInterests);

        String[] columns = {"Student ID", "Name", "Email", "Department", "Interests"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        studentTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(studentTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Student Directory"));

        JPanel centerPanel = new JPanel(new GridLayout(1, 2, 12, 12));
        centerPanel.add(formPanel);
        centerPanel.add(scrollPane);
        mainPanel.add(centerPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new GridLayout(2, 3, 10, 10));
        JButton btnAdd = new JButton("Add Student");
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Delete");
        JButton btnSearch = new JButton("Search");
        JButton btnMatches = new JButton("Find Study Buddies");
        JButton btnClear = new JButton("Clear");

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnSearch);
        buttonPanel.add(btnMatches);
        buttonPanel.add(btnClear);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        add(mainPanel);

        btnAdd.addActionListener(e -> addStudent());
        btnUpdate.addActionListener(e -> updateStudent());
        btnDelete.addActionListener(e -> deleteStudent());
        btnSearch.addActionListener(e -> searchStudent());
        btnMatches.addActionListener(e -> findMatches());
        btnClear.addActionListener(e -> clearFields());

        studentTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) loadSelectedStudent();
        });

        setVisible(true);
    }

    private boolean validateFields() {
        if (txtId.getText().trim().isEmpty()
                || txtName.getText().trim().isEmpty()
                || txtEmail.getText().trim().isEmpty()
                || txtDepartment.getText().trim().isEmpty()
                || txtInterests.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.");
            return false;
        }
        if (!txtEmail.getText().trim().contains("@")) {
            JOptionPane.showMessageDialog(this, "Please enter a valid email.");
            return false;
        }
        return true;
    }

    private Student readStudent() {
        return new Student(txtId.getText().trim(), txtName.getText().trim(),
                txtEmail.getText().trim(), txtDepartment.getText().trim(),
                txtInterests.getText().trim());
    }

    private void addStudent() {
        if (!validateFields()) return;
        if (studentService.addStudent(readStudent())) {
            refreshTable();
            JOptionPane.showMessageDialog(this, "Student profile added!");
            clearFields();
        } else {
            JOptionPane.showMessageDialog(this, "This Student ID already exists.");
        }
    }

    private void searchStudent() {
        String id = txtId.getText().trim();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter a Student ID first.");
            return;
        }
        Student student = studentService.searchStudent(id);
        if (student == null) {
            JOptionPane.showMessageDialog(this, "Student not found.");
            return;
        }
        txtName.setText(student.getName());
        txtEmail.setText(student.getEmail());
        txtDepartment.setText(student.getDepartment());
        txtInterests.setText(student.getInterestsText());
        JOptionPane.showMessageDialog(this, "Student found.");
    }

    private void updateStudent() {
        if (!validateFields()) return;
        Student data = readStudent();
        boolean updated = studentService.updateStudent(data.getStudentId(),
                data.getName(), data.getEmail(), data.getDepartment(),
                data.getInterestsText());
        if (updated) {
            refreshTable();
            JOptionPane.showMessageDialog(this, "Profile updated!");
            clearFields();
        } else {
            JOptionPane.showMessageDialog(this, "Student not found.");
        }
    }

    private void deleteStudent() {
        String id = txtId.getText().trim();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter a Student ID first.");
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this,
                "Delete this student profile?", "Confirm Delete",
                JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            if (studentService.deleteStudent(id)) {
                refreshTable();
                JOptionPane.showMessageDialog(this, "Profile deleted.");
                clearFields();
            } else {
                JOptionPane.showMessageDialog(this, "Student not found.");
            }
        }
    }

    private void findMatches() {
        String id = txtId.getText().trim();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter your Student ID first.");
            return;
        }
        if (studentService.searchStudent(id) == null) {
            JOptionPane.showMessageDialog(this, "Student not found.");
            return;
        }
        ArrayList<String> matches = studentService.getMatches(id);
        if (matches.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "No matching study buddies found yet.");
        } else {
            JTextArea area = new JTextArea(String.join("\n\n", matches), 12, 42);
            area.setEditable(false);
            JOptionPane.showMessageDialog(this, new JScrollPane(area),
                    "Suggested Study Buddies", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void clearFields() {
        txtId.setText("");
        txtName.setText("");
        txtEmail.setText("");
        txtDepartment.setText("");
        txtInterests.setText("");
        studentTable.clearSelection();
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Student student : studentService.getAllStudents()) {
            Object[] row = {student.getStudentId(), student.getName(),
                    student.getEmail(), student.getDepartment(),
                    student.getInterestsText()};
            tableModel.addRow(row);
        }
    }

    private void loadSelectedStudent() {
        int row = studentTable.getSelectedRow();
        if (row >= 0) {
            txtId.setText(tableModel.getValueAt(row, 0).toString());
            txtName.setText(tableModel.getValueAt(row, 1).toString());
            txtEmail.setText(tableModel.getValueAt(row, 2).toString());
            txtDepartment.setText(tableModel.getValueAt(row, 3).toString());
            txtInterests.setText(tableModel.getValueAt(row, 4).toString());
        }
    }
}
