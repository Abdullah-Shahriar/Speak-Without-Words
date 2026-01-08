package sdiss.ui;

import sdiss.evaluator.Evaluator;
import sdiss.input.ConsoleKeyboardInput;
import sdiss.model.*;
import sdiss.parser.SignalParser;
import sdiss.storage.CustomSignalStorage;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.List;
import java.util.Scanner;

/**
 * Console-based user interface for SWW.
 * Provides an interactive menu for signal evaluation.
 */
public class ConsoleUI {

    private final Scanner scanner;
    private final Evaluator evaluator;
    private final CustomSignalStorage customSignalStorage;
    private Mode currentMode;
    private boolean showExplanations;

    public ConsoleUI() {
        this.scanner = new Scanner(System.in);
        this.evaluator = new Evaluator();
        this.customSignalStorage = new CustomSignalStorage();
        this.currentMode = Mode.HOSPITAL; // Default mode
        this.showExplanations = true; // Default to showing explanations
    }

    /**
     * Start the interactive menu loop.
     */
    public void start() {
        printWelcome();

        boolean running = true;
        while (running) {
            printMainMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    selectMode();
                    break;
                case "2":
                    evaluateKeyboardInput();
                    break;
                case "3":
                    evaluateManualInput();
                    break;
                case "4":
                    evaluateFromFile();
                    break;
                case "5":
                    runSampleScenarios();
                    break;
                case "6":
                    toggleExplanations();
                    break;
                case "7":
                    showAbout();
                    break;
                case "8":
                    createCustomSignal();
                    break;
                case "9":
                    viewAndUseCustomSignals();
                    break;
                case "0":
                    running = false;
                    System.out.println("\n👋 Thank you for using SWW. Stay safe!");
                    break;
                default:
                    System.out.println("\n❌ Invalid choice. Please try again.\n");
            }
        }

        scanner.close();
    }

    /**
     * Print welcome banner.
     */
    private void printWelcome() {
        System.out.println("\n═══════════════════════════════════════════════════════════");
        System.out.println("                 Speak Without Words - SWW                   ");
        System.out.println("═══════════════════════════════════════════════════════════");
        System.out.println("A rule-based engine for interpreting non-verbal signals");
        System.out.println("═══════════════════════════════════════════════════════════\n");
    }

    /**
     * Print main menu.
     */
    private void printMainMenu() {
        System.out.println("┌───────────────────────────────────────────────────────┐");
        System.out.println("│                     MAIN MENU                         │");
        System.out.println("├───────────────────────────────────────────────────────┤");
        System.out.println("│  Current Mode: " + String.format("%-39s", currentMode) + " │");
        System.out.println("│  Show Explanations: " + String.format("%-32s", (showExplanations ? "ON" : "OFF")) + " │");
        System.out.println("│  Custom Signals: " + String.format("%-34s", customSignalStorage.getCount() + " saved") + " │");
        System.out.println("├───────────────────────────────────────────────────────┤");
        System.out.println("│  1. Select Mode                                       │");
        System.out.println("│  2. Keyboard Input (Press Spacebar) - RECOMMENDED    │");
        System.out.println("│  3. Manual Sequence Entry (Text)                     │");
        System.out.println("│  4. Load Sequence from File                           │");
        System.out.println("│  5. Run Built-in Sample Scenarios                     │");
        System.out.println("│  6. Toggle Explanation Details                        │");
        System.out.println("│  7. About SWW                                         │");
        System.out.println("│                                                       │");
        System.out.println("│  8. Create Custom Distress Signal ⭐ NEW             │");
        System.out.println("│  9. View/Use Saved Custom Signals                    │");
        System.out.println("│                                                       │");
        System.out.println("│  0. Exit                                              │");
        System.out.println("└───────────────────────────────────────────────────────┘");
        System.out.print("\nEnter your choice: ");
    }

    /**
     * Let user select operating mode.
     */
    private void selectMode() {
        System.out.println("\n┌───────────────────────────────────────────────────────┐");
        System.out.println("│                   SELECT MODE                         │");
        System.out.println("└───────────────────────────────────────────────────────┘");
        System.out.println("1. Hospital Mode - Prioritizes patient care signals");
        System.out.println("2. Factory Mode - Emphasizes safety-critical alerts");
        System.out.println("3. Public/Low-Detection Mode - Favors covert signaling");
        System.out.print("\nEnter choice (1-3): ");

        String choice = scanner.nextLine().trim();
        switch (choice) {
            case "1":
                currentMode = Mode.HOSPITAL;
                System.out.println("✓ Mode set to: HOSPITAL\n");
                break;
            case "2":
                currentMode = Mode.FACTORY;
                System.out.println("✓ Mode set to: FACTORY\n");
                break;
            case "3":
                currentMode = Mode.PUBLIC_LOW_DETECTION;
                System.out.println("✓ Mode set to: PUBLIC_LOW_DETECTION\n");
                break;
            default:
                System.out.println("❌ Invalid choice. Mode unchanged.\n");
        }
    }

    /**
     * Evaluate keyboard input by pressing spacebar.
     */
    private void evaluateKeyboardInput() {
        System.out.println("\n┌───────────────────────────────────────────────────────┐");
        System.out.println("│            KEYBOARD INPUT MODE                        │");
        System.out.println("└───────────────────────────────────────────────────────┘");
        System.out.println("Get ready to press SPACEBAR to create patterns...\n");

        try {
            ConsoleKeyboardInput keyboardInput = new ConsoleKeyboardInput();
            List<SignalEvent> events = keyboardInput.captureInput();

            if (events.isEmpty()) {
                System.out.println("\n❌ No valid pattern captured. Returning to menu.\n");
                return;
            }

            System.out.println("\n✓ Captured sequence: " + SignalParser.formatSequence(events));

            EvaluationResult result = evaluator.evaluate(events, currentMode);
            System.out.println(result.formatOutput(showExplanations));

        } catch (Exception e) {
            System.out.println("\n❌ Error with keyboard input: " + e.getMessage());
            System.out.println("Falling back to manual text entry...\n");
            evaluateManualInput();
        }
    }

    /**
     * Evaluate manually entered signal sequence.
     */
    private void evaluateManualInput() {
        System.out.println("\n┌───────────────────────────────────────────────────────┐");
        System.out.println("│              MANUAL SEQUENCE ENTRY                    │");
        System.out.println("└───────────────────────────────────────────────────────┘");
        System.out.println("Supported tokens:");
        System.out.println("  • TAP       - single tap");
        System.out.println("  • TAPxN     - N taps (e.g., TAPx3)");
        System.out.println("  • PAUSE:S   - pause for S seconds");
        System.out.println("  • HOLD:S    - hold for S seconds");
        System.out.println("\nSeparate tokens with spaces or commas.");
        System.out.println("Example: TAP TAP PAUSE:2 TAP\n");
        System.out.print("Enter sequence (or 'cancel' to go back): ");

        String input = scanner.nextLine().trim();
        if (input.equalsIgnoreCase("cancel")) {
            System.out.println("Cancelled.\n");
            return;
        }

        try {
            List<SignalEvent> events = SignalParser.parse(input);
            System.out.println("\n✓ Parsed sequence: " + SignalParser.formatSequence(events));

            EvaluationResult result = evaluator.evaluate(events, currentMode);
            System.out.println(result.formatOutput(showExplanations));

        } catch (IllegalArgumentException e) {
            System.out.println("\n❌ Parse error: " + e.getMessage());
            System.out.println("Please check your input and try again.\n");
        }
    }

    /**
     * Load and evaluate sequence from a text file.
     */
    private void evaluateFromFile() {
        System.out.println("\n┌───────────────────────────────────────────────────────┐");
        System.out.println("│              LOAD SEQUENCE FROM FILE                  │");
        System.out.println("└───────────────────────────────────────────────────────┘");
        System.out.print("Enter file path (or 'cancel' to go back): ");

        String filePath = scanner.nextLine().trim();
        if (filePath.equalsIgnoreCase("cancel")) {
            System.out.println("Cancelled.\n");
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line = reader.readLine();
            if (line == null || line.trim().isEmpty()) {
                System.out.println("\n❌ File is empty.\n");
                return;
            }

            System.out.println("\n✓ Read from file: " + line);

            List<SignalEvent> events = SignalParser.parse(line);
            System.out.println("✓ Parsed sequence: " + SignalParser.formatSequence(events));

            EvaluationResult result = evaluator.evaluate(events, currentMode);
            System.out.println(result.formatOutput(showExplanations));

        } catch (IOException e) {
            System.out.println("\n❌ File error: " + e.getMessage());
            System.out.println("Please check the file path and try again.\n");
        } catch (IllegalArgumentException e) {
            System.out.println("\n❌ Parse error: " + e.getMessage());
            System.out.println("Please check the file content and try again.\n");
        }
    }

    /**
     * Run all built-in sample scenarios.
     */
    private void runSampleScenarios() {
        System.out.println("\n╔═══════════════════════════════════════════════════════╗");
        System.out.println("║           RUNNING SAMPLE SCENARIOS                    ║");
        System.out.println("╚═══════════════════════════════════════════════════════╝\n");

        SampleScenario[] scenarios = {
            new SampleScenario(
                "Urgent Burst",
                "TAP TAP TAP PAUSE:1 TAP TAP TAP",
                "Expected: HELP_NOW, URGENT"
            ),
            new SampleScenario(
                "Unsafe to Talk",
                "TAP PAUSE:4 TAP PAUSE:4 TAP",
                "Expected: UNSAFE_TO_TALK, URGENT or UNCERTAIN"
            ),
            new SampleScenario(
                "Call Privately",
                "TAP TAP PAUSE:3 TAP TAP",
                "Expected: CALL_ME_PRIVATELY, NORMAL"
            ),
            new SampleScenario(
                "All Clear",
                "TAP PAUSE:6",
                "Expected: ALL_CLEAR, NORMAL"
            ),
            new SampleScenario(
                "Test Signal",
                "TAP PAUSE:1 TAP",
                "Expected: TEST_SIGNAL, NORMAL"
            )
        };

        for (int i = 0; i < scenarios.length; i++) {
            SampleScenario scenario = scenarios[i];
            System.out.println("─────────────────────────────────────────────────────────");
            System.out.println("Scenario " + (i + 1) + ": " + scenario.name);
            System.out.println("Sequence: " + scenario.sequence);
            System.out.println(scenario.expectedResult);
            System.out.println("─────────────────────────────────────────────────────────");

            try {
                List<SignalEvent> events = SignalParser.parse(scenario.sequence);
                EvaluationResult result = evaluator.evaluate(events, currentMode);
                System.out.println(result.formatOutput(showExplanations));

            } catch (Exception e) {
                System.out.println("\n❌ Error: " + e.getMessage() + "\n");
            }

            if (i < scenarios.length - 1) {
                System.out.print("Press Enter to continue to next scenario...");
                scanner.nextLine();
                System.out.println();
            }
        }

        System.out.println("═══════════════════════════════════════════════════════════");
        System.out.println("All sample scenarios completed!");
        System.out.println("═══════════════════════════════════════════════════════════\n");
    }

    /**
     * Toggle explanation details on/off.
     */
    private void toggleExplanations() {
        showExplanations = !showExplanations;
        System.out.println("\n✓ Explanation details: " + (showExplanations ? "ON" : "OFF") + "\n");
    }

    /**
     * Display about information including theme alignment.
     */
    private void showAbout() {
        System.out.println("\n╔═══════════════════════════════════════════════════════╗");
        System.out.println("║                   ABOUT SWW                           ║");
        System.out.println("╚═══════════════════════════════════════════════════════╝");
        System.out.println("\nSWW (Speak Without Words)");
        System.out.println("Version 1.0 - January 2026");
        System.out.println("\nA rule-based engine that interprets non-verbal signal");
        System.out.println("patterns (taps, pauses, holds) into predicted intents");
        System.out.println("and urgency levels.");
        System.out.println("\n───────────────────────────────────────────────────────────");
        System.out.println("THEME ALIGNMENT");
        System.out.println("───────────────────────────────────────────────────────────");
        System.out.println("\nWonder 2 (Silence as Language):");
        System.out.println("  Silence and patterns carry meaning without words.");
        System.out.println("\nWonder 8 (New Language Between Signals):");
        System.out.println("  We define a structured 'grammar' from taps, pauses,");
        System.out.println("  and holds to create a communication system.");
        System.out.println("\nWonder 9 (Secrets Traveling Unseen):");
        System.out.println("  Messages can travel quietly without outsiders");
        System.out.println("  understanding the intent.");
        System.out.println("\n───────────────────────────────────────────────────────────");
        System.out.println("REAL-WORLD APPLICATIONS");
        System.out.println("───────────────────────────────────────────────────────────");
        System.out.println("\n• Healthcare: Non-verbal patient communication");
        System.out.println("• Industrial Safety: Silent signaling in noisy environments");
        System.out.println("• Emergency Scenarios: Low-bandwidth communication");
        System.out.println("• Accessibility: Assistive communication for speech-limited");
        System.out.println("\n═══════════════════════════════════════════════════════════\n");
    }

    /**
     * Create a custom distress signal message by recording keystrokes.
     */
    private void createCustomSignal() {
        System.out.println("\n╔═══════════════════════════════════════════════════════╗");
        System.out.println("║        CREATE CUSTOM DISTRESS SIGNAL MESSAGE         ║");
        System.out.println("╚═══════════════════════════════════════════════════════╝");
        System.out.println();
        System.out.println("Create your own custom distress signal patterns!");
        System.out.println("Examples: DANGER, MEDICAL, FIRE, TRAPPED, etc.");
        System.out.println();

        // Get signal name
        System.out.print("Enter signal name (e.g., DANGER, HELP, FIRE): ");
        String name = scanner.nextLine().trim().toUpperCase();

        if (name.isEmpty()) {
            System.out.println("❌ Signal name cannot be empty.\n");
            return;
        }

        // Check if already exists
        if (customSignalStorage.hasSignal(name)) {
            System.out.print("⚠ Signal '" + name + "' already exists. Overwrite? (y/n): ");
            String confirm = scanner.nextLine().trim().toLowerCase();
            if (!confirm.equals("y") && !confirm.equals("yes")) {
                System.out.println("❌ Cancelled.\n");
                return;
            }
        }

        // Get description
        System.out.print("Enter description (e.g., 'Emergency danger signal'): ");
        String description = scanner.nextLine().trim();

        if (description.isEmpty()) {
            description = "Custom distress signal";
        }

        // Record the pattern
        System.out.println("\n───────────────────────────────────────────────────────");
        System.out.println("Now record your keystroke pattern:");
        System.out.println("Option 1: Use keyboard input (press spacebar)");
        System.out.println("Option 2: Enter pattern manually (e.g., TAP TAP PAUSE:2)");
        System.out.println("───────────────────────────────────────────────────────");
        System.out.print("Choose input method (1/2): ");
        String inputChoice = scanner.nextLine().trim();

        List<SignalEvent> pattern;

        if (inputChoice.equals("1")) {
            // Use keyboard input
            try {
                ConsoleKeyboardInput keyboardInput = new ConsoleKeyboardInput();
                pattern = keyboardInput.captureInput();

                if (pattern.isEmpty()) {
                    System.out.println("❌ No pattern recorded. Cancelled.\n");
                    return;
                }
            } catch (Exception e) {
                System.out.println("❌ Error capturing keyboard input: " + e.getMessage());
                return;
            }
        } else {
            // Manual text entry
            System.out.print("Enter pattern (e.g., TAP TAP PAUSE:2 HOLD:3): ");
            String patternStr = scanner.nextLine().trim();

            if (patternStr.isEmpty()) {
                System.out.println("❌ Pattern cannot be empty. Cancelled.\n");
                return;
            }

            try {
                pattern = SignalParser.parse(patternStr);
            } catch (Exception e) {
                System.out.println("❌ Invalid pattern: " + e.getMessage());
                return;
            }
        }

        // Create and save the custom signal
        CustomSignal customSignal = new CustomSignal(name, description, pattern);
        customSignalStorage.saveSignal(customSignal);

        System.out.println("\n✓ Custom signal created successfully!");
        System.out.println("───────────────────────────────────────────────────────");
        System.out.println("Name: " + customSignal.getName());
        System.out.println("Description: " + customSignal.getDescription());
        System.out.println("Pattern: " + customSignal.getPatternString());
        System.out.println("───────────────────────────────────────────────────────");
        System.out.println("\nYou can now use this signal from the main menu!\n");
    }

    /**
     * View and use saved custom signals.
     */
    private void viewAndUseCustomSignals() {
        System.out.println("\n╔═══════════════════════════════════════════════════════╗");
        System.out.println("║           CUSTOM DISTRESS SIGNAL MESSAGES             ║");
        System.out.println("╚═══════════════════════════════════════════════════════╝");
        System.out.println();

        List<CustomSignal> signals = customSignalStorage.getAllSignals();

        if (signals.isEmpty()) {
            System.out.println("No custom signals saved yet.");
            System.out.println("Use option 8 to create your first custom signal!\n");
            return;
        }

        System.out.println("Saved Custom Signals:");
        System.out.println("═══════════════════════════════════════════════════════");

        for (int i = 0; i < signals.size(); i++) {
            CustomSignal signal = signals.get(i);
            System.out.printf("%d. %s\n", (i + 1), signal.getName());
            System.out.printf("   Description: %s\n", signal.getDescription());
            System.out.printf("   Pattern: %s\n", signal.getPatternString());
            System.out.println("   ───────────────────────────────────────────────────");
        }

        System.out.println("\nOptions:");
        System.out.println("  • Enter number to evaluate that signal");
        System.out.println("  • Type 'delete <number>' to delete a signal");
        System.out.println("  • Press ENTER to return to main menu");
        System.out.print("\nYour choice: ");

        String choice = scanner.nextLine().trim();

        if (choice.isEmpty()) {
            return;
        }

        // Check for delete command
        if (choice.toLowerCase().startsWith("delete ")) {
            try {
                int index = Integer.parseInt(choice.substring(7).trim()) - 1;
                if (index >= 0 && index < signals.size()) {
                    CustomSignal toDelete = signals.get(index);
                    System.out.print("Confirm delete '" + toDelete.getName() + "'? (y/n): ");
                    String confirm = scanner.nextLine().trim().toLowerCase();
                    if (confirm.equals("y") || confirm.equals("yes")) {
                        customSignalStorage.deleteSignal(toDelete.getName());
                    }
                } else {
                    System.out.println("❌ Invalid signal number.\n");
                }
            } catch (Exception e) {
                System.out.println("❌ Invalid command.\n");
            }
            return;
        }

        // Try to evaluate selected signal
        try {
            int index = Integer.parseInt(choice) - 1;
            if (index >= 0 && index < signals.size()) {
                CustomSignal selected = signals.get(index);
                System.out.println("\n✓ Evaluating custom signal: " + selected.getName());
                System.out.println("Pattern: " + selected.getPatternString());

                EvaluationResult result = evaluator.evaluate(selected.getPattern(), currentMode);
                System.out.println(result.formatOutput(showExplanations));
            } else {
                System.out.println("❌ Invalid signal number.\n");
            }
        } catch (NumberFormatException e) {
            System.out.println("❌ Invalid choice.\n");
        }
    }

    /**
     * Helper class for sample scenarios.
     */
    private static class SampleScenario {
        final String name;
        final String sequence;
        final String expectedResult;

        SampleScenario(String name, String sequence, String expectedResult) {
            this.name = name;
            this.sequence = sequence;
            this.expectedResult = expectedResult;
        }
    }
}

