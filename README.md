# SDISS - Silent Distress & Intent Signaling System

## 🎯 Project Overview

**SDISS** (Silent Distress & Intent Signaling System) is a Category 1 hackathon console-based Java application that interprets non-verbal signal patterns (taps, pauses, holds) into predicted intents, urgency levels, and confidence scores using rule-based evaluation.

**What it is:**
- A rule-based engine for intent interpretation from non-verbal patterns
- A decision-support tool for understanding silent communication
- A demo system using clear programming fundamentals (loops, conditionals, methods, collections)

**What it is NOT:**
- NOT medical diagnosis
- NOT emergency dispatch
- NOT AI or machine learning
- NOT a replacement for emergency services

---

## 🌟 Theme Alignment

This project aligns with **Wonders 2, 8, and 9**:

### Wonder 2: Silence as Language
Silence and patterns carry meaning without words. SDISS recognizes that the absence of speech—combined with deliberate patterns of taps, pauses, and holds—can communicate complex intents.

### Wonder 8: New Language Between Signals
We define a structured "grammar" from simple physical signals. The combination and timing of taps, pauses, and holds form a language that can express urgency, privacy needs, or safety status.

### Wonder 9: Secrets Traveling Unseen
Messages can travel quietly without outsiders understanding. SDISS patterns can communicate critical information in situations where speaking aloud would be unsafe or impossible, allowing messages to pass "under the radar."

---

## 🏥 Real-World Fields Benefited

### Healthcare Workflow
- **Non-verbal patient communication**: Patients who cannot speak (intubated, stroke, laryngitis) can signal intent/priority
- **Nurse call enhancement**: Differentiate between routine requests and urgent needs
- **Post-operative monitoring**: Patients in recovery can signal distress levels
- **NOT diagnosis**: This is communication/triage support only

### Industrial Safety
- **Noisy environments**: Factory floors where verbal communication is impossible
- **Hands-busy scenarios**: Workers operating machinery can signal without releasing controls
- **Hearing protection**: Workers wearing ear protection can use physical signals
- **Emergency alerts**: Silent alarm systems for dangerous situations

### Emergency/Disaster Scenarios
- **Low-bandwidth communication**: When voice channels are unavailable
- **Hostage/threat situations**: When speaking aloud would increase danger
- **Search and rescue**: Trapped individuals with limited movement can signal
- **Natural disasters**: Communication when infrastructure is damaged

### Accessibility
- **Speech-limited individuals**: Alternative communication method
- **Temporary speech loss**: Laryngitis, throat surgery recovery
- **Social anxiety situations**: Option for those uncomfortable with verbal communication
- **Multilingual environments**: Universal signal patterns transcend language barriers

---

## 🚀 How to Run

### Requirements
- Java 17 or higher
- No external libraries needed (Java standard library only)

### Compilation
```bash
# Navigate to project root
cd Speak-Without-Words

# Compile all Java files
javac -d bin src/sdiss/*.java src/sdiss/model/*.java src/sdiss/parser/*.java src/sdiss/evaluator/*.java src/sdiss/ui/*.java

# Run the program
java -cp bin sdiss.Main
```

### Alternative (simpler):
```bash
# From src directory
cd src
javac sdiss/Main.java
java sdiss.Main
```

---

## 📋 How It Works

### Input Methods

**1. Keyboard Input (RECOMMENDED - Option 2)**
- Press SPACEBAR + ENTER for each TAP
- Type 'hold' + ENTER for HOLD
- System auto-detects PAUSE from timing gaps (≥ 1s)
- Empty ENTER to finish and evaluate

**2. Manual Text Entry (Option 3)**
SWW accepts sequences of signal tokens separated by spaces or commas:

**Token Types:**
- `TAP` - A short tap/click
- `TAPxN` - Multiple taps (e.g., `TAPx3` = 3 taps)
- `PAUSE:S` - Pause for S seconds (e.g., `PAUSE:2`)
- `HOLD:S` - Hold/press for S seconds (e.g., `HOLD:3`)

**Examples:**
```
TAP TAP TAP PAUSE:1 TAP TAP TAP
HOLD:2 PAUSE:3 TAP TAP
TAP, PAUSE:4, TAP, PAUSE:4, TAP
TAPx3 PAUSE:2 TAPx2
```

### 2. Operating Modes
Three modes adjust rule weights for different contexts:
- **Hospital Mode**: Prioritizes HELP_NOW and NEED_ASSISTANCE_SOON
- **Factory Mode**: Emphasizes HELP_NOW for safety-critical environments
- **Public/Low-Detection Mode**: Favors UNSAFE_TO_TALK and CALL_ME_PRIVATELY

### 3. Feature Extraction
The system analyzes:
- Total taps, maximum consecutive taps
- Pause count, max/average pause duration
- Hold count, max/average hold duration
- Alternating tap/pause patterns
- Repeated subsequence detection
- Signal density (events per time unit)

### 4. Rule-Based Evaluation
Each intent has specific rules that award points when matched:
- Rules check combinations of features
- Mode multipliers adjust scores per context
- Top-scoring intent becomes the prediction

### 5. Confidence & Urgency
- **Confidence**: (bestScore / totalScores) × 100
- **Urgency Levels**:
  - **URGENT**: High-priority intents with confidence ≥55%
  - **UNCERTAIN**: Low scores or ambiguous patterns
  - **NORMAL**: Clear signals for routine intents

### 6. Intents Recognized
- `HELP_NOW` - Immediate assistance needed (URGENT)
- `UNSAFE_TO_TALK` - Cannot speak safely (URGENT)
- `CALL_ME_PRIVATELY` - Need discrete communication (NORMAL)
- `NEED_ASSISTANCE_SOON` - Non-urgent help request (NORMAL)
- `ALL_CLEAR` - Everything is fine (NORMAL)
- `TEST_SIGNAL` - Testing the system (NORMAL)

---

## 🧪 Sample Runs

### Example 1: Urgent Burst
**Input:** `TAP TAP TAP PAUSE:1 TAP TAP TAP`

**Output:**
```
Mode: HOSPITAL
Input Summary: Taps=6, Holds=0, Pauses=1, MaxPause=1s, MaxHold=0s
Predicted Intent: HELP_NOW
Urgency: URGENT
Confidence: 87%
Explanation:
  ✓ 3+ taps in a row indicates urgent burst (+3 pts)
  ✓ Repeated pattern indicates intentional signaling (+2 pts)
  ✓ High signal density indicates urgency (+2 pts)
```

### Example 2: Unsafe to Talk
**Input:** `TAP PAUSE:4 TAP PAUSE:4 TAP`

**Output:**
```
Mode: PUBLIC_LOW_DETECTION
Input Summary: Taps=3, Holds=0, Pauses=2, MaxPause=4s, MaxHold=0s
Predicted Intent: UNSAFE_TO_TALK
Urgency: URGENT
Confidence: 78%
Explanation:
  ✓ Alternating pattern suggests covert signaling (+3 pts)
  ✓ Long pauses between taps suggests constrained messaging (+2 pts)
```

### Example 3: Call Privately
**Input:** `TAP TAP PAUSE:3 TAP TAP`

**Output:**
```
Mode: PUBLIC_LOW_DETECTION
Input Summary: Taps=4, Holds=0, Pauses=1, MaxPause=3s, MaxHold=0s
Predicted Intent: CALL_ME_PRIVATELY
Urgency: NORMAL
Confidence: 72%
Explanation:
  ✓ Paired taps repeated indicates private-call intent (+3 pts)
  ✓ Pattern: 2 taps, long pause, 2 taps detected (+3 pts)
```

### Example 4: All Clear
**Input:** `TAP PAUSE:6`

**Output:**
```
Mode: HOSPITAL
Input Summary: Taps=1, Holds=0, Pauses=1, MaxPause=6s, MaxHold=0s
Predicted Intent: ALL_CLEAR
Urgency: NORMAL
Confidence: 91%
Explanation:
  ✓ Single tap + long pause implies 'all clear' (+3 pts)
  ✓ Very low activity indicates calm state (+2 pts)
```

---

## 📁 Project Structure

```
Speak-Without-Words/
├── README.md
├── src/
│   └── sdiss/
│       ├── Main.java                    # Entry point & console UI
│       ├── model/
│       │   ├── Intent.java              # Intent enum
│       │   ├── Urgency.java             # Urgency enum
│       │   ├── Mode.java                # Operating mode enum
│       │   ├── SignalType.java          # TAP/PAUSE/HOLD enum
│       │   ├── SignalEvent.java         # Individual signal event
│       │   ├── SignalFeatures.java      # Extracted features
│       │   └── EvaluationResult.java    # Final evaluation output
│       ├── parser/
│       │   └── SignalParser.java        # Parses input sequences
│       ├── evaluator/
│       │   ├── Rule.java                # Rule interface
│       │   ├── FeatureExtractor.java    # Feature computation
│       │   ├── IntentModel.java         # Intent → Rules mapping
│       │   └── Evaluator.java           # Main evaluation engine
│       └── ui/
│           └── ConsoleUI.java           # Menu & I/O handling
└── samples/
    └── sample_sequences.txt             # Pre-built test cases
```

---

## ⚠️ Safety Disclaimer

**This tool is a demo decision-support interpreter.**

In real emergencies, always contact local emergency services:
- **USA**: 911
- **Europe**: 112
- **UK**: 999

SDISS is NOT a substitute for professional emergency response, medical diagnosis, or clinical decision-making.

---

## 🛠️ Technical Details

### Technology Stack
- **Language**: Java 17+
- **Libraries**: Java Standard Library only (no external dependencies)
- **Architecture**: Modular object-oriented design
- **Input**: Console (System.in)
- **Output**: Console (System.out)

### Code Quality
- ✅ Modular class design (separation of concerns)
- ✅ Graceful error handling (no crashes on invalid input)
- ✅ Extensive comments and documentation
- ✅ Rule-based logic (fully explainable, no black-box AI)
- ✅ Validation and input sanitization

### Design Patterns Used
- **Strategy Pattern**: Mode-based multipliers
- **Factory Pattern**: Rule creation
- **MVC-like**: Separation of UI, model, and evaluation logic

---

## 📊 Development Notes

### Category 1 Hackathon Constraints Met
✅ Console-only (no GUI)  
✅ No frameworks (pure Java)  
✅ No external APIs  
✅ Java standard library only  
✅ Clear programming fundamentals  
✅ Interpretable outputs  

### Future Enhancements (Out of Scope for Category 1)
- Pattern learning from user feedback
- Integration with physical devices (buttons, sensors)
- Multi-user signal coordination
- Historical pattern analysis
- Export to JSON/CSV

---

## 👨‍💻 Author & License

**Project**: SWW - Speak Without Words  
**Category**: Category 1 Hackathon Project  
**Date**: January 2026  
**License**: MIT (Educational/Demo Use)

---

## 🙏 Acknowledgments

This project demonstrates how simple rule-based systems can provide meaningful interpretation of non-verbal communication patterns, potentially benefiting healthcare, industrial safety, emergency response, and accessibility domains.

**Remember**: This is a proof-of-concept tool. Real-world deployment would require extensive validation, user testing, regulatory compliance, and integration with appropriate response systems.

