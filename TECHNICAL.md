# SDISS - Technical Documentation

## Architecture Overview

### Design Philosophy
SDISS follows a **layered architecture** with clear separation of concerns:

```
┌─────────────────────────────────────┐
│         Presentation Layer          │
│         (ConsoleUI.java)            │
├─────────────────────────────────────┤
│         Application Layer           │
│        (Evaluator.java)             │
├─────────────────────────────────────┤
│         Business Logic Layer        │
│  (IntentModel, FeatureExtractor)    │
├─────────────────────────────────────┤
│         Data/Model Layer            │
│  (Intent, Mode, SignalEvent, etc.)  │
├─────────────────────────────────────┤
│         Utility Layer               │
│       (SignalParser.java)           │
└─────────────────────────────────────┘
```

---

## Component Details

### 1. Model Layer (sdiss.model)

#### Intent.java
```java
public enum Intent {
    HELP_NOW,              // High urgency
    UNSAFE_TO_TALK,        // High urgency
    CALL_ME_PRIVATELY,     // Medium urgency
    NEED_ASSISTANCE_SOON,  // Medium urgency
    ALL_CLEAR,             // Normal
    TEST_SIGNAL            // Normal
}
```
- Represents the 6 interpretable intents
- Each has a description and urgency classification
- `isHighUrgencyIntent()` method for urgency logic

#### Mode.java
```java
public enum Mode {
    HOSPITAL,
    FACTORY,
    PUBLIC_LOW_DETECTION
}
```
- Operating contexts that modify rule weights
- `getMultiplier(Intent)` returns mode-specific multipliers
- Implements Strategy Pattern for context-aware scoring

#### Urgency.java
```java
public enum Urgency {
    URGENT,    // Immediate attention required
    UNCERTAIN, // Ambiguous signal
    NORMAL     // Routine communication
}
```

#### SignalType.java
```java
public enum SignalType {
    TAP,    // Short tap/click
    PAUSE,  // Wait period
    HOLD    // Sustained press
}
```

#### SignalEvent.java
- Represents a single event in the sequence
- Fields: `SignalType type`, `int durationSeconds`
- Immutable with proper `equals()` and `hashCode()`

#### SignalFeatures.java
- Container for extracted features
- 11 different features computed from signal sequence
- Used by rules for pattern matching

#### EvaluationResult.java
- Final output of evaluation process
- Contains: intent, urgency, confidence, features, explanations
- `formatOutput()` method produces formatted console display

---

### 2. Parser Layer (sdiss.parser)

#### SignalParser.java
**Responsibility:** Convert text input into structured SignalEvent list

**Supported Syntax:**
- `TAP` → Single tap event
- `TAPxN` → N consecutive tap events
- `PAUSE:S` → Pause event with S seconds duration
- `HOLD:S` → Hold event with S seconds duration

**Validation:**
- Rejects unknown tokens
- Ensures durations are positive integers
- Clamps durations > 30 seconds with warning
- Never crashes on bad input

**Key Methods:**
```java
public static List<SignalEvent> parse(String input)
public static String formatSequence(List<SignalEvent> events)
```

---

### 3. Evaluator Layer (sdiss.evaluator)

#### Rule.java (Interface)
```java
public interface Rule {
    double evaluate(SignalFeatures features);
    String getName();
    String getExplanation();
    boolean matched();
}
```
- Contract for all rule implementations
- Enables polymorphic rule evaluation
- Supports explanation generation

#### FeatureExtractor.java
**Responsibility:** Compute features from signal sequence

**Extracted Features:**
1. `tapCount` - Total number of taps
2. `maxConsecutiveTaps` - Longest run of consecutive taps
3. `pauseCount` - Number of pause events
4. `maxPauseSeconds` - Longest pause duration
5. `avgPauseSeconds` - Average pause duration
6. `holdCount` - Number of hold events
7. `maxHoldSeconds` - Longest hold duration
8. `avgHoldSeconds` - Average hold duration
9. `alternatingTapPauseLength` - Longest alternating TAP-PAUSE sequence
10. `hasRepeatPattern` - Boolean for detected repetition (length 2-4)
11. `signalDensity` - Events per estimated total time

**Algorithms:**
- **Consecutive Taps:** Single pass with counter
- **Alternating Pattern:** State machine tracking expected next type
- **Repeat Detection:** Sliding window comparing subsequences
- **Density:** Total events / (pauses + holds + taps as 1s each)

#### IntentModel.java
**Responsibility:** Define and manage rules for each intent

**Rule Sets:**

**HELP_NOW (4 rules):**
1. Max consecutive taps ≥ 3 → +3 pts
2. Has repeat pattern → +2 pts
3. Max hold ≥ 3s AND taps ≥ 2 → +2 pts
4. Signal density ≥ 0.45 → +2 pts

**UNSAFE_TO_TALK (3 rules):**
1. Alternating pattern length ≥ 5 → +3 pts
2. Max pause ≥ 4s AND taps ≥ 2 → +2 pts
3. Density < 0.35 AND repeat pattern → +2 pts

**CALL_ME_PRIVATELY (3 rules):**
1. Taps ≥ 4 AND max consecutive = 2 → +3 pts
2. Pattern: TAP TAP PAUSE:≥2 TAP TAP → +3 pts
3. Max hold in [1..2] → +1 pt

**NEED_ASSISTANCE_SOON (3 rules):**
1. Taps in [2..5] AND max pause in [2..4] → +2 pts
2. Has repeat pattern → +1 pt
3. Density in [0.30..0.45] → +1 pt

**ALL_CLEAR (2 rules):**
1. Taps = 1 AND max pause ≥ 5 → +3 pts
2. Taps ≤ 2 AND density < 0.25 → +2 pts

**TEST_SIGNAL (1 rule):**
1. Exact pattern match for known test signals → +4 pts

**Implementation:**
- Uses lambda-based `SimpleRule` for feature conditions
- Uses `PatternRule` for sequence-specific patterns
- Rules stored in `Map<Intent, List<Rule>>`

#### Evaluator.java
**Responsibility:** Orchestrate evaluation process

**Process Flow:**
1. Extract features from signal sequence
2. For each intent:
   - Evaluate all rules
   - Sum points from matched rules
   - Apply mode multiplier
3. Find best scoring intent
4. Calculate confidence: `(bestScore / totalScore) * 100`
5. Determine urgency based on intent type, score, and confidence
6. Build explanation from top 3 triggered rules
7. Return EvaluationResult

**Confidence Calculation:**
```
confidence = (bestScore / max(totalScore, 1.0)) * 100
clamp to [0, 100]
```

**Urgency Logic:**
```
if bestScore < 3.0:
    return UNCERTAIN
if intent.isHighUrgency() AND confidence >= 55:
    return URGENT
if confidence < 45:
    return UNCERTAIN
if intent.isHighUrgency():
    return URGENT
else:
    return NORMAL
```

---

### 4. UI Layer (sdiss.ui)

#### ConsoleUI.java
**Responsibility:** User interaction and I/O handling

**Features:**
- Interactive menu loop
- Mode selection
- Manual input with validation
- File loading with error handling
- Built-in sample scenarios
- Explanation toggle
- About/theme information

**Error Handling:**
- Graceful parse error messages
- File I/O exception handling
- Invalid choice notifications
- Never crashes, always re-prompts

---

## Data Flow

### Typical Evaluation Flow

```
User Input: "TAP TAP TAP PAUSE:1 TAP TAP TAP"
     ↓
SignalParser.parse()
     ↓
List<SignalEvent>: [TAP, TAP, TAP, PAUSE:1, TAP, TAP, TAP]
     ↓
FeatureExtractor.extract()
     ↓
SignalFeatures: {tapCount=6, maxConsec=3, density=0.88, ...}
     ↓
Evaluator.evaluate()
     ↓
For each Intent:
  - IntentModel.getRulesForIntent()
  - Rule.evaluate(features)
  - Sum points * mode multiplier
     ↓
Score Map: {HELP_NOW: 8.05, UNSAFE_TO_TALK: 0, ...}
     ↓
Find best: HELP_NOW
Calculate confidence: 100%
Determine urgency: URGENT
     ↓
EvaluationResult
     ↓
ConsoleUI.formatOutput()
     ↓
Display to user
```

---

## Mode Multipliers Table

| Intent                  | Hospital | Factory | Public/Low-Det |
|------------------------|----------|---------|----------------|
| HELP_NOW               | 1.15     | 1.20    | 0.95           |
| UNSAFE_TO_TALK         | 1.00     | 0.95    | 1.20           |
| CALL_ME_PRIVATELY      | 0.95     | 1.00    | 1.10           |
| NEED_ASSISTANCE_SOON   | 1.10     | 1.00    | 1.05           |
| ALL_CLEAR              | 1.00     | 0.95    | 1.00           |
| TEST_SIGNAL            | 1.00     | 1.00    | 1.00           |

**Rationale:**
- **Hospital:** Prioritizes patient care signals (HELP_NOW, NEED_ASSISTANCE)
- **Factory:** Emphasizes safety-critical alerts (HELP_NOW)
- **Public:** Favors covert signaling (UNSAFE_TO_TALK, CALL_ME_PRIVATELY)

---

## Testing Strategy

### Unit Test Coverage (Conceptual)

**SignalParser:**
- Valid single tokens
- Multiple token sequences
- Invalid tokens (should throw)
- Edge cases (empty, whitespace)
- Duration clamping

**FeatureExtractor:**
- Empty sequence
- Single event
- Consecutive tap counting
- Alternating pattern detection
- Repeat pattern detection
- Density calculation

**Rule Evaluation:**
- Each rule with matching features
- Each rule with non-matching features
- Edge cases for thresholds

**Evaluator:**
- Confidence calculation edge cases
- Urgency determination logic
- Mode multiplier application

**Integration Tests:**
- Complete evaluation flow for each sample scenario
- Mode switching affects results
- File loading and parsing

---

## Performance Characteristics

### Time Complexity
- **Parsing:** O(n) where n = number of tokens
- **Feature Extraction:** O(m) where m = number of events
  - Repeat detection: O(m²) worst case
- **Rule Evaluation:** O(r) where r = total rules (~20)
- **Overall:** O(m²) dominated by repeat detection

### Space Complexity
- **Event List:** O(m) for signal events
- **Features:** O(1) fixed size
- **Rules:** O(1) fixed number
- **Overall:** O(m)

**Scalability:**
- Handles sequences up to 1000s of events efficiently
- No external dependencies
- Minimal memory footprint

---

## Extension Points

### Adding New Intents
1. Add to `Intent` enum
2. Add multipliers in `Mode.getMultiplier()`
3. Create rule set in `IntentModel.initializeRules()`
4. Update documentation

### Adding New Rules
1. Create rule in `IntentModel.initializeRules()`
2. Either use `SimpleRule` (lambda) or `PatternRule`
3. Define condition and point value
4. Test with sample sequences

### Adding New Features
1. Add field to `SignalFeatures`
2. Implement extraction in `FeatureExtractor`
3. Use in new or existing rules

### Adding New Modes
1. Add to `Mode` enum
2. Implement `getMultiplier()` for all intents
3. Test with sample scenarios

---

## Code Quality Standards

### Followed Best Practices
✅ Single Responsibility Principle (each class has one job)  
✅ Open/Closed Principle (extendable via new rules/modes)  
✅ Interface Segregation (Rule interface)  
✅ Dependency Inversion (depends on abstractions)  
✅ DRY (Don't Repeat Yourself)  
✅ Clear naming conventions  
✅ Comprehensive comments  
✅ Input validation  
✅ Error handling  
✅ Immutability where appropriate  

### Code Metrics (Approximate)
- **Total Lines:** ~2000
- **Classes:** 14
- **Enums:** 4
- **Interfaces:** 1
- **Methods:** ~80
- **Max Method Length:** ~50 lines
- **Cyclomatic Complexity:** Low (mostly < 10)

---

## Known Limitations

1. **Pattern Detection:** Simple subsequence matching, no advanced algorithms
2. **No Learning:** Static rules, doesn't adapt to user patterns
3. **Console Only:** No GUI, no web interface
4. **No Persistence:** No database, no history tracking
5. **No Multi-User:** Single user session only
6. **No Real-Time:** Evaluates complete sequences only
7. **No Device Integration:** No hardware sensor support

---

## Future Enhancements (Out of Scope)

- Machine learning for pattern recognition
- Real-time streaming evaluation
- Web-based interface
- Mobile app integration
- Multi-user collaboration
- Pattern history and analytics
- Customizable rule weights
- Export to JSON/CSV
- Integration with IoT devices
- Accessibility features (screen reader support)

---

## Security Considerations

### Data Privacy
- No data sent to external services
- No logging of sensitive information
- All processing is local

### Input Validation
- Parser validates all tokens
- Duration values clamped
- No code injection vulnerabilities
- Graceful error handling

### Disclaimer
- Not for production medical/emergency use
- Educational demonstration only
- No warranty or liability

---

## Maintenance Guidelines

### Code Review Checklist
- [ ] Follows naming conventions
- [ ] Has comprehensive comments
- [ ] Includes error handling
- [ ] Validates inputs
- [ ] Updates documentation
- [ ] Tests edge cases
- [ ] No hardcoded magic numbers
- [ ] Proper encapsulation

### Documentation Updates
When modifying:
- Update README.md if user-facing changes
- Update this TECHNICAL.md for architecture changes
- Update inline comments
- Update sample_sequences.txt if adding examples

---

## Conclusion

SWW demonstrates a well-structured, modular, rule-based system for interpreting non-verbal signal patterns. The architecture supports extensibility, maintainability, and clear reasoning about how decisions are made.

The system successfully meets all Category 1 hackathon requirements while providing a solid foundation for potential future enhancements.

---

**Document Version:** 1.0  
**Last Updated:** January 8, 2026  
**Maintainer:** SWW Development Team

