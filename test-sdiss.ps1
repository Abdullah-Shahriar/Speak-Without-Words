# Test SWW with sample input

# Test 1: Manual input - Urgent Burst
Write-Host "`n=== Testing Urgent Burst Pattern ===" -ForegroundColor Cyan
$input = @"
2
TAP TAP TAP PAUSE:1 TAP TAP TAP
0
"@
$input | java -cp bin sdiss.Main

Write-Host "`n`n=== Test Complete ===" -ForegroundColor Green

