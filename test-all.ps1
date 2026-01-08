# Comprehensive Test Script for SWW
# Tests all 5 built-in sample scenarios

Write-Host "`n════════════════════════════════════════════════════════════" -ForegroundColor Cyan
Write-Host "        SWW - Comprehensive Test Suite" -ForegroundColor Cyan
Write-Host "════════════════════════════════════════════════════════════`n" -ForegroundColor Cyan

# Change to project directory
Set-Location "C:\Users\abdul\OneDrive\Documents\GitHub\Speak-Without-Words"

# Test scenarios
$scenarios = @(
    @{
        Name = "Sample 1: Urgent Burst"
        Input = "TAP TAP TAP PAUSE:1 TAP TAP TAP"
        ExpectedIntent = "HELP_NOW"
        ExpectedUrgency = "URGENT"
    },
    @{
        Name = "Sample 2: Unsafe to Talk"
        Input = "TAP PAUSE:4 TAP PAUSE:4 TAP"
        ExpectedIntent = "UNSAFE_TO_TALK"
        ExpectedUrgency = "URGENT"
    },
    @{
        Name = "Sample 3: Call Privately"
        Input = "TAP TAP PAUSE:3 TAP TAP"
        ExpectedIntent = "CALL_ME_PRIVATELY"
        ExpectedUrgency = "NORMAL"
    },
    @{
        Name = "Sample 4: All Clear"
        Input = "TAP PAUSE:6"
        ExpectedIntent = "ALL_CLEAR"
        ExpectedUrgency = "NORMAL"
    },
    @{
        Name = "Sample 5: Test Signal"
        Input = "TAP PAUSE:1 TAP"
        ExpectedIntent = "TEST_SIGNAL"
        ExpectedUrgency = "NORMAL"
    }
)

$passed = 0
$failed = 0

foreach ($scenario in $scenarios) {
    Write-Host "────────────────────────────────────────────────────────────" -ForegroundColor Yellow
    Write-Host "Testing: $($scenario.Name)" -ForegroundColor Yellow
    Write-Host "Input: $($scenario.Input)" -ForegroundColor Gray
    Write-Host "Expected: $($scenario.ExpectedIntent), $($scenario.ExpectedUrgency)" -ForegroundColor Gray

    # Create input for the program
    $input = @"
2
$($scenario.Input)
0
"@

    # Run the evaluation and capture output
    $output = $input | java -cp bin sdiss.Main 2>&1 | Out-String

    # Check if expected intent and urgency appear in output
    $intentFound = $output -match "Predicted Intent: $($scenario.ExpectedIntent)"
    $urgencyFound = $output -match "Urgency: $($scenario.ExpectedUrgency)"

    if ($intentFound -and $urgencyFound) {
        Write-Host "✓ PASSED" -ForegroundColor Green
        $passed++
    } else {
        Write-Host "✗ FAILED" -ForegroundColor Red
        if (-not $intentFound) {
            Write-Host "  - Intent mismatch" -ForegroundColor Red
        }
        if (-not $urgencyFound) {
            Write-Host "  - Urgency mismatch" -ForegroundColor Red
        }
        $failed++
    }

    Start-Sleep -Milliseconds 500
}

Write-Host "`n════════════════════════════════════════════════════════════" -ForegroundColor Cyan
Write-Host "                    TEST SUMMARY" -ForegroundColor Cyan
Write-Host "════════════════════════════════════════════════════════════" -ForegroundColor Cyan
Write-Host "Total Tests: $($scenarios.Count)" -ForegroundColor White
Write-Host "Passed: $passed" -ForegroundColor Green
Write-Host "Failed: $failed" -ForegroundColor $(if ($failed -eq 0) { "Green" } else { "Red" })

if ($failed -eq 0) {
    Write-Host "`n✓ All tests passed successfully!" -ForegroundColor Green
} else {
    Write-Host "`n✗ Some tests failed. Review output above." -ForegroundColor Red
}

Write-Host "════════════════════════════════════════════════════════════`n" -ForegroundColor Cyan

