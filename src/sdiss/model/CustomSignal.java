package sdiss.model;

import java.util.List;

/**
 * Represents a custom distress signal message with a name and pattern.
 */
public class CustomSignal {
    private final String name;
    private final String description;
    private final List<SignalEvent> pattern;
    private final long createdTimestamp;

    public CustomSignal(String name, String description, List<SignalEvent> pattern) {
        this.name = name;
        this.description = description;
        this.pattern = pattern;
        this.createdTimestamp = System.currentTimeMillis();
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public List<SignalEvent> getPattern() {
        return pattern;
    }

    public long getCreatedTimestamp() {
        return createdTimestamp;
    }

    /**
     * Get the pattern as a formatted string.
     */
    public String getPatternString() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < pattern.size(); i++) {
            SignalEvent event = pattern.get(i);
            if (i > 0) sb.append(" ");

            if (event.getType() == SignalType.TAP) {
                sb.append("TAP");
            } else if (event.getType() == SignalType.PAUSE) {
                sb.append("PAUSE:").append(event.getDurationSeconds());
            } else if (event.getType() == SignalType.HOLD) {
                sb.append("HOLD:").append(event.getDurationSeconds());
            }
        }
        return sb.toString();
    }

    @Override
    public String toString() {
        return String.format("%s: %s [%s]", name, description, getPatternString());
    }
}

