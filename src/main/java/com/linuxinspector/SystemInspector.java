package com.linuxinspector;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

public class SystemInspector {
    List<String> runCommand(String... command) throws IOException {
        List<String> output = new ArrayList<>();

        ProcessBuilder builder = new ProcessBuilder(command);
        Process process = builder.start();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                output.add(line);
            }
        }
        return output;
    }

    List<String> getKernelInfo() throws IOException {
        return runCommand("uname", "-a");
    }

    List<String> getMemoryInfo() throws IOException {
        return runCommand("free", "-h");
    }

    List<String> getDiskInfo() throws IOException {
        return runCommand("df", "-h");
    }

    List<String> getNetworkInfo() throws IOException {
        return runCommand("ip", "a");
    }

    public record Kernel(String os, String kernel, String architecture) {}
    public record Memory(String memoryTotal, String memoryUsed, String freeMemory, String availableMemory, String swapTotal, String usedSwap, String freeSwap) {}
    public record Disk(String mainPartition, String totalSize, String usedSpace, String available, int usage, String status) {}
    public record Network(String ipAddress, String interfaceName, String status) {}

    Kernel parseKernelInfo(List<String> rawOutput) {
        if (rawOutput == null || rawOutput.isEmpty()) {
            return new Kernel("Unknown", "Unknown", "Unknown");
        }
        String[] fields = rawOutput.getFirst().split("\\s+");
        // Usually: Linux hostname kernel-version ... architecture
        String os = fields.length > 0 ? fields[0] : "Unknown";
        String kernel = fields.length > 2 ? fields[2] : "Unknown";
        String architecture = fields.length > 3 ? fields[3] : "Unknown";
        // fallback for arch depending on uname -a output structure
        if (fields.length > 13) {
            architecture = fields[fields.length - 2]; // Sometimes arch is at the end
        }
        return new Kernel(os, kernel, architecture);
    }

    Memory parseMemoryInfo(List<String> rawOutput) {
        if (rawOutput == null || rawOutput.size() < 3) {
            return new Memory("0", "0", "0", "0", "0", "0", "0");
        }
        String[] ramFields = rawOutput.get(1).split("\\s+");
        String[] swapFields = rawOutput.get(2).split("\\s+");

        return new Memory(
                ramFields.length > 1 ? ramFields[1] : "0", 
                ramFields.length > 2 ? ramFields[2] : "0", 
                ramFields.length > 3 ? ramFields[3] : "0", 
                ramFields.length > 6 ? ramFields[6] : "0", 
                swapFields.length > 1 ? swapFields[1] : "0", 
                swapFields.length > 2 ? swapFields[2] : "0", 
                swapFields.length > 3 ? swapFields[3] : "0"
        );
    }

    Disk parseDiskInfo(List<String> rawOutput, boolean isIncluded) {
        if (rawOutput == null || rawOutput.size() < 2) {
            return new Disk("Unknown", "0", "0", "0", 0, "UNKNOWN");
        }

        // Find the root partition "/"
        String[] mainPartitionField = null;
        for (int i = 1; i < rawOutput.size(); i++) {
            String line = rawOutput.get(i).trim();
            String[] fields = line.split("\\s+");
            if (fields.length > 5 && fields[fields.length - 1].equals("/")) {
                mainPartitionField = fields;
                break;
            }
        }

        // Fallback to the first actual drive if "/" isn't found
        if (mainPartitionField == null && rawOutput.size() > 1) {
             mainPartitionField = rawOutput.get(1).trim().split("\\s+");
        }

        if (mainPartitionField == null || mainPartitionField.length < 6) {
             return new Disk("Unknown", "0", "0", "0", 0, "UNKNOWN");
        }

        String mountPoint = mainPartitionField[mainPartitionField.length - 1];
        int percentageUsed = 0;
        try {
            percentageUsed = Integer.parseInt(mainPartitionField[4].replace("%", ""));
        } catch (NumberFormatException ignored) {}

        String status = "HEALTHY";
        if (percentageUsed > 70 && percentageUsed < 90) {
            status = "WARNING";
        } else if (percentageUsed >= 90) {
            status = "CRITICAL";
        }

        return new Disk(mountPoint, mainPartitionField[1], mainPartitionField[2], mainPartitionField[3], percentageUsed, status);
    }

    Network parseNetworkInfo(List<String> rawOutput, boolean isIncluded) {
        String interfaceName = null;
        String status = "UNKNOWN";
        String ip = null;

        if (rawOutput == null) return new Network(ip, interfaceName, status);

        boolean inInterfaceBlock = false;
        String currentInterface = null;
        String currentStatus = null;

        for (String line : rawOutput) {
            line = line.trim();

            // Detect new interface block e.g., "2: eth0: <BROADCAST,MULTICAST,UP,LOWER_UP> ..."
            if (line.matches("^\\d+:\\s+\\w+:.+")) {
                String[] parts = line.split(":");
                if (parts.length >= 2) {
                    currentInterface = parts[1].trim();
                    inInterfaceBlock = !currentInterface.equals("lo"); // Skip loopback
                    
                    if (inInterfaceBlock) {
                        currentStatus = line.contains("state UP") ? "CONNECTED" : "DISCONNECTED";
                    }
                }
            }

            if (inInterfaceBlock && line.startsWith("inet ") && !line.contains("127.0.0.1")) {
                String[] parts = line.split("\\s+");
                if (parts.length > 1) {
                    interfaceName = currentInterface;
                    status = currentStatus;
                    ip = parts[1].split("/")[0].trim();
                    break; // Found the primary active IP
                }
            }
        }

        return new Network(ip, interfaceName, status);
    }

    String formatKernelInfo(Kernel parsedKernelInfo, boolean isIncluded) {
        StringBuilder report = new StringBuilder();
        if (isIncluded) {
            report.append("\n=== KERNEL INFO ===\n");
        }
        report.append("OS: ").append(parsedKernelInfo.os).append("\n");
        report.append("Kernel: ").append(parsedKernelInfo.kernel).append("\n");
        report.append("Architecture: ").append(parsedKernelInfo.architecture).append("\n");
        return report.toString();
    }

    String formatMemoryInfo(Memory parsedMemoryInfo, boolean isIncluded) {
        StringBuilder report = new StringBuilder();
        if (isIncluded) {
            report.append("\n=== MEMORY INFO ===\n");
        }
        report.append("\nRAM").append("\n");
        report.append("Total Memory : ").append(parsedMemoryInfo.memoryTotal).append("\n");
        report.append("Used Memory  : ").append(parsedMemoryInfo.memoryUsed).append("\n");
        report.append("Free Memory  : ").append(parsedMemoryInfo.freeMemory).append("\n");
        report.append("Available    : ").append(parsedMemoryInfo.availableMemory).append("\n");
        report.append("\nSWAP").append("\n");
        report.append("Total Swap : ").append(parsedMemoryInfo.swapTotal).append("\n");
        report.append("Used Swap  : ").append(parsedMemoryInfo.usedSwap).append("\n");
        report.append("Free Swap  : ").append(parsedMemoryInfo.freeSwap).append("\n");
        return report.toString();
    }

    String formatDiskInfo(Disk parsedDiskInfo, boolean isIncluded) {
        StringBuilder report = new StringBuilder();
        if (isIncluded) {
            report.append("\n=== DISK INFORMATION ===\n");
        }
        report.append("=== Main Partition (").append(parsedDiskInfo.mainPartition).append(") ===\n");
        report.append("Total Size : ").append(parsedDiskInfo.totalSize).append("\n");
        report.append("Used Space : ").append(parsedDiskInfo.usedSpace).append("\n");
        report.append("Available  : ").append(parsedDiskInfo.available).append("\n");
        report.append("Usage      : ").append(parsedDiskInfo.usage).append("%\n");
        report.append("Status     : ").append(parsedDiskInfo.status).append("\n");
        return report.toString();
    }

    String formatNetworkInfo(Network parsedNetworkInfo, boolean isIncluded) {
        StringBuilder report = new StringBuilder();
        if (isIncluded) {
            report.append("\n=== NETWORK INFO ===\n");
        }
        report.append("Interface : ").append(parsedNetworkInfo.interfaceName != null ? parsedNetworkInfo.interfaceName : "Unknown").append("\n");
        report.append("Status    : ").append(parsedNetworkInfo.status != null ? parsedNetworkInfo.status : "DISCONNECTED").append("\n");
        report.append("IPV4      : ").append(parsedNetworkInfo.ipAddress != null ? parsedNetworkInfo.ipAddress : "Not Assigned").append("\n");
        return report.toString();
    }

    String generateSystemReport() throws IOException {
        StringBuilder report = new StringBuilder();
        report.append("\n========================\n");
        report.append(" LINUX SYSTEM INSPECTOR\n");
        report.append("========================\n\n");

        report.append("[KERNEL]\n");
        report.append(formatKernelInfo(parseKernelInfo(getKernelInfo()), false)).append("\n");

        report.append("[MEMORY]\n");
        report.append(formatMemoryInfo(parseMemoryInfo(getMemoryInfo()), false)).append("\n");

        report.append("[DISK]\n");
        report.append(formatDiskInfo(parseDiskInfo(getDiskInfo(), false), false)).append("\n");

        report.append("[NETWORK]\n");
        report.append(formatNetworkInfo(parseNetworkInfo(getNetworkInfo(), false), false)).append("\n");

        return report.toString();
    }
}
