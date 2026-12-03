DreamStalker Gradle launcher

The original gradle-wrapper.jar in this project is incomplete, so gradlew no longer
depends on it. The replacement gradlew / gradlew.bat scripts download the official
Gradle 8.8 binary distribution on first use and then launch the build.

Requirements:
- Java 17 or newer (Forge 1.20.1 normally targets Java 17)
- Internet access on the first run
- curl or wget and unzip on Linux/macOS; PowerShell on Windows

Linux/macOS:
  ./gradlew build

Windows:
  gradlew.bat build

The first run needs internet access to download Gradle. This change fixes the
launcher bootstrap only; it does not guarantee the mod compiles without any
source/build errors.
