# ✅ Custom Distress Signal Messages - COMPLETE!

## 🎯 New Feature Added

You can now **create custom distress signal messages** by recording keystroke patterns!

Examples: **DANGER**, **MEDICAL**, **FIRE**, **TRAPPED**, **SOS**, etc.

---

## 🎹 How It Works

### Menu Options Added:

```
8. Create Custom Distress Signal ⭐ NEW
9. View/Use Saved Custom Signals
```

---

## 📝 Create a Custom Signal (Option 8)

### Step-by-Step:

1. **Select Option 8** from main menu
2. **Enter signal name** (e.g., DANGER, FIRE, SOS)
3. **Enter description** (e.g., "Emergency danger alert")
4. **Record pattern** - Choose method:
   - **Option 1**: Use keyboard input (press spacebar in GUI window)
   - **Option 2**: Type pattern manually (e.g., TAP TAP TAP PAUSE:1 TAP)
5. **Save!** - Signal is saved to `custom_signals.txt`

### Example Session:

```
╔═══════════════════════════════════════════════════════╗
║        CREATE CUSTOM DISTRESS SIGNAL MESSAGE         ║
╚═══════════════════════════════════════════════════════╝

Create your own custom distress signal patterns!
Examples: DANGER, MEDICAL, FIRE, TRAPPED, etc.

Enter signal name (e.g., DANGER, HELP, FIRE): DANGER
Enter description (e.g., 'Emergency danger signal'): Immediate danger alert

───────────────────────────────────────────────────────
Now record your keystroke pattern:
Option 1: Use keyboard input (press spacebar)
Option 2: Enter pattern manually (e.g., TAP TAP PAUSE:2)
───────────────────────────────────────────────────────
Choose input method (1/2): 2
Enter pattern (e.g., TAP TAP PAUSE:2 HOLD:3): TAP TAP TAP PAUSE:1 TAP TAP TAP

✓ Custom signal created successfully!
───────────────────────────────────────────────────────
Name: DANGER
Description: Immediate danger alert
Pattern: TAP TAP TAP PAUSE:1 TAP TAP TAP
───────────────────────────────────────────────────────

You can now use this signal from the main menu!
```

---

## 📋 View & Use Saved Signals (Option 9)

### Features:

- **View all saved custom signals**
- **Evaluate a signal** (enter number)
- **Delete a signal** (type `delete <number>`)

### Example Session:

```
╔═══════════════════════════════════════════════════════╗
║           CUSTOM DISTRESS SIGNAL MESSAGES             ║
╚═══════════════════════════════════════════════════════╝

Saved Custom Signals:
═══════════════════════════════════════════════════════
1. DANGER
   Description: Immediate danger alert
   Pattern: TAP TAP TAP PAUSE:1 TAP TAP TAP
   ───────────────────────────────────────────────────
2. MEDICAL
   Description: Medical emergency
   Pattern: HOLD:2 TAP TAP HOLD:2
   ───────────────────────────────────────────────────
3. FIRE
   Description: Fire alarm signal
   Pattern: TAP PAUSE:1 TAP PAUSE:1 TAP
   ───────────────────────────────────────────────────

Options:
  • Enter number to evaluate that signal
  • Type 'delete <number>' to delete a signal
  • Press ENTER to return to main menu

Your choice: 1

✓ Evaluating custom signal: DANGER
Pattern: TAP TAP TAP PAUSE:1 TAP TAP TAP

═══════════════════════════════════════════════════════
                    EVALUATION RESULT
═══════════════════════════════════════════════════════

Mode: HOSPITAL

Predicted Intent: HELP_NOW
Urgency: URGENT
Confidence: 100%
```

---

## 💾 Storage

### File: `custom_signals.txt`

Custom signals are saved in a simple text file:

```
# SWW Custom Distress Signals
# Format: NAME|Description|Pattern
# Example: DANGER|Emergency danger signal|TAP TAP TAP PAUSE:1 TAP

DANGER|Immediate danger alert|TAP TAP TAP PAUSE:1 TAP TAP TAP
MEDICAL|Medical emergency|HOLD:2 TAP TAP HOLD:2
FIRE|Fire alarm signal|TAP PAUSE:1 TAP PAUSE:1 TAP
SOS|Standard SOS signal|TAP TAP TAP HOLD:1 HOLD:1 HOLD:1 TAP TAP TAP
TRAPPED|I am trapped|HOLD:3 TAP TAP TAP HOLD:3
```

- **Automatically saved** when you create signals
- **Automatically loaded** when program starts
- **Persists between sessions**

---

## 🎮 Example Custom Signals

### 1. DANGER (Urgent Alert)
```
Pattern: TAP TAP TAP PAUSE:1 TAP TAP TAP
Description: Immediate danger alert
Use: When in immediate danger
```

### 2. MEDICAL (Medical Emergency)
```
Pattern: HOLD:2 TAP TAP HOLD:2
Description: Medical emergency
Use: Medical attention needed urgently
```

### 3. FIRE (Fire Alert)
```
Pattern: TAP PAUSE:1 TAP PAUSE:1 TAP
Description: Fire alarm signal
Use: Fire detected or suspected
```

### 4. SOS (Standard Distress)
```
Pattern: TAP TAP TAP HOLD:1 HOLD:1 HOLD:1 TAP TAP TAP
Description: Standard SOS distress signal
Use: Classic SOS pattern (... --- ...)
```

### 5. TRAPPED (Cannot Move)
```
Pattern: HOLD:3 TAP TAP TAP HOLD:3
Description: I am trapped and cannot move
Use: Physical entrapment
```

---

## ✨ Key Features

### Creation:
- ✅ **Name your signal** (DANGER, FIRE, MEDICAL, etc.)
- ✅ **Add description** (what it means)
- ✅ **Record pattern** via keyboard or text
- ✅ **Automatic saving** to file

### Management:
- ✅ **View all saved signals** (option 9)
- ✅ **Evaluate any signal** (see what it means in current mode)
- ✅ **Delete signals** (remove unwanted ones)
- ✅ **Overwrite protection** (confirms before replacing)

### Persistence:
- ✅ **Saved to file** (`custom_signals.txt`)
- ✅ **Auto-loaded** on program start
- ✅ **Survives restarts** (persistent storage)
- ✅ **Human-readable format** (can edit file directly)

---

## 📊 Menu Integration

### Main Menu Now Shows:

```
┌───────────────────────────────────────────────────────┐
│                     MAIN MENU                         │
├───────────────────────────────────────────────────────┤
│  Current Mode: HOSPITAL                               │
│  Show Explanations: ON                                │
│  Custom Signals: 3 saved                    ← NEW!    │
├───────────────────────────────────────────────────────┤
│  1. Select Mode                                       │
│  2. Keyboard Input (Press Spacebar) - RECOMMENDED    │
│  3. Manual Sequence Entry (Text)                     │
│  4. Load Sequence from File                           │
│  5. Run Built-in Sample Scenarios                     │
│  6. Toggle Explanation Details                        │
│  7. About SWW                                         │
│                                                       │
│  8. Create Custom Distress Signal ⭐ NEW             │
│  9. View/Use Saved Custom Signals                    │
│                                                       │
│  0. Exit                                              │
└───────────────────────────────────────────────────────┘
```

Shows how many custom signals are saved!

---

## 🔧 Technical Implementation

### New Classes Created:

1. **`CustomSignal.java`** (`src/sdiss/model/`)
   - Stores signal name, description, pattern
   - Format pattern as string
   - Created timestamp

2. **`CustomSignalStorage.java`** (`src/sdiss/storage/`)
   - Save/load signals to/from file
   - Manage signal collection
   - Delete signals
   - Persistence layer

### Updated:

3. **`ConsoleUI.java`**
   - Added menu options 8 & 9
   - `createCustomSignal()` method
   - `viewAndUseCustomSignals()` method

---

## ✅ Status

**Feature**: ✅ COMPLETE  
**Compilation**: ✅ SUCCESS  
**File Storage**: ✅ Working  
**GUI Integration**: ✅ Working (option 1 uses keyboard input GUI)  
**Text Input**: ✅ Working (option 2 uses manual text)  
**Persistence**: ✅ Working (saves to custom_signals.txt)  

---

## 🎯 Use Cases

### Emergency Situations:
- **DANGER** - Immediate threat
- **MEDICAL** - Health emergency
- **FIRE** - Fire detected

### Communication:
- **SOS** - General distress
- **HELP** - Need assistance
- **TRAPPED** - Physical entrapment

### Custom Scenarios:
- **INTRUDER** - Unwanted person
- **LOST** - Location unknown
- **INJURED** - Physical injury
- **SCARED** - Feeling threatened

**You can create ANY custom signal you need!**

---

## 📝 Summary

### What You Can Do Now:

1. ✅ **Create custom distress signals** with names like DANGER, FIRE, SOS
2. ✅ **Record patterns** using keyboard input (GUI) or text entry
3. ✅ **Save signals** permanently to file
4. ✅ **View all saved signals** anytime
5. ✅ **Evaluate signals** to see what they mean
6. ✅ **Delete signals** you don't need
7. ✅ **Signals persist** between program sessions

### How to Use:

```
run.bat
→ Select 8 to create new signal
→ Select 9 to view/use saved signals
```

---

**Date**: January 8, 2026  
**Version**: SWW 2.5 (Custom Distress Signals)  
**Status**: ✅ **COMPLETE AND WORKING**

---

*SWW - Now with custom distress signal messages!* 🚨✨

