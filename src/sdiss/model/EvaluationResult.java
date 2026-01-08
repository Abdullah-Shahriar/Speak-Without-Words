package sdiss.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Contains the complete evaluation result including intent, urgency, confidence, and explanations.
 */
public class EvaluationResult {
    private final Intent predictedIntent;
    private final Urgency urgency;
    private final int confidence; // 0-100
    private final SignalFeatures features;
    private final List<String> explanations;
    private final Mode mode;

    public EvaluationResult(Intent predictedIntent, Urgency urgency, int confidence,
                           SignalFeatures features, List<String> explanations, Mode mode) {
        this.predictedIntent = predictedIntent;
        this.urgency = urgency;
        this.confidence = confidence;
        this.features = features;
        this.explanations = new ArrayList<>(explanations);
        this.mode = mode;
    }

    public Intent getPredictedIntent() { return predictedIntent; }
    public Urgency getUrgency() { return urgency; }
    public int getConfidence() { return confidence; }
    public SignalFeatures getFeatures() { return features; }
    public List<String> getExplanations() { return new ArrayList<>(explanations); }
    public Mode getMode() { return mode; }

    /**
     * Format the result for console display.
     */
    public String formatOutput(boolean showExplanations) {
        StringBuilder sb = new StringBuilder();
        sb.append("\n═══════════════════════════════════════════════════════════\n");
        sb.append("                    EVALUATION RESULT                     \n");
        sb.append("═══════════════════════════════════════════════════════════\n\n");

        sb.append("Mode: ").append(mode).append("\n\n");

        sb.append("Input Summary:\n");
        sb.append("  • Total Taps: ").append(features.getTapCount()).append("\n");
        sb.append("  • Max Consecutive Taps: ").append(features.getMaxConsecutiveTaps()).append("\n");
        sb.append("  • Pauses: ").append(features.getPauseCount()).append("\n");
        sb.append("  • Max Pause: ").append(features.getMaxPauseSeconds()).append("s\n");
        sb.append("  • Holds: ").append(features.getHoldCount()).append("\n");
        sb.append("  • Max Hold: ").append(features.getMaxHoldSeconds()).append("s\n");
        sb.append("  • Repeat Pattern Detected: ").append(features.hasRepeatPattern() ? "Yes" : "No").append("\n\n");

        sb.append("───────────────────────────────────────────────────────────\n\n");

        sb.append("Predicted Intent: ").append(predictedIntent).append("\n");
        sb.append("  → ").append(predictedIntent.getDescription()).append("\n\n");

        sb.append("Urgency: ").append(urgency).append("\n");
        sb.append("  → ").append(urgency.getDescription()).append("\n\n");

        sb.append("Confidence: ").append(confidence).append("%\n\n");

        if (showExplanations && !explanations.isEmpty()) {
            sb.append("───────────────────────────────────────────────────────────\n");
            sb.append("Explanation (Top Triggered Rules):\n\n");
            for (String explanation : explanations) {
                sb.append("  ✓ ").append(explanation).append("\n");
            }
            sb.append("\n");
        }

        sb.append("═══════════════════════════════════════════════════════════\n");
        sb.append("⚠️  SAFETY DISCLAIMER\n");
        sb.append("═══════════════════════════════════════════════════════════\n");
        sb.append("This tool is a demo decision-support interpreter.\n");
        sb.append("In real emergencies, contact local emergency services:\n");
        sb.append("  • USA: 911  • Europe: 112  • UK: 999\n");
        sb.append("═══════════════════════════════════════════════════════════\n\n");

        return sb.toString();
    }
}

