package sdiss.model;

/**
 * Operating modes that adjust rule weights for different contexts.
 */
public enum Mode {
    HOSPITAL("Hospital Mode - Prioritizes patient care signals"),
    FACTORY("Factory Mode - Emphasizes safety-critical alerts"),
    PUBLIC_LOW_DETECTION("Public/Low-Detection Mode - Favors covert signaling");

    private final String description;

    Mode(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    /**
     * Get the multiplier for a specific intent in this mode.
     */
    public double getMultiplier(Intent intent) {
        switch (this) {
            case HOSPITAL:
                switch (intent) {
                    case HELP_NOW: return 1.15;
                    case UNSAFE_TO_TALK: return 1.00;
                    case CALL_ME_PRIVATELY: return 0.95;
                    case NEED_ASSISTANCE_SOON: return 1.10;
                    case ALL_CLEAR: return 1.00;
                    case TEST_SIGNAL: return 1.00;
                }
                break;
            case FACTORY:
                switch (intent) {
                    case HELP_NOW: return 1.20;
                    case UNSAFE_TO_TALK: return 0.95;
                    case CALL_ME_PRIVATELY: return 1.00;
                    case NEED_ASSISTANCE_SOON: return 1.00;
                    case ALL_CLEAR: return 0.95;
                    case TEST_SIGNAL: return 1.00;
                }
                break;
            case PUBLIC_LOW_DETECTION:
                switch (intent) {
                    case HELP_NOW: return 0.95;
                    case UNSAFE_TO_TALK: return 1.20;
                    case CALL_ME_PRIVATELY: return 1.10;
                    case NEED_ASSISTANCE_SOON: return 1.05;
                    case ALL_CLEAR: return 1.00;
                    case TEST_SIGNAL: return 1.00;
                }
                break;
        }
        return 1.00; // Default
    }
}

