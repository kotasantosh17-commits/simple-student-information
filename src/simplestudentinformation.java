import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;

public class simplestudentinformation extends JFrame {

    // ===================== DATABASE CONNECTION =====================
    public static class DBConnection {
        private static final String URL = "jdbc:mysql://localhost:3306/sis";
        private static final String USER = "root";
        private static final String PASSWORD = "";  // XAMPP default = empty password

        private static Connection con;

        public static Connection getConnection() {
            try {
                if (con == null || con.isClosed()) {
                    Class.forName("com.mysql.cj.jdbc.Driver");
                    con = DriverManager.getConnection(URL, USER, PASSWORD);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            return con;
        }
    }

    // ===================== STUDENT MODEL ============================
    public static class Student {
        private int id;
        private String name;
        private int age;
        private String course;

        public Student(String name, int age, String course) {
            this.name = name;
            this.age = age;
            this.course = course;
        }

        public int getId() { return id; }
        public void setId(int id) { this.id = id; }
        public String getName() { return name; }
        public int getAge() { return age; }
        public String getCourse() { return course; }
    }

    // ===================== STUDENT DAO ============================
    public static class StudentDAO {

        public static void insertStudent(Student st) {
            String sql = "INSERT INTO students(name, age, course) VALUES(?, ?, ?)";
            try {
                Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ps.setString(1, st.getName());
                ps.setInt(2, st.getAge());
                ps.setString(3, st.getCourse());
                ps.executeUpdate();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        public static ArrayList<Student> getAllStudents() {
            ArrayList<Student> list = new ArrayList<>();
            String sql = "SELECT * FROM students";

            try {
                Connection con = DBConnection.getConnection();
                Statement st = con.createStatement();
                ResultSet rs = st.executeQuery(sql);

                while (rs.next()) {
                    Student s = new Student(
                            rs.getString("name"),
                            rs.getInt("age"),
                            rs.getString("course")
                    );
                    s.setId(rs.getInt("id"));
                    list.add(s);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }

            return list;
        }
    }

    // ===================== UI COMPONENTS ============================
    JTextField txtName, txtAge, txtCourse;
    JTable table;

    public simplestudentinformation() {

        setTitle("Simple Student Information System");
        setSize(650, 500);
        setLayout(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JLabel l1 = new JLabel("Name:");
        JLabel l2 = new JLabel("Age:");
        JLabel l3 = new JLabel("Course:");

        l1.setBounds(20, 20, 100, 25);
        l2.setBounds(20, 60, 100, 25);
        l3.setBounds(20, 100, 100, 25);

        txtName = new JTextField();
        txtAge = new JTextField();
        txtCourse = new JTextField();

        txtName.setBounds(120, 20, 150, 25);
        txtAge.setBounds(120, 60, 150, 25);
        txtCourse.setBounds(120, 100, 150, 25);

        JButton btnAdd = new JButton("Add Student");
        btnAdd.setBounds(300, 20, 150, 30);

        btnAdd.addActionListener(e -> {
            try {
                String name = txtName.getText();
                int age = Integer.parseInt(txtAge.getText());
                String course = txtCourse.getText();

                Student s = new Student(name, age, course);
                StudentDAO.insertStudent(s);

                loadTable();
                txtName.setText("");
                txtAge.setText("");
                txtCourse.setText("");

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null, "Invalid Input");
            }
        });

        table = new JTable();
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBounds(20, 170, 600, 260);

        add(l1);
        add(l2);
        add(l3);
        add(txtName);
        add(txtAge);
        add(txtCourse);
        add(btnAdd);
        add(scroll);

        loadTable();
    }

    // ===================== LOAD TABLE ============================
    private void loadTable() {
        String[] col = {"ID", "Name", "Age", "Course"};
        DefaultTableModel model = new DefaultTableModel(col, 0);

        ArrayList<Student> list = StudentDAO.getAllStudents();
        for (Student s : list) {
            model.addRow(new Object[]{s.getId(), s.getName(), s.getAge(), s.getCourse()});
        }

        table.setModel(model);
    }

    // ===================== MAIN METHOD ============================
    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> {
            new simplestudentinformation().setVisible(true);
        });
    }
}
