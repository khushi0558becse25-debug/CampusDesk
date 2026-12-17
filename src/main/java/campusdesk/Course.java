package campusdesk;

public class Course {
    private final String code, name;
    private final int credits;

    public Course(String code, String name, String credits) {
        if (code.isBlank() || name.isBlank()) throw new IllegalArgumentException("Course code and name are required.");
        if (!credits.trim().matches("[1-9]|1[0-9]|20"))
            throw new IllegalArgumentException("Credits must be a whole number from 1 to 20.");
        this.code = code.trim();
        this.name = name.trim();
        this.credits = Integer.parseInt(credits.trim());
    }

    public String getCode() { return code; }
    public String getName() { return name; }
    public int getCredits() { return credits; }
}
