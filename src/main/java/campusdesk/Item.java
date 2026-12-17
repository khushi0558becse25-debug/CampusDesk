package campusdesk;

/** One entry in a drop-down list. */
public record Item(Integer id, String label) {
    @Override
    public String toString() { return label; }
}
