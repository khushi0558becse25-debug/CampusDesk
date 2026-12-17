package campusdesk;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
public class Faculty extends Person {
    private final String facultyId, department, designation;

    public Faculty(String facultyId, String name, String email, String phone, String department, String designation) {
        super(name, email, phone);
        this.facultyId = required(facultyId, "Faculty ID");
        this.department = required(department, "Department");
        this.designation = required(designation, "Designation");
    }

    public String getFacultyId() { return facultyId; }
    public String getDepartment() { return department; }
    public String getDesignation() { return designation; }
}
