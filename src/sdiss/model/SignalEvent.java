package sdiss.model;

/**
 * Represents a single signal event in a sequence.
 */
public class SignalEvent {
    private final SignalType type;
    private final int durationSeconds;

    public SignalEvent(SignalType type, int durationSeconds) {
        this.type = type;
        this.durationSeconds = durationSeconds;
    }

    public SignalType getType() {
        return type;
    }

    public int getDurationSeconds() {
        return durationSeconds;
    }

    @Override
    public String toString() {
        if (type == SignalType.TAP) {
            return "TAP";
        }
        return type + ":" + durationSeconds;
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof SignalEvent)) return false;
        SignalEvent other = (SignalEvent) obj;
        return this.type == other.type && this.durationSeconds == other.durationSeconds;
    }

    @Override
    public int hashCode() {
        return type.hashCode() * 31 + durationSeconds;
    }
}

