package sdiss.model;

/**
 * Represents the predicted intent from signal patterns.
 * Each intent has an associated urgency classification when confident.
 */
public enum Intent {
    HELP_NOW("Immediate assistance needed", true),
    UNSAFE_TO_TALK("Cannot speak safely", true),
    CALL_ME_PRIVATELY("Need discrete communication", false),
    NEED_ASSISTANCE_SOON("Non-urgent help request", false),
    ALL_CLEAR("Everything is fine", false),
    TEST_SIGNAL("Testing the system", false);

    private final String description;
    private final boolean highUrgencyIntent;

    Intent(String description, boolean highUrgencyIntent) {
        this.description = description;
        this.highUrgencyIntent = highUrgencyIntent;
    }

    public String getDescription() {
        return description;
    }

    public boolean isHighUrgencyIntent() {
        return highUrgencyIntent;
    }
}
