# Test the keyboard input feature

Write-Host "`n=== Testing Keyboard Input ===" -ForegroundColor Cyan

# Simulate keyboard input: 3 taps, then finish
$input = @"
2




3
TAP TAP TAP
0
"@

$input | java -cp bin sdiss.Main

Write-Host "`n=== Test Complete ===" -ForegroundColor Green

