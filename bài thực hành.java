1. Cấu trúc Project
sis/
│
├── src/main/java
│   ├── controller
│   │     StudentServlet.java
│   │     ScoreServlet.java
│   │
│   ├── dao
│   │     DBConnection.java
│   │     StudentDAO.java
│   │     SubjectDAO.java
│   │     ScoreDAO.java
│   │
│   ├── model
│   │     Student.java
│   │     Subject.java
│   │     StudentScore.java
│
├── webapp
│   ├── index.jsp
│   ├── addStudent.jsp
│   ├── addScore.jsp
│   └── WEB-INF
│       └── web.xml
2. Model
Student.java
package model;

public class Student {

    private int studentId;
    private String studentCode;
    private String fullName;
    private String address;

    public Student() {
    }

    public Student(int studentId, String studentCode,
            String fullName, String address) {
        this.studentId = studentId;
        this.studentCode = studentCode;
        this.fullName = fullName;
        this.address = address;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public String getStudentCode() {
        return studentCode;
    }

    public void setStudentCode(String studentCode) {
        this.studentCode = studentCode;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }
}
Subject.java
package model;

public class Subject {

    private int subjectId;
    private String subjectCode;
    private String subjectName;
    private int credit;

    public Subject() {
    }

    public Subject(int subjectId, String subjectCode,
            String subjectName, int credit) {
        this.subjectId = subjectId;
        this.subjectCode = subjectCode;
        this.subjectName = subjectName;
        this.credit = credit;
    }

    public int getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(int subjectId) {
        this.subjectId = subjectId;
    }

    public String getSubjectCode() {
        return subjectCode;
    }

    public void setSubjectCode(String subjectCode) {
        this.subjectCode = subjectCode;
    }

    public String getSubjectName() {
        return subjectName;
    }

    public void setSubjectName(String subjectName) {
        this.subjectName = subjectName;
    }

    public int getCredit() {
        return credit;
    }

    public void setCredit(int credit) {
        this.credit = credit;
    }
}
StudentScore.java
package model;

public class StudentScore {

    private int studentScoreId;
    private int studentId;
    private int subjectId;
    private double score1;
    private double score2;

    public double getFinalScore() {
        return score1 * 0.3 + score2 * 0.7;
    }

    public String getGrade() {

        double score = getFinalScore();

        if(score >= 8)
            return "A";
        else if(score >= 6)
            return "B";
        else if(score >= 4)
            return "D";
        else
            return "F";
    }

    // getter setter
}
3. Kết nối Database
DBConnection.java
package dao;

import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnection {

    public static Connection getConnection() {

        try {

            Class.forName("com.mysql.cj.jdbc.Driver");

            return DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/sis",
                    "root",
                    "123456");

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }
}
4. StudentDAO
package dao;

import model.Student;

import java.sql.*;
import java.util.*;

public class StudentDAO {

    public void insert(Student s) {

        try {

            Connection con = DBConnection.getConnection();

            String sql =
                "insert into student_t(student_code,full_name,address) values(?,?,?)";

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, s.getStudentCode());
            ps.setString(2, s.getFullName());
            ps.setString(3, s.getAddress());

            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<Student> getAll() {

        List<Student> list = new ArrayList<>();

        try {

            Connection con = DBConnection.getConnection();

            Statement st = con.createStatement();

            ResultSet rs =
                    st.executeQuery("select * from student_t");

            while(rs.next()) {

                Student s = new Student();

                s.setStudentId(rs.getInt("student_id"));
                s.setStudentCode(rs.getString("student_code"));
                s.setFullName(rs.getString("full_name"));
                s.setAddress(rs.getString("address"));

                list.add(s);
            }

        } catch(Exception e) {
            e.printStackTrace();
        }

        return list;
    }
}
5. ScoreDAO
package dao;

import model.StudentScore;

import java.sql.Connection;
import java.sql.PreparedStatement;

public class ScoreDAO {

    public void insert(StudentScore score) {

        try {

            Connection con = DBConnection.getConnection();

            String sql =
                    "insert into student_score_t(student_id,subject_id,score1,score2) values(?,?,?,?)";

            PreparedStatement ps =
                    con.prepareStatement(sql);

            ps.setInt(1, score.getStudentId());
            ps.setInt(2, score.getSubjectId());
            ps.setDouble(3, score.getScore1());
            ps.setDouble(4, score.getScore2());

            ps.executeUpdate();

        } catch(Exception e) {
            e.printStackTrace();
        }
    }
}
6. Servlet thêm Student
StudentServlet.java
@WebServlet("/addStudent")
public class StudentServlet extends HttpServlet {

    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        Student s = new Student();

        s.setStudentCode(request.getParameter("code"));
        s.setFullName(request.getParameter("name"));
        s.setAddress(request.getParameter("address"));

        StudentDAO dao = new StudentDAO();
        dao.insert(s);

        response.sendRedirect("index.jsp");
    }
}
7. Servlet thêm Score
ScoreServlet.java
@WebServlet("/addScore")
public class ScoreServlet extends HttpServlet {

    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        StudentScore sc = new StudentScore();

        sc.setStudentId(
                Integer.parseInt(request.getParameter("studentId")));

        sc.setSubjectId(
                Integer.parseInt(request.getParameter("subjectId")));

        sc.setScore1(
                Double.parseDouble(request.getParameter("score1")));

        sc.setScore2(
                Double.parseDouble(request.getParameter("score2")));

        ScoreDAO dao = new ScoreDAO();
        dao.insert(sc);

        response.sendRedirect("index.jsp");
    }
}
8. Form Add Student
addStudent.jsp
<h2>Add Student</h2>

<form action="addStudent" method="post">

    Student Code:
    <input type="text" name="code"/><br>

    Full Name:
    <input type="text" name="name"/><br>

    Address:
    <input type="text" name="address"/><br>

    <button type="submit">
        Save
    </button>

</form>
9. Form Add Score
addScore.jsp
<h2>Add Score</h2>

<form action="addScore" method="post">

    Student ID:
    <input type="number" name="studentId"><br>

    Subject ID:
    <input type="number" name="subjectId"><br>

    Score 1:
    <input type="text" name="score1"><br>

    Score 2:
    <input type="text" name="score2"><br>

    <button type="submit">
        Save
    </button>

</form>
10. Hiển thị kết quả (index.jsp)

SQL lấy dữ liệu:

select
s.student_code,
s.full_name,
sub.subject_name,
ss.score1,
ss.score2
from student_score_t ss
join student_t s
on ss.student_id = s.student_id
join subject_t sub
on ss.subject_id = sub.subject_id

JSP hiển thị:

<table border="1">

<tr>
    <th>Student Code</th>
    <th>Student Name</th>
    <th>Subject</th>
    <th>Score1</th>
    <th>Score2</th>
    <th>Final Score</th>
    <th>Grade</th>
</tr>

<c:forEach items="${list}" var="x">

<tr>
    <td>${x.studentCode}</td>
    <td>${x.fullName}</td>
    <td>${x.subjectName}</td>
    <td>${x.score1}</td>
    <td>${x.score2}</td>
    <td>${x.finalScore}</td>
    <td>${x.grade}</td>
</tr>

</c:forEach>

</table>