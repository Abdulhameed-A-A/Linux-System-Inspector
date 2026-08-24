package com.linuxinspector;

import java.io.IOException;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        SystemInspector inspector = new SystemInspector();

        while (true) {
            System.out.println("\n=== Linux System Inspector ===");
            System.out.println("1. Kernel Information");
            System.out.println("2. Memory Info");
            System.out.println("3. Disk Info");
            System.out.println("4. Network Info");
            System.out.println("5. Full System Report");
            System.out.println("0. Exit");
            System.out.print("Enter choice: ");

            int choice = scanner.nextInt();

            switch (choice) {
                case 1 -> {
                    try {
                        System.out.println(inspector.formatKernelInfo(inspector.parseKernelInfo(inspector.getKernelInfo()), true));
                    } catch (IOException e) {
                        System.err.println("Error running command: " + e.getMessage());
                    }
                }
                case 2 -> {
                    try {
                        System.out.println(inspector.formatMemoryInfo(inspector.parseMemoryInfo(inspector.getMemoryInfo()), true));
                    } catch (IOException e) {
                        System.err.println("Error running command: " + e.getMessage());
                    }
                }
                case 3 -> {
                    try {
                        System.out.println(inspector.formatDiskInfo(inspector.parseDiskInfo(inspector.getDiskInfo(), false), true));
                    } catch (IOException e) {
                        System.err.println("Error running command: " + e.getMessage());
                    }
                }
                case 4 -> {
                    try {
                        System.out.println(inspector.formatNetworkInfo(inspector.parseNetworkInfo(inspector.getNetworkInfo(), false), true));
                    } catch (IOException e) {
                        System.err.println("Error running command: " + e.getMessage());
                    }
                }
                case 5 -> {
                    try {
                        System.out.println(inspector.generateSystemReport());
                    } catch (IOException e) {
                        System.err.println("Error running command: " + e.getMessage());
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
}