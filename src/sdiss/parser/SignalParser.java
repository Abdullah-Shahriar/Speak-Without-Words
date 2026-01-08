package sdiss.parser;

import sdiss.model.SignalEvent;
import sdiss.model.SignalType;

import java.util.ArrayList;
import java.util.List;

/**
 * Parses signal input strings into structured SignalEvent sequences.
 *
 * Supported syntax:
 * - TAP (single tap)
 * - TAPxN (N taps, e.g., TAPx3)
 * - PAUSE:S (pause for S seconds)
 * - HOLD:S (hold for S seconds)
 *
 * Tokens can be separated by spaces or commas.
 */
public class SignalParser {

    private static final int MAX_DURATION = 30; // Maximum allowed duration in seconds

    /**
     * Parse an input line into a list of SignalEvents.
     * @param input The input string
     * @return List of parsed SignalEvents
     * @throws IllegalArgumentException if parsing fails
     */
    public static List<SignalEvent> parse(String input) throws IllegalArgumentException {
        if (input == null || input.trim().isEmpty()) {
            throw new IllegalArgumentException("Input cannot be empty");
        }

        List<SignalEvent> events = new ArrayList<>();

        // Split by spaces or commas, then trim
        String[] tokens = input.split("[,\\s]+");

        for (String token : tokens) {
            token = token.trim().toUpperCase();
            if (token.isEmpty()) continue;

            try {
                if (token.equals("TAP")) {
                    // Single tap
                    events.add(new SignalEvent(SignalType.TAP, 1));

                } else if (token.startsWith("TAPX")) {
                    // Multiple taps (TAPxN)
                    String countStr = token.substring(4);
                    int count = Integer.parseInt(countStr);
                    if (count <= 0 || count > 100) {
                        throw new IllegalArgumentException("TAP count must be between 1 and 100");
                    }
                    for (int i = 0; i < count; i++) {
                        events.add(new SignalEvent(SignalType.TAP, 1));
                    }

                } else if (token.startsWith("PAUSE:")) {
                    // Pause with duration
                    String durationStr = token.substring(6);
                    int duration = Integer.parseInt(durationStr);
                    if (duration <= 0) {
                        throw new IllegalArgumentException("PAUSE duration must be positive");
                    }
                    if (duration > MAX_DURATION) {
                        System.out.println("Warning: PAUSE duration " + duration +
                                         "s exceeds max, clamping to " + MAX_DURATION + "s");
                        duration = MAX_DURATION;
                    }
                    events.add(new SignalEvent(SignalType.PAUSE, duration));

                } else if (token.startsWith("HOLD:")) {
                    // Hold with duration
                    String durationStr = token.substring(5);
                    int duration = Integer.parseInt(durationStr);
                    if (duration <= 0) {
                        throw new IllegalArgumentException("HOLD duration must be positive");
                    }
                    if (duration > MAX_DURATION) {
                        System.out.println("Warning: HOLD duration " + duration +
                                         "s exceeds max, clamping to " + MAX_DURATION + "s");
                        duration = MAX_DURATION;
                    }
                    events.add(new SignalEvent(SignalType.HOLD, duration));

                } else {
                    throw new IllegalArgumentException("Unknown token: " + token);
                }

            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Invalid number format in token: " + token);
            }
        }

        if (events.isEmpty()) {
            throw new IllegalArgumentException("No valid signal events found in input");
        }

        return events;
    }

    /**
     * Format a sequence of events back into a readable string.
     */
    public static String formatSequence(List<SignalEvent> events) {
        if (events == null || events.isEmpty()) {
            return "(empty)";
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < events.size(); i++) {
            if (i > 0) sb.append(" ");
            sb.append(events.get(i).toString());
        }
        return sb.toString();
    }
}

