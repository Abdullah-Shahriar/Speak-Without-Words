package sdiss.model;

/**
 * Extracted features from a signal sequence used for rule evaluation.
 */
public class SignalFeatures {
    private int tapCount;
    private int maxConsecutiveTaps;
    private int pauseCount;
    private int maxPauseSeconds;
    private double avgPauseSeconds;
    private int holdCount;
    private int maxHoldSeconds;
    private double avgHoldSeconds;
    private int alternatingTapPauseLength;
    private boolean hasRepeatPattern;
    private double signalDensity;

    // Getters and setters
    public int getTapCount() { return tapCount; }
    public void setTapCount(int tapCount) { this.tapCount = tapCount; }

    public int getMaxConsecutiveTaps() { return maxConsecutiveTaps; }
    public void setMaxConsecutiveTaps(int maxConsecutiveTaps) {
        this.maxConsecutiveTaps = maxConsecutiveTaps;
    }

    public int getPauseCount() { return pauseCount; }
    public void setPauseCount(int pauseCount) { this.pauseCount = pauseCount; }

    public int getMaxPauseSeconds() { return maxPauseSeconds; }
    public void setMaxPauseSeconds(int maxPauseSeconds) {
        this.maxPauseSeconds = maxPauseSeconds;
    }

    public double getAvgPauseSeconds() { return avgPauseSeconds; }
    public void setAvgPauseSeconds(double avgPauseSeconds) {
        this.avgPauseSeconds = avgPauseSeconds;
    }

    public int getHoldCount() { return holdCount; }
    public void setHoldCount(int holdCount) { this.holdCount = holdCount; }

    public int getMaxHoldSeconds() { return maxHoldSeconds; }
    public void setMaxHoldSeconds(int maxHoldSeconds) {
        this.maxHoldSeconds = maxHoldSeconds;
    }

    public double getAvgHoldSeconds() { return avgHoldSeconds; }
    public void setAvgHoldSeconds(double avgHoldSeconds) {
        this.avgHoldSeconds = avgHoldSeconds;
    }

    public int getAlternatingTapPauseLength() { return alternatingTapPauseLength; }
    public void setAlternatingTapPauseLength(int alternatingTapPauseLength) {
        this.alternatingTapPauseLength = alternatingTapPauseLength;
    }

    public boolean hasRepeatPattern() { return hasRepeatPattern; }
    public void setHasRepeatPattern(boolean hasRepeatPattern) {
        this.hasRepeatPattern = hasRepeatPattern;
    }

    public double getSignalDensity() { return signalDensity; }
    public void setSignalDensity(double signalDensity) {
        this.signalDensity = signalDensity;
    }

    @Override
    public String toString() {
        return String.format(
            "Taps=%d, MaxConsec=%d, Pauses=%d, MaxPause=%ds, Holds=%d, MaxHold=%ds, " +
            "AltPattern=%d, Repeat=%s, Density=%.2f",
            tapCount, maxConsecutiveTaps, pauseCount, maxPauseSeconds,
            holdCount, maxHoldSeconds, alternatingTapPauseLength,
            hasRepeatPattern, signalDensity
        );
    }
}

