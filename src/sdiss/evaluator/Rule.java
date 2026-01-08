package sdiss.evaluator;

import sdiss.model.SignalFeatures;

/**
 * Interface for a rule that evaluates signal features.
 * Each rule can check conditions and award points with an explanation.
 */
public interface Rule {

    /**
     * Evaluate this rule against the given features.
     * @param features The extracted signal features
     * @return Points awarded (0 if rule doesn't match)
     */
    double evaluate(SignalFeatures features);

    /**
     * Get the name/description of this rule.
     */
    String getName();

    /**
     * Get an explanation of why this rule triggered (or why it didn't).
     */
    String getExplanation();

    /**
     * Check if this rule matched on the last evaluation.
     */
    boolean matched();
}


