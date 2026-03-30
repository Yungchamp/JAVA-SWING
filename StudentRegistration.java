import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class StudentRegistration extends JFrame implements ActionListener {
    private JTextField txtStudentId;
    private JTextField txtFullName;
    private JTextField txtCourse;
    private JTextField txtYear;
    private JComboBox<String> comboDepartment;
    private JRadioButton radioMale;
    private JRadioButton radioFemale;
    private JRadioButton radioOther;
    private JCheckBox chkHostel;
    private JButton btnRegister;
    private JButton btnClear;
    private JTextArea txtAreaOutput;

    public StudentRegistration() {
        setTitle("Student Registration");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 450);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Build the form panel with labels and input fields
        JPanel formPanel = new JPanel(new GridLayout(6, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        formPanel.add(new JLabel("Student ID:"));
        txtStudentId = new JTextField();
        formPanel.add(txtStudentId);

        formPanel.add(new JLabel("Full Name:"));
        txtFullName = new JTextField();
        formPanel.add(txtFullName);

        formPanel.add(new JLabel("Course:"));
        txtCourse = new JTextField();
        formPanel.add(txtCourse);

        formPanel.add(new JLabel("Year of Study:"));
        txtYear = new JTextField();
        formPanel.add(txtYear);

        formPanel.add(new JLabel("Department:"));
        comboDepartment = new JComboBox<>(new String[] {"IT", "Business", "Engineering", "Science"});
        formPanel.add(comboDepartment);

        formPanel.add(new JLabel("Gender:"));
        JPanel genderPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        radioMale = new JRadioButton("Male");
        radioFemale = new JRadioButton("Female");
        radioOther = new JRadioButton("Other");
        ButtonGroup genderGroup = new ButtonGroup();
        genderGroup.add(radioMale);
        genderGroup.add(radioFemale);
        genderGroup.add(radioOther);
        genderPanel.add(radioMale);
        genderPanel.add(radioFemale);
        genderPanel.add(radioOther);
        formPanel.add(genderPanel);

        // Add form panel to the top of the frame
        add(formPanel, BorderLayout.NORTH);

        // Hostel checkbox and buttons panel
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        chkHostel = new JCheckBox("Hostel Required");
        actionPanel.add(chkHostel);

        btnRegister = new JButton("Register");
        btnRegister.addActionListener(this);
        actionPanel.add(btnRegister);

        btnClear = new JButton("Clear");
        btnClear.addActionListener(this);
        actionPanel.add(btnClear);

        add(actionPanel, BorderLayout.CENTER);

        // Output area at the bottom
        txtAreaOutput = new JTextArea(8, 40);
        txtAreaOutput.setEditable(false);
        txtAreaOutput.setLineWrap(true);
        txtAreaOutput.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(txtAreaOutput);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Registration Details"));

        add(scrollPane, BorderLayout.SOUTH);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnRegister) {
            registerStudent();
        } else if (e.getSource() == btnClear) {
            clearForm();
        }
    }

    private void registerStudent() {
        String studentId = txtStudentId.getText().trim();
        String fullName = txtFullName.getText().trim();
        String course = txtCourse.getText().trim();
        String year = txtYear.getText().trim();
        String department = (String) comboDepartment.getSelectedItem();
        String gender = getSelectedGender();
        boolean hostelRequired = chkHostel.isSelected();

        // Validate that all required fields are filled
        if (studentId.isEmpty() || fullName.isEmpty() || course.isEmpty() || year.isEmpty() || gender == null) {
            JOptionPane.showMessageDialog(this,
                    "Please fill in all fields and select a gender.",
                    "Validation Error",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Validate that year of study is a positive integer
        if (!isPositiveInteger(year)) {
            JOptionPane.showMessageDialog(this,
                    "Year of Study must be a positive integer.",
                    "Validation Error",
                    JOptionPane.WARNING_MESSAGE);
            txtYear.requestFocus();
            return;
        }

        // Build display text and show it in the text area
        StringBuilder output = new StringBuilder();
        output.append("Student Registration Summary:\n");
        output.append("-----------------------------\n");
        output.append("Student ID: ").append(studentId).append("\n");
        output.append("Full Name: ").append(fullName).append("\n");
        output.append("Course: ").append(course).append("\n");
        output.append("Year of Study: ").append(year).append("\n");
        output.append("Department: ").append(department).append("\n");
        output.append("Gender: ").append(gender).append("\n");
        output.append("Hostel Required: ").append(hostelRequired ? "Yes" : "No").append("\n");

        txtAreaOutput.setText(output.toString());
    }

    private void clearForm() {
        txtStudentId.setText("");
        txtFullName.setText("");
        txtCourse.setText("");
        txtYear.setText("");
        comboDepartment.setSelectedIndex(0);
        radioMale.setSelected(false);
        radioFemale.setSelected(false);
        radioOther.setSelected(false);
        chkHostel.setSelected(false);
        txtAreaOutput.setText("");
    }

    private String getSelectedGender() {
        if (radioMale.isSelected()) {
            return "Male";
        } else if (radioFemale.isSelected()) {
            return "Female";
        } else if (radioOther.isSelected()) {
            return "Other";
        }
        return null;
    }

    private boolean isPositiveInteger(String value) {
        try {
            int number = Integer.parseInt(value);
            return number > 0;
        } catch (NumberFormatException ex) {
            return false;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            StudentRegistration frame = new StudentRegistration();
            frame.setVisible(true);
        });
    }
}
