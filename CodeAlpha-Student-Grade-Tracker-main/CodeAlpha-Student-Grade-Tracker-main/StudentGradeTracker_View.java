import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class StudentGradeTracker_View extends JFrame {

    JTextField nameField, javaField, mathField, scienceField, phpField;
    JTextField totalField, averageField, gradeField;
    JButton calculateButton, viewButton;
    Color color;

    // ================= MAIN FRAME =================
    public StudentGradeTracker_View() {

        setTitle("Student Grade Tracker");
        setSize(500, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);

        getRootPane().setBorder(
                BorderFactory.createBevelBorder(BevelBorder.RAISED));

        color = new Color(41, 104, 182, 255);
        getContentPane().setBackground(color);

        JLabel titleLabel = new JLabel("Student Grade Tracker");
        titleLabel.setBounds(150, 10, 220, 30);
        titleLabel.setFont(new Font("Serif", Font.BOLD, 20));
        titleLabel.setBorder(
                BorderFactory.createBevelBorder(BevelBorder.RAISED));
        add(titleLabel);

        addLabel("Name:", 60);
        nameField = addField(60);

        addLabel("Java:", 100);
        javaField = addField(100);

        addLabel("Math:", 140);
        mathField = addField(140);

        addLabel("Science:", 180);
        scienceField = addField(180);

        addLabel("PHP:", 220);
        phpField = addField(220);

        addLabel("Total:", 260);
        totalField = addField(260);
        totalField.setEditable(false);

        addLabel("Average:", 300);
        averageField = addField(300);
        averageField.setEditable(false);

        addLabel("Grade:", 340);
        gradeField = addField(340);
        gradeField.setEditable(false);

        // Calculate Button
        calculateButton = new JButton("Calculate");
        calculateButton.setBounds(150, 380, 150, 30);
        calculateButton.setBackground(color);
        add(calculateButton);

        // View Button
        viewButton = new JButton("View Data");
        viewButton.setBounds(150, 420, 150, 30);
        viewButton.setBackground(color);
        add(viewButton);

        calculateButton.addActionListener(e -> calculateGrades());
        viewButton.addActionListener(e -> new ViewForm().setVisible(true));
    }

    private void addLabel(String text, int y) {
        JLabel label = new JLabel(text);
        label.setBounds(50, y, 100, 30);
        add(label);
    }

    private JTextField addField(int y) {
        JTextField field = new JTextField();
        field.setBounds(150, y, 250, 30);
        field.setBorder(
                BorderFactory.createBevelBorder(BevelBorder.RAISED));
        add(field);
        return field;
    }

    // ================= CALCULATION =================
    private void calculateGrades() {

        try {
            String name = nameField.getText();

            int javaMarks = Integer.parseInt(javaField.getText());
            int mathMarks = Integer.parseInt(mathField.getText());
            int scienceMarks = Integer.parseInt(scienceField.getText());
            int phpMarks = Integer.parseInt(phpField.getText());

            int total = javaMarks + mathMarks + scienceMarks + phpMarks;
            double average = total / 4.0;

            String grade;
            if (average >= 90) grade = "A";
            else if (average >= 80) grade = "B";
            else if (average >= 70) grade = "C";
            else if (average >= 60) grade = "D";
            else grade = "F";

            totalField.setText(String.valueOf(total));
            averageField.setText(String.format("%.2f", average));
            gradeField.setText(grade);

            saveToDatabase(name, javaMarks, mathMarks,
                    scienceMarks, phpMarks, total, average, grade);

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Please enter valid marks!");
        }
    }

    // ================= DATABASE SAVE =================
    private void saveToDatabase(String name, int javaMarks,
                                int mathMarks, int scienceMarks,
                                int phpMarks, int total,
                                double average, String grade) {

        try {
            Class.forName("org.postgresql.Driver");

            Connection conn = DriverManager.getConnection(
                    "jdbc:postgresql://localhost:5432/Grade",
                    "postgres",
                    "8651"
            );

            String sql = "INSERT INTO grade " +
                    "(name, java, math, science, php, total, average, grade) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

            PreparedStatement pstmt = conn.prepareStatement(sql);

            pstmt.setString(1, name);
            pstmt.setInt(2, javaMarks);
            pstmt.setInt(3, mathMarks);
            pstmt.setInt(4, scienceMarks);
            pstmt.setInt(5, phpMarks);
            pstmt.setInt(6, total);
            pstmt.setDouble(7, average);
            pstmt.setString(8, grade);

            pstmt.executeUpdate();

            pstmt.close();
            conn.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ================= VIEW FORM =================
    private class ViewForm extends JFrame {

        JTable table;
        DefaultTableModel tableModel;

        public ViewForm() {

            setTitle("View Student Grades");
            setSize(600, 400);
            setLocationRelativeTo(null);
            setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

            tableModel = new DefaultTableModel(
                    new String[]{"Name","Java","Math","Science",
                            "PHP","Total","Average","Grade"}, 0);

            table = new JTable(tableModel);
            add(new JScrollPane(table));

            loadData();
        }

        private void loadData() {

            try {
                Class.forName("org.postgresql.Driver");

                Connection conn = DriverManager.getConnection(
                        "jdbc:postgresql://localhost:5432/Grade",
                        "postgres",
                        "8651"
                );

                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery("SELECT * FROM grade");

                tableModel.setRowCount(0); // refresh table

                while (rs.next()) {
                    tableModel.addRow(new Object[]{
                            rs.getString("name"),
                            rs.getInt("java"),
                            rs.getInt("math"),
                            rs.getInt("science"),
                            rs.getInt("php"),
                            rs.getInt("total"),
                            rs.getDouble("average"),
                            rs.getString("grade")
                    });
                }

                rs.close();
                stmt.close();
                conn.close();

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    // ================= MAIN METHOD =================
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() ->
                new StudentGradeTracker_View().setVisible(true));
    }
}

