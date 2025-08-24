# Video Editor App - Build and Deploy Script
# Run this script to build and deploy your app to the Android emulator

Write-Host "🎬 Video Editor App - Build & Deploy Script" -ForegroundColor Cyan
Write-Host "=======================================" -ForegroundColor Cyan

# Check if emulator is running
Write-Host "`n📱 Checking for Android emulator..." -ForegroundColor Yellow
$adbPath = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"

if (Test-Path $adbPath) {
    $devices = & $adbPath devices
    if ($devices -match "emulator-\d+\s+device") {
        Write-Host "✅ Emulator is running and ready!" -ForegroundColor Green
        
        # Extract emulator ID
        $emulatorId = ($devices | Select-String "emulator-\d+").Matches.Value
        Write-Host "   Device: $emulatorId" -ForegroundColor Gray
    } else {
        Write-Host "❌ No emulator detected. Please start an Android emulator first." -ForegroundColor Red
        Write-Host "   Run: Android Studio → AVD Manager → Start Emulator" -ForegroundColor Yellow
        exit 1
    }
} else {
    Write-Host "❌ Android SDK not found. Please install Android Studio." -ForegroundColor Red
    exit 1
}

# Check if this is run from project directory
if (-not (Test-Path ".\app\build.gradle")) {
    Write-Host "`n❌ Please run this script from the project root directory." -ForegroundColor Red
    Write-Host "   Navigate to: d:\Projects with IDE\Video_Editing_softwear" -ForegroundColor Yellow
    exit 1
}

Write-Host "`n🔧 Project Structure Check..." -ForegroundColor Yellow

# Verify key files exist
$requiredFiles = @(
    "app\src\main\AndroidManifest.xml",
    "app\src\main\java\com\videoeditor\alightmotion\MainActivity.kt",
    "app\src\main\cpp\VideoEngine.cpp",
    "app\build.gradle",
    "settings.gradle"
)

$allFilesExist = $true
foreach ($file in $requiredFiles) {
    if (Test-Path $file) {
        Write-Host "   ✅ $file" -ForegroundColor Green
    } else {
        Write-Host "   ❌ $file" -ForegroundColor Red
        $allFilesExist = $false
    }
}

if (-not $allFilesExist) {
    Write-Host "`n❌ Some required files are missing. Please check project structure." -ForegroundColor Red
    exit 1
}

Write-Host "`n🎯 Next Steps:" -ForegroundColor Cyan
Write-Host "===============" -ForegroundColor Cyan

Write-Host "`n📋 Option 1: Android Studio (Recommended)" -ForegroundColor Yellow
Write-Host "   1. Open Android Studio" -ForegroundColor White
Write-Host "   2. File → Open → Select this folder" -ForegroundColor White
Write-Host "   3. Wait for Gradle sync to complete" -ForegroundColor White
Write-Host "   4. Select emulator-5554 from device dropdown" -ForegroundColor White
Write-Host "   5. Click Run button (green triangle)" -ForegroundColor White

Write-Host "`n📋 Option 2: Manual Build (Advanced)" -ForegroundColor Yellow
Write-Host "   If you have Gradle working:" -ForegroundColor White
Write-Host "   1. Run: .\gradlew assembleDebug" -ForegroundColor Gray
Write-Host "   2. Install: adb install app\build\outputs\apk\debug\app-debug.apk" -ForegroundColor Gray

Write-Host "`n🚀 Expected Result:" -ForegroundColor Green
Write-Host "   📱 App launches on emulator" -ForegroundColor White
Write-Host "   🎬 Video Editor interface appears" -ForegroundColor White
Write-Host "   ⚡ OpenGL rendering surface ready" -ForegroundColor White
Write-Host "   🎞️ Timeline controls at bottom" -ForegroundColor White
Write-Host "   🎮 Play/pause and layer controls" -ForegroundColor White

Write-Host "`n📚 For detailed instructions, see:" -ForegroundColor Cyan
Write-Host "   📄 RUN_INSTRUCTIONS.md" -ForegroundColor White
Write-Host "   📄 SETUP_INSTRUCTIONS.md" -ForegroundColor White

Write-Host "`n✨ Your video editing app is ready to run! ✨" -ForegroundColor Magenta