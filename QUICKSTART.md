# SDISS Quick Start Guide

## 🚀 Getting Started in 2 Minutes

### Step 1: Verify Java Installation
```bash
java -version
```
You need **Java 17 or higher**.

### Step 2: Run the Program

#### Windows:
```bash
run.bat
```

#### Linux/Mac:
```bash
chmod +x run.sh
./run.sh
```

#### Manual:
```bash
# Compile
javac -d bin src/sdiss/*.java src/sdiss/model/*.java src/sdiss/parser/*.java src/sdiss/evaluator/*.java src/sdiss/ui/*.java

# Run
java -cp bin sdiss.Main
```

---

## 📖 Using SWW

### Main Menu Options

1. **Select Mode** - Choose operating context (Hospital/Factory/Public)
2. **Manual Sequence Entry** - Type signal patterns directly
3. **Load Sequence from File** - Load patterns from a text file
4. **Run Built-in Sample Scenarios** - Demo with 5 preset examples
5. **Toggle Explanation Details** - Show/hide rule explanations
6. **About SDISS** - View theme alignment and applications
0. **Exit** - Quit the program

### Quick Test - Try These Patterns

After starting the program:

1. Select option **4** (Run Built-in Sample Scenarios)
2. Press Enter to see each demo
3. Watch how different patterns produce different intents

**Or** try manual entry (option **2**):

```
TAP TAP TAP PAUSE:1 TAP TAP TAP          → HELP_NOW (urgent)
TAP PAUSE:4 TAP PAUSE:4 TAP              → UNSAFE_TO_TALK (urgent)
TAP TAP PAUSE:3 TAP TAP                  → CALL_ME_PRIVATELY (normal)
TAP PAUSE:6                              → ALL_CLEAR (normal)
TAP PAUSE:1 TAP                          → TEST_SIGNAL (normal)
```

---

## 🎯 Input Syntax

**Tokens** (separated by spaces or commas):

- `TAP` - Single tap
- `TAPx3` - Three taps (use any number)
- `PAUSE:2` - Pause for 2 seconds
- `HOLD:3` - Hold for 3 seconds

**Examples:**
```
TAP TAP TAP
TAPx5 PAUSE:2 TAPx2
HOLD:2, PAUSE:3, TAP, TAP
```

---

## 📊 Understanding Results

### Output Format
```
Mode: HOSPITAL
Input Summary: Taps, Pauses, Holds, etc.
Predicted Intent: HELP_NOW
Urgency: URGENT
Confidence: 87%
Explanation: Which rules triggered and why
```

### Intent Types
- **HELP_NOW** - Immediate help needed
- **UNSAFE_TO_TALK** - Can't speak safely
- **CALL_ME_PRIVATELY** - Need discrete contact
- **NEED_ASSISTANCE_SOON** - Non-urgent help
- **ALL_CLEAR** - Everything is fine
- **TEST_SIGNAL** - System test

### Urgency Levels
- **URGENT** - Immediate attention required
- **UNCERTAIN** - Ambiguous pattern
- **NORMAL** - Routine communication

---

## 🧪 Sample Scenarios Explained

### 1. Urgent Burst
**Pattern:** `TAP TAP TAP PAUSE:1 TAP TAP TAP`  
**Why:** Multiple rapid taps indicate distress  
**Expected:** HELP_NOW, URGENT, high confidence

### 2. Unsafe to Talk
**Pattern:** `TAP PAUSE:4 TAP PAUSE:4 TAP`  
**Why:** Alternating with long pauses = covert signaling  
**Expected:** UNSAFE_TO_TALK, URGENT

### 3. Call Privately
**Pattern:** `TAP TAP PAUSE:3 TAP TAP`  
**Why:** Paired taps = need for discrete contact  
**Expected:** CALL_ME_PRIVATELY, NORMAL

### 4. All Clear
**Pattern:** `TAP PAUSE:6`  
**Why:** Minimal activity with long pause = calm  
**Expected:** ALL_CLEAR, NORMAL

### 5. Test Signal
**Pattern:** `TAP PAUSE:1 TAP`  
**Why:** Known test pattern  
**Expected:** TEST_SIGNAL, NORMAL

---

## 🔧 Troubleshooting

### "Command not found: javac"
Install Java Development Kit (JDK) 17 or higher.

### "Cannot find or load main class"
Make sure you're in the project root directory and the bin folder exists.

### Compilation errors
Ensure all source files are present in the correct directory structure.

### Invalid input
Check that your signal sequence uses correct syntax:
- TAP (not Tap or tap)
- PAUSE:2 (not PAUSE 2 or PAUSE2)
- Separate tokens with spaces or commas

---

## ⚠️ Important Notes

1. **This is a demo tool** - Not for real emergency use
2. **In emergencies, call 911** (or local emergency services)
3. **No medical diagnosis** - This is communication support only
4. **Console only** - No GUI, no external APIs
5. **Rule-based** - Not AI, fully explainable logic

---

## 📚 Next Steps

1. Read the full [README.md](README.md) for detailed documentation
2. Explore [samples/sample_sequences.txt](samples/sample_sequences.txt) for more examples
3. Try loading sequences from a file (Menu option 3)
4. Experiment with different modes to see how they affect results
5. Review the source code to understand the rule engine

---

## 🆘 Need Help?

- Check [README.md](README.md) for full documentation
- Review sample scenarios in [samples/](samples/)
- Examine source code comments for implementation details

---

**Happy Signaling! 🎯**

