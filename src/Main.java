import java.io.IOException;
import java.util.Scanner;

void main() throws IOException {
    Scanner scanner = new Scanner(System.in);
    SystemInspector inspector = new SystemInspector();

    while (true) {
        IO.println("\n=== Linux System Inspector ===");
        IO.println("1. Kernel Information");
        IO.println("2. Memory Info");
        IO.println("3. Disk Info");
        IO.println("4. Network Info");
        IO.println("5. Full System Report");
        IO.println("0. Exit");
        IO.print("Enter choice: ");

        int choice = scanner.nextInt();

        switch (choice) {
            case 1 -> {
                try {
                    IO.println(inspector.formatKernelInfo(inspector.parseKernelInfo(inspector.getKernelInfo()), true));
                } catch (IOException e) {
                    IO.println("Error running command: " + e.getMessage());
                }
            }
            case 2 -> {
                try {
                    IO.println(inspector.formatMemoryInfo(inspector.parseMemoryInfo(inspector.getMemoryInfo()), true));
                } catch (IOException e){
                    IO.println("Error running command: " + e.getMessage());
                }
            }
            case 3 -> {
                try {
                    IO.println(inspector.formatDiskInfo(inspector.parseDiskInfo(inspector.getDiskInfo(), false), true));
                } catch (IOException e){
                    IO.println("Error running command: " + e.getMessage());
                }
            }
            case 4 -> {
                try{
                    IO.println(inspector.formatNetworkInfo(inspector.parseNetworkInfo(inspector.getNetworkInfo(), false), true));
                } catch (IOException e){
                    IO.println("Error running command: " + e.getMessage());
                }
            }
            case 5 -> {
                try {
                    IO.println(inspector.generateSystemReport());
                } catch (IOException e){
                    IO.println("Error running command: " + e.getMessage());
                }
            }
            case 0 -> {
                System.out.println("Exiting...");
                scanner.close();
                return;
            }
            default -> System.out.println("Invalid choice. Try again.");
        }
    }
}