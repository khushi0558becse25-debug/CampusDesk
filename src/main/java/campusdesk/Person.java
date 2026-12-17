package campusdesk;

public abstract class Person {
    private final String name, email, phone;

    protected Person(String name, String email, String phone) {
        this.name = required(name, "Name");
        this.email = email.trim();
        this.phone = phone.trim();
        if (!this.email.isEmpty() && !this.email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+"))
            throw new IllegalArgumentException("Enter a valid email address.");
        if (!this.phone.isEmpty() && !this.phone.matches("\\+?[0-9 -]{7,15}"))
            throw new IllegalArgumentException("Enter a valid phone number.");
    }

    protected static String required(String value, String field) {
        if (value.isBlank()) throw new IllegalArgumentException(field + " is required.");
        return value.trim();
    }

    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
}
