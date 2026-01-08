package sdiss.evaluator;

import sdiss.model.SignalEvent;
import sdiss.model.SignalFeatures;
import sdiss.model.SignalType;

import java.util.ArrayList;
import java.util.List;

/**
 * Extracts features from a sequence of SignalEvents for rule evaluation.
 */
public class FeatureExtractor {

    /**
     * Extract all features from a signal sequence.
     */
    public static SignalFeatures extract(List<SignalEvent> events) {
        SignalFeatures features = new SignalFeatures();

        if (events == null || events.isEmpty()) {
            return features;
        }

        // Basic counts
        int tapCount = 0;
        int pauseCount = 0;
        int holdCount = 0;
        int totalPauseSeconds = 0;
        int totalHoldSeconds = 0;
        int maxPauseSeconds = 0;
        int maxHoldSeconds = 0;

        for (SignalEvent event : events) {
            switch (event.getType()) {
                case TAP:
                    tapCount++;
                    break;
                case PAUSE:
                    pauseCount++;
                    totalPauseSeconds += event.getDurationSeconds();
                    maxPauseSeconds = Math.max(maxPauseSeconds, event.getDurationSeconds());
                    break;
                case HOLD:
                    holdCount++;
                    totalHoldSeconds += event.getDurationSeconds();
                    maxHoldSeconds = Math.max(maxHoldSeconds, event.getDurationSeconds());
                    break;
            }
        }

        features.setTapCount(tapCount);
        features.setPauseCount(pauseCount);
        features.setHoldCount(holdCount);
        features.setMaxPauseSeconds(maxPauseSeconds);
        features.setMaxHoldSeconds(maxHoldSeconds);
        features.setAvgPauseSeconds(pauseCount > 0 ? (double) totalPauseSeconds / pauseCount : 0);
        features.setAvgHoldSeconds(holdCount > 0 ? (double) totalHoldSeconds / holdCount : 0);

        // Max consecutive taps
        features.setMaxConsecutiveTaps(calculateMaxConsecutiveTaps(events));

        // Alternating tap-pause pattern length
        features.setAlternatingTapPauseLength(calculateAlternatingTapPauseLength(events));

        // Repeat pattern detection
        features.setHasRepeatPattern(detectRepeatPattern(events));

        // Signal density (events per total time)
        int totalTime = totalPauseSeconds + totalHoldSeconds + tapCount; // taps count as 1 second each
        features.setSignalDensity(totalTime > 0 ? (double) events.size() / totalTime : 0);

        return features;
    }

    /**
     * Calculate the maximum number of consecutive TAPs.
     */
    private static int calculateMaxConsecutiveTaps(List<SignalEvent> events) {
        int maxConsecutive = 0;
        int currentConsecutive = 0;

        for (SignalEvent event : events) {
            if (event.getType() == SignalType.TAP) {
                currentConsecutive++;
                maxConsecutive = Math.max(maxConsecutive, currentConsecutive);
            } else {
                currentConsecutive = 0;
            }
        }

        return maxConsecutive;
    }

    /**
     * Calculate the longest alternating TAP-PAUSE pattern.
     */
    private static int calculateAlternatingTapPauseLength(List<SignalEvent> events) {
        int maxLength = 0;
        int currentLength = 0;
        SignalType expectedNext = null;

        for (SignalEvent event : events) {
            if (event.getType() == SignalType.TAP || event.getType() == SignalType.PAUSE) {
                if (expectedNext == null) {
                    // Start new pattern
                    currentLength = 1;
                    expectedNext = (event.getType() == SignalType.TAP) ? SignalType.PAUSE : SignalType.TAP;
                } else if (event.getType() == expectedNext) {
                    // Pattern continues
                    currentLength++;
                    expectedNext = (event.getType() == SignalType.TAP) ? SignalType.PAUSE : SignalType.TAP;
                } else {
                    // Pattern broken
                    maxLength = Math.max(maxLength, currentLength);
                    currentLength = 1;
                    expectedNext = (event.getType() == SignalType.TAP) ? SignalType.PAUSE : SignalType.TAP;
                }
            } else {
                // HOLD breaks the pattern
                maxLength = Math.max(maxLength, currentLength);
                currentLength = 0;
                expectedNext = null;
            }
        }

        maxLength = Math.max(maxLength, currentLength);
        return maxLength;
    }

    /**
     * Detect if there's a repeated subsequence pattern.
     * Looks for subsequences of length 2-4 that repeat at least twice.
     */
    private static boolean detectRepeatPattern(List<SignalEvent> events) {
        if (events.size() < 4) return false;

        // Try different pattern lengths (2, 3, 4)
        for (int patternLength = 2; patternLength <= 4; patternLength++) {
            if (events.size() < patternLength * 2) continue;

            // Try starting at different positions
            for (int start = 0; start <= events.size() - patternLength * 2; start++) {
                List<SignalEvent> pattern = events.subList(start, start + patternLength);

                // Check if this pattern repeats immediately after
                boolean matches = true;
                for (int i = 0; i < patternLength; i++) {
                    if (!events.get(start + patternLength + i).equals(pattern.get(i))) {
                        matches = false;
                        break;
                    }
                }

                if (matches) {
                    return true;
                }
            }
        }

        return false;
    }

    /**
     * Check if the sequence contains a specific pattern (for rule matching).
     * Pattern format: list of event types and optional duration constraints.
     */
    public static boolean containsPattern(List<SignalEvent> events,
                                         List<SignalType> patternTypes,
                                         List<Integer> minDurations) {
        if (events.size() < patternTypes.size()) return false;

        for (int i = 0; i <= events.size() - patternTypes.size(); i++) {
            boolean match = true;
            for (int j = 0; j < patternTypes.size(); j++) {
                SignalEvent event = events.get(i + j);
                if (event.getType() != patternTypes.get(j)) {
                    match = false;
                    break;
                }
                if (minDurations != null && j < minDurations.size()) {
                    if (event.getDurationSeconds() < minDurations.get(j)) {
                        match = false;
                        break;
                    }
                }
            }
            if (match) return true;
        }

        return false;
    }
}

