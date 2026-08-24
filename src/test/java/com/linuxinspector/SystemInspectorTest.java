package com.linuxinspector;

import org.junit.jupiter.api.Test;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class SystemInspectorTest {

    private final SystemInspector inspector = new SystemInspector();

    @Test
    public void testParseKernelInfo() {
        List<String> mockOutput = List.of(
                "Linux myhostname 6.8.0-31-generic #31-Ubuntu SMP PREEMPT_DYNAMIC Sat Apr 20 00:40:06 UTC 2024 x86_64 x86_64 x86_64 GNU/Linux"
        );

        SystemInspector.Kernel kernel = inspector.parseKernelInfo(mockOutput);

        assertEquals("Linux", kernel.os());
        assertEquals("6.8.0-31-generic", kernel.kernel());
        assertEquals("x86_64", kernel.architecture());
    }

    @Test
    public void testParseMemoryInfo() {
        List<String> mockOutput = Arrays.asList(
                "               total        used        free      shared  buff/cache   available",
                "Mem:            15Gi       4.5Gi       2.1Gi       1.2Gi       8.4Gi        10Gi",
                "Swap:          4.0Gi          0B       4.0Gi"
        );

        SystemInspector.Memory memory = inspector.parseMemoryInfo(mockOutput);

        assertEquals("15Gi", memory.memoryTotal());
        assertEquals("4.5Gi", memory.memoryUsed());
        assertEquals("2.1Gi", memory.freeMemory());
        assertEquals("10Gi", memory.availableMemory());
        
        assertEquals("4.0Gi", memory.swapTotal());
        assertEquals("0B", memory.usedSwap());
        assertEquals("4.0Gi", memory.freeSwap());
    }

    @Test
    public void testParseDiskInfo() {
        List<String> mockOutput = Arrays.asList(
                "Filesystem      Size  Used Avail Use% Mounted on",
                "tmpfs           1.6G  2.3M  1.6G   1% /run",
                "/dev/nvme0n1p2  468G   50G  395G  12% /",
                "tmpfs           7.8G     0  7.8G   0% /dev/shm"
        );

        SystemInspector.Disk disk = inspector.parseDiskInfo(mockOutput, false);

        assertEquals("/", disk.mainPartition());
        assertEquals("468G", disk.totalSize());
        assertEquals("50G", disk.usedSpace());
        assertEquals("395G", disk.available());
        assertEquals(12, disk.usage());
        assertEquals("HEALTHY", disk.status());
    }
    
    @Test
    public void testParseDiskInfoCritical() {
        List<String> mockOutput = Arrays.asList(
                "Filesystem      Size  Used Avail Use% Mounted on",
                "/dev/sda1       100G   95G    5G  95% /"
        );

        SystemInspector.Disk disk = inspector.parseDiskInfo(mockOutput, false);

        assertEquals(95, disk.usage());
        assertEquals("CRITICAL", disk.status());
    }

    @Test
    public void testParseNetworkInfo() {
        List<String> mockOutput = Arrays.asList(
                "1: lo: <LOOPBACK,UP,LOWER_UP> mtu 65536 qdisc noqueue state UNKNOWN group default qlen 1000",
                "    link/loopback 00:00:00:00:00:00 brd 00:00:00:00:00:00",
                "    inet 127.0.0.1/8 scope host lo",
                "2: enp3s0: <BROADCAST,MULTICAST,UP,LOWER_UP> mtu 1500 qdisc fq_codel state UP group default qlen 1000",
                "    link/ether 11:22:33:44:55:66 brd ff:ff:ff:ff:ff:ff",
                "    inet 192.168.1.50/24 brd 192.168.1.255 scope global dynamic noprefixroute enp3s0"
        );

        SystemInspector.Network network = inspector.parseNetworkInfo(mockOutput, false);

        assertEquals("enp3s0", network.interfaceName());
        assertEquals("192.168.1.50", network.ipAddress());
        assertEquals("CONNECTED", network.status());
    }
}
