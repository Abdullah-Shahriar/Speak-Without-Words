package sdiss.model;

/**
 * Represents the urgency level of the interpreted signal.
 */
public enum Urgency {
    URGENT("Requires immediate attention"),
    UNCERTAIN("Ambiguous or unclear signal"),
    NORMAL("Routine communication");

    private final String description;

    Urgency(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}

