package sdiss.input;

import sdiss.model.SignalEvent;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.util.List;

/**
 * Real-time keyboard input handler that captures actual spacebar keystrokes.
 * Opens a window to capture key events without needing ENTER.
 */
public class ConsoleKeyboardInput {

    private final KeyboardRecorder recorder;
    private JFrame frame;
    private JTextArea displayArea;
    private volatile boolean recording = false;
    private volatile boolean finished = false;
    private KeyEventDispatcher keyDispatcher;

    public ConsoleKeyboardInput() {
        this.recorder = new KeyboardRecorder();
    }

    /**
     * Capture keyboard input with real keystroke detection.
     */
    public List<SignalEvent> captureInput() {
        System.out.println("\n╔═══════════════════════════════════════════════════════╗");
        System.out.println("║           KEYBOARD INPUT MODE (SPACEBAR)              ║");
        System.out.println("╚═══════════════════════════════════════════════════════╝");
        System.out.println();
        System.out.println("A window will open to capture your spacebar presses.");
        System.out.println();
        System.out.println("Instructions:");
        System.out.println("  • Press SPACEBAR - Quick press = TAP, Long press = HOLD");
        System.out.println("  • System auto-detects pauses between presses");
        System.out.println("  • Press ENTER when done to submit pattern");
        System.out.println();
        System.out.println("Opening keyboard capture window...");

        try {
            // Open window for key capture
            openCaptureWindow();

            // Wait for user to finish
            while (!finished) {
                Thread.sleep(100);
            }

            recorder.stopRecording();
            List<SignalEvent> events = recorder.processEvents();

            if (!events.isEmpty()) {
                System.out.println("\n✓ Recording complete!");
                System.out.println("✓ " + recorder.getRecordingSummary());
            } else {
                System.out.println("\n⚠ No input recorded.");
            }

            return events;

        } catch (Exception e) {
            System.out.println("\n❌ Error during recording: " + e.getMessage());
            e.printStackTrace();
            return List.of();
        }
    }

    /**
     * Opens a window to capture spacebar keystrokes in real-time.
     */
    private void openCaptureWindow() {
        SwingUtilities.invokeLater(() -> {
            frame = new JFrame("SWW - Press SPACEBAR (ENTER to finish)");
            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            frame.setSize(600, 400);
            frame.setLocationRelativeTo(null);
            frame.setAlwaysOnTop(true);

            // Display area for feedback
            displayArea = new JTextArea();
            displayArea.setEditable(false);
            displayArea.setFocusable(false); // CRITICAL: Don't let text area steal focus!
            displayArea.setFont(new Font("Monospaced", Font.BOLD, 14));
            displayArea.setBackground(Color.BLACK);
            displayArea.setForeground(Color.GREEN);
            displayArea.setMargin(new Insets(10, 10, 10, 10));
            displayArea.setText("═══════════════════════════════════════════════════\n" +
                              "        PRESS SPACEBAR TO CREATE PATTERNS\n" +
                              "═══════════════════════════════════════════════════\n\n" +
                              "Quick press (< 0.3s)  → TAP\n" +
                              "Long press (≥ 0.3s)   → HOLD\n" +
                              "Wait between presses  → PAUSE (auto-detected)\n\n" +
                              "Press ENTER when done.\n\n" +
                              "═══════════════════════════════════════════════════\n" +
                              "Recording... Start pressing SPACEBAR now!\n\n");

            JScrollPane scrollPane = new JScrollPane(displayArea);
            scrollPane.setFocusable(false); // Don't let scroll pane steal focus either!
            frame.add(scrollPane);

            // Create and add global key event dispatcher
            keyDispatcher = new KeyEventDispatcher() {
                private long pressTime = 0;
                private boolean spacePressed = false;

                public boolean dispatchKeyEvent(KeyEvent e) {
                    // Only process if our window is active
                    if (frame == null || !frame.isActive()) {
                        return false;
                    }

                    if (e.getID() == KeyEvent.KEY_PRESSED) {
                        System.out.println("[DEBUG] Key pressed: " + KeyEvent.getKeyText(e.getKeyCode()));

                        if (e.getKeyCode() == KeyEvent.VK_SPACE && !spacePressed) {
                            spacePressed = true;
                            pressTime = System.currentTimeMillis();

                            if (!recording) {
                                recorder.startRecording();
                                recording = true;
                                System.out.println("[DEBUG] Recording started");
                            }

                            recorder.recordPress(pressTime);
                            appendToDisplay("▼ PRESS... ");
                            System.out.println("[DEBUG] SPACE pressed at " + pressTime);
                            return true; // Consume the event

                        } else if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                            // Finish recording
                            appendToDisplay("\n✓ Recording complete! Closing window...\n");
                            System.out.println("[DEBUG] ENTER pressed - finishing");
                            finished = true;

                            // Remove this dispatcher
                            KeyboardFocusManager.getCurrentKeyboardFocusManager().removeKeyEventDispatcher(this);

                            SwingUtilities.invokeLater(() -> frame.dispose());
                            return true; // Consume the event
                        }

                    } else if (e.getID() == KeyEvent.KEY_RELEASED) {
                        System.out.println("[DEBUG] Key released: " + KeyEvent.getKeyText(e.getKeyCode()));

                        if (e.getKeyCode() == KeyEvent.VK_SPACE && spacePressed) {
                            spacePressed = false;
                            long releaseTime = System.currentTimeMillis();
                            long duration = releaseTime - pressTime;

                            recorder.recordRelease(releaseTime);

                            if (duration < 300) {
                                appendToDisplay("→ TAP\n");
                                System.out.println("[DEBUG] TAP detected (duration: " + duration + "ms)");
                            } else {
                                int seconds = (int) Math.round(duration / 1000.0);
                                appendToDisplay("→ HOLD:" + seconds + "s\n");
                                System.out.println("[DEBUG] HOLD detected (duration: " + duration + "ms)");
                            }
                            return true; // Consume the event
                        }
                    }

                    return false; // Don't consume other events
                }
            };

            KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(keyDispatcher);

            frame.setFocusableWindowState(true);
            frame.setFocusable(true);
            frame.setVisible(true);
            frame.toFront();
            frame.requestFocus();

            System.out.println("[DEBUG] Window opened and ready for input");
            System.out.println("[DEBUG] Window active: " + frame.isActive());
            System.out.println("[DEBUG] Window focused: " + frame.isFocused());
        });
    }

    /**
     * Append text to the display area.
     */
    private void appendToDisplay(String text) {
        SwingUtilities.invokeLater(() -> {
            displayArea.append(text);
            displayArea.setCaretPosition(displayArea.getDocument().getLength());
        });
    }
}

