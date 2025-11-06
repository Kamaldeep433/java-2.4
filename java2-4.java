import java.sql.*;
import java.util.*;

class DBConnection {
    static final String URL = "jdbc:mysql://localhost:3306/yourDatabase";
    static final String USER = "root";
    static final String PASSWORD = "password";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}

class Employee {
    int empID;
    String name;
    double salary;

    public Employee(int empID, String name, double salary) {
        this.empID = empID;
        this.name = name;
        this.salary = salary;
    }

    @Override
    public String toString() {
        return "EmpID: " + empID + ", Name: " + name + ", Salary: " + salary;
    }
}

class Product {
    int productID;
    String productName;
    double price;
    int quantity;

    public Product(int productID, String productName, double price, int quantity) {
        this.productID = productID;
        this.productName = productName;
        this.price = price;
        this.quantity = quantity;
    }

    @Override
    public String toString() {
        return "ProductID: " + productID + ", Name: " + productName + ", Price: " + price + ", Quantity: " + quantity;
    }
}

class Student {
    int studentID;
    String name;
    String department;
    double marks;

    public Student(int studentID, String name, String department, double marks) {
        this.studentID = studentID;
        this.name = name;
        this.department = department;
        this.marks = marks;
    }

    @Override
    public String toString() {
        return "StudentID: " + studentID + ", Name: " + name + ", Department: " + department + ", Marks: " + marks;
    }
}

class StudentController {
    public void addStudent(Student s) {
        try (Connection con = DBConnection.getConnection()) {
            String sql = "INSERT INTO Student(StudentID, Name, Department, Marks) VALUES (?, ?, ?, ?)";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, s.studentID);
            ps.setString(2, s.name);
            ps.setString(3, s.department);
            ps.setDouble(4, s.marks);
            ps.executeUpdate();
            System.out.println("Student added successfully.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void viewStudents() {
        try (Connection con = DBConnection.getConnection()) {
            String sql = "SELECT * FROM Student";
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(sql);
            while (rs.next()) {
                Student s = new Student(rs.getInt("StudentID"), rs.getString("Name"), rs.getString("Department"), rs.getDouble("Marks"));
                System.out.println(s);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateStudent(Student s) {
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            String sql = "UPDATE Student SET Name=?, Department=?, Marks=? WHERE StudentID=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, s.name);
            ps.setString(2, s.department);
            ps.setDouble(3, s.marks);
            ps.setInt(4, s.studentID);
            int rows = ps.executeUpdate();
            if (rows > 0) con.commit();
            else con.rollback();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteStudent(int studentID) {
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            String sql = "DELETE FROM Student WHERE StudentID=?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, studentID);
            int rows = ps.executeUpdate();
            if (rows > 0) con.commit();
            else con.rollback();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        StudentController studentController = new StudentController();

        while (true) {
            System.out.println("\n--- JDBC & MVC Menu ---");
            System.out.println("1. Fetch Employee Data");
            System.out.println("2. CRUD Operations on Product Table");
            System.out.println("3. Student Management (MVC)");
            System.out.println("4. Exit");
            System.out.print("Enter choice: ");
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    try (Connection con = DBConnection.getConnection()) {
                        Statement st = con.createStatement();
                        ResultSet rs = st.executeQuery("SELECT * FROM Employee");
                        while (rs.next()) {
                            Employee e = new Employee(rs.getInt("EmpID"), rs.getString("Name"), rs.getDouble("Salary"));
                            System.out.println(e);
                        }
                    } catch (SQLException e) {
                        e.printStackTrace();
                    }
                    break;

                case 2:
                    while (true) {
                        System.out.println("\n--- Product CRUD Menu ---");
                        System.out.println("1. Add Product");
                        System.out.println("2. View Products");
                        System.out.println("3. Update Product");
                        System.out.println("4. Delete Product");
                        System.out.println("5. Back to Main Menu");
                        System.out.print("Enter choice: ");
                        int pChoice = sc.nextInt();
                        sc.nextLine();
                        try (Connection con = DBConnection.getConnection()) {
                            con.setAutoCommit(false);
                            switch (pChoice) {
                                case 1:
                                    System.out.print("Product ID: "); int pid = sc.nextInt(); sc.nextLine();
                                    System.out.print("Product Name: "); String pname = sc.nextLine();
                                    System.out.print("Price: "); double price = sc.nextDouble();
                                    System.out.print("Quantity: "); int qty = sc.nextInt();
                                    String sqlInsert = "INSERT INTO Product(ProductID, ProductName, Price, Quantity) VALUES (?, ?, ?, ?)";
                                    PreparedStatement psInsert = con.prepareStatement(sqlInsert);
                                    psInsert.setInt(1, pid); psInsert.setString(2, pname); psInsert.setDouble(3, price); psInsert.setInt(4, qty);
                                    psInsert.executeUpdate(); con.commit();
                                    break;
                                case 2:
                                    Statement stView = con.createStatement();
                                    ResultSet rs = stView.executeQuery("SELECT * FROM Product");
                                    while (rs.next()) {
                                        Product p = new Product(rs.getInt("ProductID"), rs.getString("ProductName"), rs.getDouble("Price"), rs.getInt("Quantity"));
                                        System.out.println(p);
                                    }
                                    break;
                                case 3:
                                    System.out.print("Product ID to update: "); int upid = sc.nextInt(); sc.nextLine();
                                    System.out.print("New Name: "); String upname = sc.nextLine();
                                    System.out.print("New Price: "); double upprice = sc.nextDouble();
                                    System.out.print("New Quantity: "); int upqty = sc.nextInt();
                                    String sqlUpdate = "UPDATE Product SET ProductName=?, Price=?, Quantity=? WHERE ProductID=?";
                                    PreparedStatement psUpdate = con.prepareStatement(sqlUpdate);
                                    psUpdate.setString(1, upname); psUpdate.setDouble(2, upprice); psUpdate.setInt(3, upqty); psUpdate.setInt(4, upid);
                                    int rows = psUpdate.executeUpdate();
                                    if (rows > 0) con.commit(); else con.rollback();
                                    break;
                                case 4:
                                    System.out.print("Product ID to delete: "); int delID = sc.nextInt();
                                    String sqlDelete = "DELETE FROM Product WHERE ProductID=?";
                                    PreparedStatement psDel = con.prepareStatement(sqlDelete);
                                    psDel.setInt(1, delID);
                                    int delRows = psDel.executeUpdate();
                                    if (delRows > 0) con.commit(); else con.rollback();
                                    break;
                                case 5:
                                    break;
                                default:
                                    System.out.println("Invalid choice");
                            }
                            if (pChoice == 5) break;
                        } catch (SQLException e) {
                            e.printStackTrace();
                        }
                    }
                    break;

                case 3:
                    while (true) {
                        System.out.println("\n--- Student Management Menu ---");
                        System.out.println("1. Add Student");
                        System.out.println("2. View Students");
                        System.out.println("3. Update Student");
                        System.out.println("4. Delete Student");
                        System.out.println("5. Back to Main Menu");
                        System.out.print("Enter choice: ");
                        int sChoice = sc.nextInt();
                        sc.nextLine();
                        switch (sChoice) {
                            case 1:
                                System.out.print("Student ID: "); int sid = sc.nextInt(); sc.nextLine();
                                System.out.print("Name: "); String sname = sc.nextLine();
                                System.out.print("Department: "); String dept = sc.nextLine();
                                System.out.print("Marks: "); double marks = sc.nextDouble();
                                studentController.addStudent(new Student(sid, sname, dept, marks));
                                break;
                            case 2:
                                studentController.viewStudents();
                                break;
                            case 3:
                                System.out.print("Student ID to update: "); int usid = sc.nextInt(); sc.nextLine();
                                System.out.print("New Name: "); String uname = sc.nextLine();
                                System.out.print("New Department: "); String udept = sc.nextLine();
                                System.out.print("New Marks: "); double umarks = sc.nextDouble();
                                studentController.updateStudent(new Student(usid, uname, udept, umarks));
                                break;
                            case 4:
                                System.out.print("Student ID to delete: "); int dsid = sc.nextInt();
                                studentController.deleteStudent(dsid);
                                break;
                            case 5:
                                break;
                            default:
                                System.out.println("Invalid choice");
                        }
                        if (sChoice == 5) break;
                    }
                    break;

                case 4:
                    System.exit(0);
                default:
                    System.out.println("Invalid choice");
            }
        }
    }
}
