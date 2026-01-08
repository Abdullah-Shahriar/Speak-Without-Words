package sdiss.evaluator;

import sdiss.model.Intent;
import sdiss.model.SignalEvent;
import sdiss.model.SignalFeatures;
import sdiss.model.SignalType;

import java.util.*;

/**
 * Defines the rules for each intent and manages rule evaluation.
 */
public class IntentModel {

    // Store rules for each intent
    private final Map<Intent, List<Rule>> intentRules = new HashMap<>();
    private List<SignalEvent> currentSequence; // For pattern-based rules

    public IntentModel() {
        initializeRules();
    }

    /**
     * Set the current sequence for pattern-based rule evaluation.
     */
    public void setCurrentSequence(List<SignalEvent> sequence) {
        this.currentSequence = sequence;
    }

    /**
     * Get all rules for a specific intent.
     */
    public List<Rule> getRulesForIntent(Intent intent) {
        return intentRules.getOrDefault(intent, new ArrayList<>());
    }

    /**
     * Initialize all rules for all intents.
     */
    private void initializeRules() {
        // HELP_NOW rules
        List<Rule> helpNowRules = new ArrayList<>();
        helpNowRules.add(new SimpleRule(
            "3+ taps in a row indicates urgent burst",
            3.0,
            features -> features.getMaxConsecutiveTaps() >= 3
        ));
        helpNowRules.add(new SimpleRule(
            "Repeated pattern indicates intentional urgent signaling",
            2.0,
            features -> features.hasRepeatPattern()
        ));
        helpNowRules.add(new SimpleRule(
            "Long hold + taps indicates escalation",
            2.0,
            features -> features.getMaxHoldSeconds() >= 3 && features.getTapCount() >= 2
        ));
        helpNowRules.add(new SimpleRule(
            "High signal density indicates urgency",
            2.0,
            features -> features.getSignalDensity() >= 0.45
        ));
        intentRules.put(Intent.HELP_NOW, helpNowRules);

        // UNSAFE_TO_TALK rules
        List<Rule> unsafeToTalkRules = new ArrayList<>();
        unsafeToTalkRules.add(new SimpleRule(
            "Alternating pattern suggests covert 'can't speak' signal",
            3.0,
            features -> features.getAlternatingTapPauseLength() >= 5
        ));
        unsafeToTalkRules.add(new SimpleRule(
            "Long pauses between taps suggests constrained messaging",
            2.0,
            features -> features.getMaxPauseSeconds() >= 4 && features.getTapCount() >= 2
        ));
        unsafeToTalkRules.add(new SimpleRule(
            "Low density but repeat indicates careful hidden signaling",
            2.0,
            features -> features.getSignalDensity() < 0.35 && features.hasRepeatPattern()
        ));
        intentRules.put(Intent.UNSAFE_TO_TALK, unsafeToTalkRules);

        // CALL_ME_PRIVATELY rules
        List<Rule> callPrivatelyRules = new ArrayList<>();
        callPrivatelyRules.add(new SimpleRule(
            "Paired taps repeated indicates private-call intent",
            3.0,
            features -> features.getTapCount() >= 4 && features.getMaxConsecutiveTaps() == 2
        ));
        callPrivatelyRules.add(new PatternRule(
            "Pattern: 2 taps, long pause (>=2s), 2 taps detected",
            3.0,
            () -> detectTwoTapsPauseTwoTaps(currentSequence)
        ));
        callPrivatelyRules.add(new SimpleRule(
            "Short hold acts as delimiter/attention marker",
            1.0,
            features -> features.getMaxHoldSeconds() >= 1 && features.getMaxHoldSeconds() <= 2
        ));
        intentRules.put(Intent.CALL_ME_PRIVATELY, callPrivatelyRules);

        // NEED_ASSISTANCE_SOON rules
        List<Rule> needAssistanceRules = new ArrayList<>();
        needAssistanceRules.add(new SimpleRule(
            "Moderate taps + moderate pauses indicates non-urgent help",
            2.0,
            features -> features.getTapCount() >= 2 && features.getTapCount() <= 5 &&
                       features.getMaxPauseSeconds() >= 2 && features.getMaxPauseSeconds() <= 4
        ));
        needAssistanceRules.add(new SimpleRule(
            "Repeated pattern suggests intentional signaling",
            1.0,
            features -> features.hasRepeatPattern()
        ));
        needAssistanceRules.add(new SimpleRule(
            "Moderate signal density",
            1.0,
            features -> features.getSignalDensity() >= 0.30 && features.getSignalDensity() <= 0.45
        ));
        intentRules.put(Intent.NEED_ASSISTANCE_SOON, needAssistanceRules);

        // ALL_CLEAR rules
        List<Rule> allClearRules = new ArrayList<>();
        allClearRules.add(new SimpleRule(
            "Single tap + long pause implies 'all clear / no action'",
            3.0,
            features -> features.getTapCount() == 1 && features.getMaxPauseSeconds() >= 5
        ));
        allClearRules.add(new SimpleRule(
            "Very low activity indicates calm state",
            2.0,
            features -> features.getTapCount() <= 2 && features.getSignalDensity() < 0.25
        ));
        intentRules.put(Intent.ALL_CLEAR, allClearRules);

        // TEST_SIGNAL rules
        List<Rule> testSignalRules = new ArrayList<>();
        testSignalRules.add(new PatternRule(
            "Known test signal pattern detected",
            4.0,
            () -> detectTestSignalPattern(currentSequence)
        ));
        intentRules.put(Intent.TEST_SIGNAL, testSignalRules);
    }

    /**
     * Detect pattern: TAP TAP PAUSE:>=2 TAP TAP
     */
    private boolean detectTwoTapsPauseTwoTaps(List<SignalEvent> events) {
        if (events == null || events.size() < 5) return false;

        for (int i = 0; i <= events.size() - 5; i++) {
            if (events.get(i).getType() == SignalType.TAP &&
                events.get(i + 1).getType() == SignalType.TAP &&
                events.get(i + 2).getType() == SignalType.PAUSE &&
                events.get(i + 2).getDurationSeconds() >= 2 &&
                events.get(i + 3).getType() == SignalType.TAP &&
                events.get(i + 4).getType() == SignalType.TAP) {
                return true;
            }
        }
        return false;
    }

    /**
     * Detect test signal patterns: TAP PAUSE:1 TAP or HOLD:1 PAUSE:1 TAP
     */
    private boolean detectTestSignalPattern(List<SignalEvent> events) {
        if (events == null) return false;

        // Exact match for TAP PAUSE:1 TAP
        if (events.size() == 3) {
            if (events.get(0).getType() == SignalType.TAP &&
                events.get(1).getType() == SignalType.PAUSE &&
                events.get(1).getDurationSeconds() == 1 &&
                events.get(2).getType() == SignalType.TAP) {
                return true;
            }

            // HOLD:1 PAUSE:1 TAP
            if (events.get(0).getType() == SignalType.HOLD &&
                events.get(0).getDurationSeconds() == 1 &&
                events.get(1).getType() == SignalType.PAUSE &&
                events.get(1).getDurationSeconds() == 1 &&
                events.get(2).getType() == SignalType.TAP) {
                return true;
            }
        }

        return false;
    }

    /**
     * Simple rule implementation using a condition lambda.
     */
    private static class SimpleRule implements Rule {
        private final String name;
        private final double points;
        private final RuleCondition condition;
        private boolean lastMatched = false;

        interface RuleCondition {
            boolean test(SignalFeatures features);
        }

        SimpleRule(String name, double points, RuleCondition condition) {
            this.name = name;
            this.points = points;
            this.condition = condition;
        }

        @Override
        public double evaluate(SignalFeatures features) {
            lastMatched = condition.test(features);
            return lastMatched ? points : 0.0;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public String getExplanation() {
            return name + " (+" + (int)points + " pts)";
        }

        @Override
        public boolean matched() {
            return lastMatched;
        }
    }

    /**
     * Pattern-based rule that checks the actual sequence.
     */
    private static class PatternRule implements Rule {
        private final String name;
        private final double points;
        private final PatternCondition condition;
        private boolean lastMatched = false;

        interface PatternCondition {
            boolean test();
        }

        PatternRule(String name, double points, PatternCondition condition) {
            this.name = name;
            this.points = points;
            this.condition = condition;
        }

        @Override
        public double evaluate(SignalFeatures features) {
            lastMatched = condition.test();
            return lastMatched ? points : 0.0;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public String getExplanation() {
            return name + " (+" + (int)points + " pts)";
        }

        @Override
        public boolean matched() {
            return lastMatched;
        }
    }
}

