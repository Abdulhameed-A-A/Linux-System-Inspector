# Linux System Inspector

Linux System Inspector is a lightweight, Java-based command-line utility for monitoring and reporting key Linux system metrics. It provides real-time information about the kernel, memory usage, disk space, and network configuration.

## Features

- **Kernel Information:** Displays OS name, Kernel version, and Architecture.
- **Memory Info:** Shows detailed RAM and Swap memory usage (Total, Used, Free, Available).
- **Disk Info:** Inspects the main partition (mounted at `/`), showing usage percentages and health status (HEALTHY, WARNING, CRITICAL).
- **Network Info:** Identifies the primary active network interface, connection status, and IPv4 address.
- **Full System Report:** Generates a comprehensive summary of all the above metrics in one view.

## Requirements

- **Operating System:** Linux (uses native Linux commands like `uname`, `free`, `df`, `ip`)
- **Java:** JDK 21 or higher
- **Build Tool:** Maven

## How to Build and Run

This project uses Maven for dependency management and building.

1. **Clone the repository:**
   ```bash
   git clone <your-repo-url>
   cd "Linux System Inspector"
   ```

2. **Compile and run tests:**
   ```bash
   mvn clean test
   ```

3. **Run the application:**
   You can easily run the application using the Maven Exec Plugin:
   ```bash
   mvn exec:java
   ```

   Alternatively, you can compile and run it manually:
   ```bash
   mvn clean compile
   java -cp target/classes com.linuxinspector.Main
   ```

## Development

- The core logic is housed in `SystemInspector.java`.
- Shell commands are executed via Java's `ProcessBuilder` and the output is parsed into Java `Record` objects.
- Unit tests are located in `src/test/java` and utilize JUnit 5 to ensure parsing logic is robust against different Linux environments.
