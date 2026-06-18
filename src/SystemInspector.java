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

    private record Kernel(String os, String kernel, String architecture){}
    private record Memory(String memoryTotal, String memoryUsed, String freeMemory, String availableMemory, String swapTotal, String usedSwap, String freeSwap){}
    private record Disk(String mainPartition, String totalSize, String usedSpace, String available, int usage, String status){}
    private record Network(String ipAddress, String interfaceName, String status){}

    Kernel parseKernelInfo(List<String> rawOutput){
        String[] fields = rawOutput.getFirst().split("\\s+");

        //fields[0] - os, fields[1] - kernel, fields[2] - architecture
        return new Kernel(fields[0], fields[2], fields[3]);
    }

    Memory parseMemoryInfo(List<String> rawOutput) {
        String[] ramFields = rawOutput.get(1).split("\\s+");
        String[] swapFields = rawOutput.get(2).split("\\s+");

        //rawFields[1] - Total Memory, rawFields[2] - Used Memory, rawFields[3] - Free Memory, rawFields[6] - Available Memory
        //swapFields[1] - Total Swap, swapFields[2] - Used Swap, swapFields[3] - Free Swap
        return new Memory(ramFields[1], ramFields[2], ramFields[3], ramFields[6], swapFields[1], swapFields[2], swapFields[3]);
    }

    Disk parseDiskInfo(List<String> rawOutput, boolean isIncluded) {
        String[] mainPartitionField = rawOutput.get(2).trim().split("\\s+");

        String mountPoint = mainPartitionField[mainPartitionField.length - 1];
        int percentageUsed = Integer.parseInt(mainPartitionField[4].replace("%", ""));
        String status;

        if (percentageUsed < 70) {
            status = "HEALTHY";
        } else if (percentageUsed > 70 && percentageUsed < 90) {
            status = "WARNING";
        } else {
            status = "CRITICAL";
        }

        //mainPartitionField[1] - Total Size, mainPartitionField[2] - Used Space, mainPartitionField[3] - Available Space
        return new Disk(mountPoint, mainPartitionField[1], mainPartitionField[2], mainPartitionField[3], percentageUsed, status);
    }

    Network parseNetworkInfo(List<String> rawOutput, boolean isIncluded){
        String interfaceName = null;
        String status = null;
        String ip = null;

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

            if(line.contains("inet ") && !line.contains("127.0.0.1")){
                String[] parts = line.split("\\s+");

                if(parts.length > 1){
                    ip = parts[1].split("/")[0].trim();
                }
            }
        }

        if(status == null){
            status = "UNKNOWN";
        }

        return new Network(ip, interfaceName, status);
    }

    String formatKernelInfo(Kernel parsedKernelInfo, boolean isIncluded){
        StringBuilder report = new StringBuilder();

        if(isIncluded){
            report.append("\n=== KERNEL INFO ===");
        }

        report.append("OS: ").append(parsedKernelInfo.os).append("\n");
        report.append("Kernel: ").append(parsedKernelInfo.kernel).append("\n");
        report.append("Architecture: ").append(parsedKernelInfo.architecture).append("\n");

        return report.toString();
    }

    String formatMemoryInfo(Memory parsedMemoryInfo, boolean isIncluded){
        StringBuilder report = new StringBuilder();

        if(isIncluded){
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

    String formatDiskInfo(Disk parsedKernelInfo, boolean isIncluded){
        StringBuilder report = new StringBuilder();

        if (isIncluded){
            report.append("\n=== DISK INFORMATION ===");
        }

        report.append("\n=== Main Partition (").append(parsedKernelInfo.mainPartition).append("\n");
        report.append("Total Size : ").append(parsedKernelInfo.totalSize).append("\n");
        report.append("Used Space : ").append(parsedKernelInfo.usedSpace).append("\n");
        report.append("Available  : ").append(parsedKernelInfo.available).append("\n");
        report.append("Usage      : ").append(parsedKernelInfo.usage).append("%\n");
        report.append("Status     : ").append(parsedKernelInfo.status).append("\n");

        return report.toString();
    }

    String formatNetworkInfo(Network parsedNetworkInfo, boolean isIncluded){
        StringBuilder report = new StringBuilder();

        if (isIncluded) {
            report.append("\n=== NETWORK INFO ===\n");
        }

        report.append("Interface : ").append(parsedNetworkInfo.interfaceName != null ? parsedNetworkInfo.interfaceName : "Unknown").append("\n");
        report.append("Status    : ").append(parsedNetworkInfo.status != null ? parsedNetworkInfo.status : "DISCONNECTED").append("\n");
        report.append("IPV4      : ").append(parsedNetworkInfo.ipAddress != null ? parsedNetworkInfo.ipAddress : "Not Assigned").append("\n");

        return report.toString();
    }

    String generateSystemReport () throws IOException {
        StringBuilder report = new StringBuilder();

        report.append("""
                \n========================
                 LINUX SYSTEM INSPECTOR
                ========================
                
                """);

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
