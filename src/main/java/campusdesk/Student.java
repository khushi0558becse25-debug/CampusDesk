package campusdesk;

public class Student extends Person {
    private final String studentId;
    private final Integer courseId;

    public Student(String studentId, String name, String email, String phone, Integer courseId) {
        super(name, email, phone);
        this.studentId = required(studentId, "Student ID");
        this.courseId = courseId;
    }

    public String getStudentId() { return studentId; }
    public Integer getCourseId() { return courseId; }
}
