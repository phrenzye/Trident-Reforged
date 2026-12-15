Windows build helper

- Install Java 25 and ensure `java -version` reports major version 25.
- Double-click build.bat.
- On first run, the script downloads Gradle 9.9.1 and verifies its official SHA-256.
- The resulting mod JAR, if the build succeeds, is written to build\\libs.
- IntelliJ IDEA and a separately installed Gradle are not required.
