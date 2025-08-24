# Video Editor App - Troubleshooting Script
# This script helps diagnose why the app isn't running on emulator

Write-Host "🔧 Video Editor App - Troubleshooting Diagnostics" -ForegroundColor Cyan
Write-Host "=================================================" -ForegroundColor Cyan

# Check if we're in the right directory
Write-Host "`n📂 Project Directory Check..." -ForegroundColor Yellow
$currentDir = Get-Location
Write-Host "   Current directory: $currentDir" -ForegroundColor Gray

if (Test-Path ".\app\build.gradle") {
    Write-Host "   ✅ Found app/build.gradle - In correct project directory" -ForegroundColor Green
} else {
    Write-Host "   ❌ app/build.gradle not found" -ForegroundColor Red
    Write-Host "   Please navigate to: d:\Projects with IDE\Video_Editing_softwear" -ForegroundColor Yellow
    exit 1
}

# Check emulator status
Write-Host "`n📱 Emulator Status Check..." -ForegroundColor Yellow
$adbPath = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"

if (Test-Path $adbPath) {
    try {
        $devices = & $adbPath devices 2>$null
        if ($devices -match "emulator-\d+\s+device") {
            $emulatorId = ($devices | Select-String "emulator-\d+").Matches.Value
            Write-Host "   ✅ Emulator running: $emulatorId" -ForegroundColor Green
            
            # Check emulator details
            $apiLevel = & $adbPath shell getprop ro.build.version.sdk 2>$null
            Write-Host "   📋 Android API Level: $apiLevel" -ForegroundColor Gray
            
            $arch = & $adbPath shell getprop ro.product.cpu.abi 2>$null
            Write-Host "   🏗️ Architecture: $arch" -ForegroundColor Gray
        } else {
            Write-Host "   ❌ No emulator detected or emulator offline" -ForegroundColor Red
            Write-Host "   Try restarting the emulator" -ForegroundColor Yellow
        }
    } catch {
        Write-Host "   ❌ Error communicating with emulator: $_" -ForegroundColor Red
    }
} else {
    Write-Host "   ❌ ADB not found at expected location" -ForegroundColor Red
}

# Check Java/Android Studio setup
Write-Host "`n☕ Java/Build Environment Check..." -ForegroundColor Yellow

# Check for Android SDK
if (Test-Path "$env:LOCALAPPDATA\Android\Sdk") {
    Write-Host "   ✅ Android SDK found" -ForegroundColor Green
    
    # Check for build tools
    $buildToolsPath = "$env:LOCALAPPDATA\Android\Sdk\build-tools"
    if (Test-Path $buildToolsPath) {
        $buildToolVersions = Get-ChildItem $buildToolsPath -Directory | Select-Object -ExpandProperty Name
        Write-Host "   ✅ Build tools available: $($buildToolVersions -join ', ')" -ForegroundColor Green
    } else {
        Write-Host "   ❌ No build tools found" -ForegroundColor Red
    }
    
    # Check for NDK
    $ndkPath = "$env:LOCALAPPDATA\Android\Sdk\ndk"
    if (Test-Path $ndkPath) {
        Write-Host "   ✅ NDK found" -ForegroundColor Green
    } else {
        Write-Host "   ⚠️ NDK not found - required for native C++ code" -ForegroundColor Yellow
    }
} else {
    Write-Host "   ❌ Android SDK not found" -ForegroundColor Red
}

# Check for Java
try {
    $javaVersion = java -version 2>&1
    if ($javaVersion) {
        Write-Host "   ✅ Java detected" -ForegroundColor Green
        Write-Host "   📋 $($javaVersion[0])" -ForegroundColor Gray
    }
} catch {
    Write-Host "   ⚠️ Java not in PATH - but Android Studio may have bundled JDK" -ForegroundColor Yellow
}

# Check project files
Write-Host "`n📋 Project Files Check..." -ForegroundColor Yellow

$criticalFiles = @(
    "app\src\main\AndroidManifest.xml",
    "app\src\main\java\com\videoeditor\alightmotion\MainActivity.kt",
    "app\src\main\cpp\VideoEngine.cpp",
    "app\src\main\cpp\CMakeLists.txt",
    "app\build.gradle",
    "build.gradle",
    "settings.gradle"
)

foreach ($file in $criticalFiles) {
    if (Test-Path $file) {
        Write-Host "   ✅ $file" -ForegroundColor Green
    } else {
        Write-Host "   ❌ $file" -ForegroundColor Red
    }
}

# Check for common build artifacts
Write-Host "`n🔨 Build Artifacts Check..." -ForegroundColor Yellow

if (Test-Path "app\build") {
    Write-Host "   ✅ Build directory exists" -ForegroundColor Green
    
    if (Test-Path "app\build\outputs\apk") {
        Write-Host "   ✅ APK output directory exists" -ForegroundColor Green
        
        $apkFiles = Get-ChildItem "app\build\outputs\apk" -Recurse -Filter "*.apk" -ErrorAction SilentlyContinue
        if ($apkFiles) {
            Write-Host "   ✅ Found APK files:" -ForegroundColor Green
            foreach ($apk in $apkFiles) {
                Write-Host "      📦 $($apk.FullName)" -ForegroundColor Gray
            }
        } else {
            Write-Host "   ⚠️ No APK files found - project needs to be built" -ForegroundColor Yellow
        }
    } else {
        Write-Host "   ⚠️ No APK output directory - project not built yet" -ForegroundColor Yellow
    }
} else {
    Write-Host "   ⚠️ No build directory - project not built yet" -ForegroundColor Yellow
}

# Recommendations
Write-Host "`n💡 Recommendations:" -ForegroundColor Cyan
Write-Host "===================" -ForegroundColor Cyan

Write-Host "`n🎯 Primary Options:" -ForegroundColor Yellow

Write-Host "`n1. 🌟 Use Android Studio (Recommended):" -ForegroundColor Green
Write-Host "   • Open Android Studio" -ForegroundColor White
Write-Host "   • File → Open → Select this project folder" -ForegroundColor White
Write-Host "   • Wait for Gradle sync (downloads dependencies)" -ForegroundColor White
Write-Host "   • Select emulator-5554 from device dropdown" -ForegroundColor White
Write-Host "   • Click Run button (green triangle)" -ForegroundColor White

Write-Host "`n2. 🔧 Manual Build (Advanced):" -ForegroundColor Yellow
Write-Host "   • If Android Studio isn't available" -ForegroundColor White
Write-Host "   • Need to set up Gradle wrapper properly" -ForegroundColor White
Write-Host "   • Requires proper JAVA_HOME configuration" -ForegroundColor White

Write-Host "`n3. 📦 Pre-built APK Install:" -ForegroundColor Yellow
Write-Host "   • If you have a pre-built APK file" -ForegroundColor White
Write-Host "   • Use: adb install path\to\app.apk" -ForegroundColor White

Write-Host "`n🚨 Most Common Issues:" -ForegroundColor Red
Write-Host "• Gradle sync failed (internet/proxy issues)" -ForegroundColor White
Write-Host "• NDK not installed (required for C++ code)" -ForegroundColor White
Write-Host "• Wrong emulator architecture" -ForegroundColor White
Write-Host "• JAVA_HOME not set properly" -ForegroundColor White

Write-Host "`n✨ Next Steps:" -ForegroundColor Magenta
Write-Host "1. Try Android Studio method first" -ForegroundColor White
Write-Host "2. If that fails, check specific error messages" -ForegroundColor White
Write-Host "3. Install missing components (NDK, build tools)" -ForegroundColor White
Write-Host "4. Report specific errors for targeted help" -ForegroundColor White