import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

public class SystemInspector {
    List<String> runCommand(String... command)throws IOException{
        List<String> output = new ArrayList<>();

        ProcessBuilder builder = new ProcessBuilder(command);
        Process process = builder.start();

        BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream())
        );
        String line;

        while((line = reader.readLine()) != null){
            output.add(line);
        }

        return output;
    }

    List<String> getKernelInfo()throws IOException{
        return runCommand("uname", "-a");
    }

    List<String> getMemoryInfo()throws IOException{
        return runCommand("free", "-h");
    }

    List<String> getDiskInfo()throws IOException{
        return runCommand("df", "-h");
    }

    List<String> getNetworkInfo()throws IOException{
        return runCommand("ip", "a");
    }

    String formatKernelInfo(List<String> rawOutput, boolean isIncluded){
        String[] fields = rawOutput.getFirst().split(" ");
        StringBuilder report = new StringBuilder();

        if(isIncluded){
            report.append("\n=== KERNEL INFO ===\n");
        }
        report.append("OS: ").append(fields[0]).append("\n");
        report.append("Kernel: ").append(fields[2]).append("\n");
        report.append("Architecture: ").append(fields[12]).append("\n");

        return report.toString();
    }

    String formatMemoryInfo(List<String> rawOutput, boolean isIncluded){
        String[] ramField = rawOutput.get(1).split("\\s+");
        String[] swapField = rawOutput.get(2).split("\\s+");

        StringBuilder report = new StringBuilder();

        if(isIncluded){
            report.append("\n=== MEMORY INFO ===\n");
        }
        report.append("\nRAM").append("\n");
        report.append("Total Memory : ").append(ramField[1]).append("\n");
        report.append("Used Memory  : ").append(ramField[2]).append("\n");
        report.append("Free Memory  : ").append(ramField[3]).append("\n");
        report.append("Available    : ").append(ramField[6]).append("\n");

        report.append("\nSWAP").append("\n");
        report.append("Total Swap : ").append(swapField[1]).append("\n");
        report.append("Used Swap  : ").append(swapField[2]).append("\n");
        report.append("Free Swap  : ").append(swapField[3]).append("\n");

        return report.toString();
    }

    String formatDiskInfo(List<String> rawOutput, boolean isIncluded){
        String[] mainPartitionField = rawOutput.get(2).trim().split("\\s+");

        int percentageUsed = Integer.parseInt(mainPartitionField[4].substring(0, 1));
        String status;

        if (percentageUsed < 70){
            status = "HEALTHY";
        } else if(percentageUsed > 70 && percentageUsed < 90) {
            status = "WARNING";
        } else {
            status = "CRITICAL";
        }

        StringBuilder report = new StringBuilder();

        if(isIncluded){
            report.append("\n=== DISK INFORMATION ===");
        }
        report.append("\nMain Partition (").append(mainPartitionField[5]).append(")\n");
        report.append("Total Size : ").append(mainPartitionField[1]).append("\n");
        report.append("Used Space : ").append(mainPartitionField[2]).append("\n");
        report.append("Available  : ").append(mainPartitionField[3]).append("\n");
        report.append("Usage      : ").append(percentageUsed).append("%\n");
        report.append("Status     : ").append(status).append("\n");

        return report.toString();
    }

    String formatNetworkInfo(List<String> rawOutput, boolean isIncluded){
        StringBuilder report = new StringBuilder();

        String ipAddress = null;
        String interfaceName = null;
        String status = "DISCONNECTED";

        for (String line : rawOutput){
            line = line.trim();

            if(line.contains("wlp") && !line.contains("10.95.76.222/24")){
                String[] parts = line.split("\\s+");
                if(parts.length > 1){
                    interfaceName = parts[1].replace(":", "");
                }
                if(line.toLowerCase().contains("state up")){
                    status = "CONNECTED";
                }
            }

            if(line.startsWith("inet ") && !line.contains("127.0.0.1")) {
                String[] parts = line.split("\\s+");
                if(parts.length > 1){
                    ipAddress = parts[1].split("/")[0];
                }
            }
        }

        if(isIncluded){
            report.append("\n=== NETWORK INFO ===\n");
        }
        report.append("Interface : ").append(interfaceName != null ? interfaceName : "Unknown").append("\n");
        report.append("Status    : ").append(status).append("\n");
        report.append("IPV4      : ").append(ipAddress != null ? ipAddress : "Not Assigned").append("\n");

        return report.toString();
    }

    String generateSystemReport () throws IOException {
        StringBuilder report = new StringBuilder();

        report.append("""
                \n========================
                 LINUX SYSTEM INSPECTOR
                ========================
                
                """);

        report.append("[KERNEL]");
        report.append(formatKernelInfo(getKernelInfo(), false)).append("\n");

        report.append("[MEMORY]");
        report.append(formatMemoryInfo(getMemoryInfo(), false)).append("\n");

        report.append("[DISK]");
        report.append(formatDiskInfo(getMemoryInfo(), false)).append("\n");

        report.append("[NETWORK]");
        report.append(formatNetworkInfo(getNetworkInfo(), false)).append("\n");

        return report.toString();
    }
}
