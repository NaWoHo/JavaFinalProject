package model.repository;

import config.DatabaseConnectionConfig;
import model.Student;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentRepository {
    public static Student findById(int id) {
        String sql = """
                    SELECT * FROM students WHERE id = ?
                    """;
        try (Connection con = DatabaseConnectionConfig.getConnection();
             PreparedStatement statement = con.prepareStatement(sql)) {

            statement.setInt(1, id);
            ResultSet rs = statement.executeQuery();

            if (rs.next()) {
                Student student = new Student();
                student.setId(rs.getInt("id"));
                student.setName(rs.getString("name"));
                student.setAge(rs.getInt("age"));
                student.setEmail(rs.getString("email"));
                student.setGrade(rs.getString("grade").charAt(0));
                student.setScore(rs.getDouble("score"));
                return student;
            }

        } catch (Exception e) {
            System.out.println("Not found student by ID: " + e.getMessage());
        }
        return null;
    }

    public List<Student> findAllStudents() {
        List<Student> studentList = new ArrayList<>();
        String sql = """
                SELECT * FROM students
                """;
        try (Connection con = DatabaseConnectionConfig.getConnection();
             Statement st = con.createStatement()){
            ResultSet rs = st.executeQuery(sql);
            while (rs.next()) {
                Student student = new Student();
                student.setId(rs.getInt("id"));
                student.setName(rs.getString("name"));
                student.setAge(rs.getInt("age"));
                student.setEmail(rs.getString("email"));
                student.setGrade(rs.getString("grade").charAt(0));
                student.setScore(rs.getDouble("score"));
                studentList.add(student);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return studentList;
    }

    public static void insertStudent(Student student) {
        String sql = """
                INSERT INTO students(name, age, email,grade, score)
               VALUES(?,?,?,?,?)
                """;
        try(Connection con = DatabaseConnectionConfig.getConnection();
            PreparedStatement statement = con.prepareStatement(sql)){
            statement.setString(1, student.getName());
            statement.setInt(2, student.getAge());
            statement.setString(3, student.getEmail());
            statement.setString(4, String.valueOf(student.getGrade()));
            statement.setDouble(5, student.getScore());
            int rowAffected = statement.executeUpdate();
            if(rowAffected>0){
                System.out.println("New Student "+ student.getName()+" has been inserted");
                return;
            }
            System.out.println("Cannot add Student");
        }catch (Exception exception){
            System.out.println("Problem during insert new student: " + exception.getMessage());
        }
    }

    public int deleteProduct(int id){
        String sql = """
                DELETE FROM students
                WHERE id = ?
                """;
        try(Connection con = DatabaseConnectionConfig.getConnection();
            PreparedStatement statement
                    = con.prepareStatement(sql);
        ){
            statement.setInt(1, id);
            int rowAffected = statement.executeUpdate();
            if(rowAffected>0){
                System.out.println("student "+ id +" has been deleted");
                return rowAffected;
            }
            System.out.println("Cannot delete student");

        }catch (Exception exception){
            System.out.println("Problem during delete student: " + exception.getMessage());
        }
        return 0;
    }

    public static Student updateStudent(Student student){
        String sql = """
                UPDATE students
                SET name = ?, age = ?, email = ?, grade = ?, score = ?
                WHERE id = ?
                """;
        try(Connection con = DatabaseConnectionConfig.getConnection();
                PreparedStatement statement = con.prepareStatement(sql)
        ){
            statement.setString(1, student.getName());
            statement.setInt(2, student.getAge());
            statement.setString(3, student.getEmail());
            statement.setString(4, String.valueOf(student.getGrade()));
            statement.setDouble(5, student.getScore());
            statement.setInt(6, student.getId());
            int rowAffected = statement.executeUpdate();

            if(rowAffected>0){
                System.out.println("Student has been updated. ID: " + student.getId());
                return null;
            }else {
                System.out.println("No student found with ID: " + student.getId());
                return null;
            }
        }catch (Exception exception){
            System.out.println("Problem during update the student: "  +exception.getMessage());
        }
        return null;
    }

    public static List<Student> searchStudentByGrade(Character grade) {
        List<Student> studentList = new ArrayList<>();
        String sql = """
                    SELECT * FROM students WHERE grade = ?
                    """;
        try (Connection con = DatabaseConnectionConfig.getConnection();
             PreparedStatement statement = con.prepareStatement(sql)) {

            statement.setString(1, grade.toString());
            ResultSet rs = statement.executeQuery();

            while (rs.next()) {
                Student student = new Student();
                student.setId(rs.getInt("id"));
                student.setName(rs.getString("name"));
                student.setAge(rs.getInt("age"));
                student.setEmail(rs.getString("email"));
                student.setGrade(rs.getString("grade").charAt(0));
                student.setScore(rs.getDouble("score"));
                studentList.add(student);
            }
        } catch (Exception e) {
            System.out.println("Not found student by ID: " + e.getMessage());
        }
        return studentList;
    }

    public static List<Student> getStudentsByMinScore(double minScore) {
        List<Student> students = new ArrayList<>();
        String sql = """
                    SELECT * FROM students WHERE score >= ? ORDER BY score DESC
                    """;

        try (Connection con = DatabaseConnectionConfig.getConnection();
             PreparedStatement statement = con.prepareStatement(sql)) {

            statement.setDouble(1, minScore);
            ResultSet rs = statement.executeQuery();

            while (rs.next()) {
                Student student = new Student();
                student.setId(rs.getInt("id"));
                student.setName(rs.getString("name"));
                student.setAge(rs.getInt("age"));
                student.setEmail(rs.getString("email"));
                student.setGrade(rs.getString("grade").charAt(0));
                student.setScore(rs.getDouble("score"));
                students.add(student);
            }

        } catch (Exception e) {
            System.out.println("Error fetching students by min score: " + e.getMessage());
        }

        return students;
    }

    public static double calculateAverageScore() {
        String sql = """
                     SELECT AVG(score) AS avg_score FROM students
                     """;
        double averageScore = 0.0;

        try (Connection con = DatabaseConnectionConfig.getConnection();
             PreparedStatement statement = con.prepareStatement(sql)) {

            ResultSet rs = statement.executeQuery();
            if (rs.next()) {
                averageScore = rs.getDouble("avg_score");
            }

        } catch (Exception e) {
            System.out.println("Error calculating average score: " + e.getMessage());
        }

        return averageScore;
    }

    public static int insertStudentsBatch(List<Student> students) {
        String sql = "INSERT INTO students(name, age, email, grade, score) VALUES (?, ?, ?, ?, ?)";
        int[] resultCounts = new int[0];

        try (Connection con = DatabaseConnectionConfig.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            con.setAutoCommit(false); // เริ่ม transaction

            for (Student student : students) {
                stmt.setString(1, student.getName());
                stmt.setInt(2, student.getAge());
                stmt.setString(3, student.getEmail());
                stmt.setString(4, String.valueOf(student.getGrade()));
                stmt.setDouble(5, student.getScore());
                stmt.addBatch(); // add to batch
            }

            resultCounts = stmt.executeBatch(); // execute batch
            con.commit(); // commit transaction

            System.out.println("Inserted " + resultCounts.length + " students successfully.");

        } catch (SQLException e) {
            System.err.println("Error during batch insertion: " + e.getMessage());
            try {
                if (e.getNextException() != null) {
                    e.getNextException().printStackTrace();
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }

        return resultCounts.length;
    }

}


