package sdiss.evaluator;

import sdiss.model.*;

import java.util.*;

/**
 * Main evaluation engine that scores intents, applies mode multipliers,
 * computes confidence, and produces the final evaluation result.
 */
public class Evaluator {

    private final IntentModel model;

    public Evaluator() {
        this.model = new IntentModel();
    }

    /**
     * Evaluate a signal sequence and return the result.
     *
     * @param events The parsed signal events
     * @param mode The operating mode
     * @return Complete evaluation result
     */
    public EvaluationResult evaluate(List<SignalEvent> events, Mode mode) {
        // Extract features
        SignalFeatures features = FeatureExtractor.extract(events);

        // Set current sequence for pattern-based rules
        model.setCurrentSequence(events);

        // Score each intent
        Map<Intent, Double> scores = new HashMap<>();
        Map<Intent, List<Rule>> triggeredRules = new HashMap<>();

        for (Intent intent : Intent.values()) {
            double score = 0.0;
            List<Rule> rules = model.getRulesForIntent(intent);
            List<Rule> triggered = new ArrayList<>();

            for (Rule rule : rules) {
                double points = rule.evaluate(features);
                if (points > 0) {
                    score += points;
                    triggered.add(rule);
                }
            }

            // Apply mode multiplier
            score *= mode.getMultiplier(intent);

            scores.put(intent, score);
            triggeredRules.put(intent, triggered);
        }

        // Find best intent
        Intent bestIntent = Intent.TEST_SIGNAL;
        double bestScore = 0.0;
        double totalScore = 0.0;

        for (Map.Entry<Intent, Double> entry : scores.entrySet()) {
            double score = entry.getValue();
            totalScore += score;
            if (score > bestScore) {
                bestScore = score;
                bestIntent = entry.getKey();
            }
        }

        // Calculate confidence
        int confidence = calculateConfidence(bestScore, totalScore);

        // Determine urgency
        Urgency urgency = determineUrgency(bestIntent, bestScore, confidence);

        // Build explanation from triggered rules
        List<String> explanations = buildExplanations(bestIntent, triggeredRules.get(bestIntent));

        return new EvaluationResult(bestIntent, urgency, confidence, features, explanations, mode);
    }

    /**
     * Calculate confidence score (0-100).
     */
    private int calculateConfidence(double bestScore, double totalScore) {
        if (totalScore <= 0) {
            return 0;
        }

        double confidence = (bestScore / Math.max(totalScore, 1.0)) * 100.0;

        // Clamp to 0-100
        confidence = Math.max(0, Math.min(100, confidence));

        return (int) Math.round(confidence);
    }

    /**
     * Determine urgency level based on intent, score, and confidence.
     */
    private Urgency determineUrgency(Intent intent, double bestScore, int confidence) {
        // Low score always means uncertain
        if (bestScore < 3.0) {
            return Urgency.UNCERTAIN;
        }

        // High urgency intents with good confidence
        if (intent.isHighUrgencyIntent() && confidence >= 55) {
            return Urgency.URGENT;
        }

        // Low confidence means uncertain
        if (confidence < 45) {
            return Urgency.UNCERTAIN;
        }

        // For high urgency intents with lower confidence
        if (intent.isHighUrgencyIntent()) {
            return Urgency.URGENT;
        }

        // Normal for everything else
        return Urgency.NORMAL;
    }

    /**
     * Build explanation list from triggered rules (top 3).
     */
    private List<String> buildExplanations(Intent intent, List<Rule> triggeredRules) {
        List<String> explanations = new ArrayList<>();

        if (triggeredRules == null || triggeredRules.isEmpty()) {
            explanations.add("No specific rules matched for " + intent);
            return explanations;
        }

        // Take top 3 triggered rules
        int count = Math.min(3, triggeredRules.size());
        for (int i = 0; i < count; i++) {
            explanations.add(triggeredRules.get(i).getExplanation());
        }

        return explanations;
    }
}

