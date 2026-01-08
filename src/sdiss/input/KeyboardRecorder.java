package sdiss.input;

import sdiss.model.SignalEvent;
import sdiss.model.SignalType;

import java.util.ArrayList;
import java.util.List;

/**
 * Records keyboard input timing to detect TAP, HOLD, and PAUSE patterns.
 *
 * Thresholds:
 * - TAP: Space held less than 300ms
 * - HOLD: Space held 300ms or more
 * - PAUSE: Gap between releases 1000ms or more (auto-detected)
 */
public class KeyboardRecorder {

    // Timing thresholds (in milliseconds)
    private static final long TAP_THRESHOLD_MS = 300;      // less than 300ms = TAP
    private static final long HOLD_THRESHOLD_MS = 300;     // 300ms or more = HOLD
    private static final long PAUSE_THRESHOLD_MS = 1000;   // 1000ms or more gap = PAUSE

    // Recording state
    private List<KeyEvent> keyEvents;
    private long recordingStartTime;
    private boolean isRecording;

    /**
     * Represents a single key press or release event.
     */
    private static class KeyEvent {
        final long timestamp;
        final boolean isPress;  // true = press, false = release

        KeyEvent(long timestamp, boolean isPress) {
            this.timestamp = timestamp;
            this.isPress = isPress;
        }
    }

    public KeyboardRecorder() {
        this.keyEvents = new ArrayList<>();
        this.isRecording = false;
    }

    /**
     * Start recording keyboard input.
     */
    public void startRecording() {
        keyEvents.clear();
        recordingStartTime = System.currentTimeMillis();
        isRecording = true;
    }

    /**
     * Stop recording and process the events.
     */
    public void stopRecording() {
        isRecording = false;
    }

    /**
     * Record a key press event.
     */
    public void recordPress(long timestamp) {
        if (isRecording) {
            keyEvents.add(new KeyEvent(timestamp, true));
        }
    }

    /**
     * Record a key release event.
     */
    public void recordRelease(long timestamp) {
        if (isRecording) {
            keyEvents.add(new KeyEvent(timestamp, false));
        }
    }

    /**
     * Process recorded events into signal sequence.
     */
    public List<SignalEvent> processEvents() {
        List<SignalEvent> signals = new ArrayList<>();

        if (keyEvents.isEmpty()) {
            return signals;
        }

        // Process paired press and release events
        Long pressTime = null;
        Long lastReleaseTime = null;

        for (KeyEvent event : keyEvents) {
            if (event.isPress) {
                // Check for pause before this press
                if (lastReleaseTime != null && pressTime == null) {
                    long gap = event.timestamp - lastReleaseTime;
                    if (gap >= PAUSE_THRESHOLD_MS) {
                        int pauseSeconds = (int) Math.round(gap / 1000.0);
                        if (pauseSeconds > 0) {
                            signals.add(new SignalEvent(SignalType.PAUSE, pauseSeconds));
                        }
                    }
                }

                pressTime = event.timestamp;

            } else { // Release
                if (pressTime != null) {
                    long duration = event.timestamp - pressTime;

                    if (duration < TAP_THRESHOLD_MS) {
                        // Short press = TAP
                        signals.add(new SignalEvent(SignalType.TAP, 1));
                    } else {
                        // Long press = HOLD
                        int holdSeconds = Math.max(1, (int) Math.round(duration / 1000.0));
                        signals.add(new SignalEvent(SignalType.HOLD, holdSeconds));
                    }

                    lastReleaseTime = event.timestamp;
                    pressTime = null;
                }
            }
        }

        return signals;
    }

    /**
     * Get summary of current recording.
     */
    public String getRecordingSummary() {
        if (keyEvents.isEmpty()) {
            return "No input recorded";
        }

        int pressCount = 0;
        for (KeyEvent event : keyEvents) {
            if (event.isPress) {
                pressCount++;
            }
        }

        long duration = 0;
        if (!keyEvents.isEmpty()) {
            duration = keyEvents.get(keyEvents.size() - 1).timestamp - recordingStartTime;
        }

        return String.format("%d spacebar presses recorded over %.1f seconds",
                           pressCount, duration / 1000.0);
    }

    public boolean isRecording() {
        return isRecording;
    }

    public int getEventCount() {
        return keyEvents.size();
    }
}

