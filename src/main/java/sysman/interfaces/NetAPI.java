package sysman.interfaces;
import sysman.Types.OutboundData;

import javax.swing.*;
import java.io.IOException;
import java.net.*;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;


// not requiring jni

public interface NetAPI {
    HashMap<Integer, String> PORTS = new HashMap<>(Map.ofEntries(
            Map.entry(20, "FTP-DATA"),
            Map.entry(21, "FTP"),
            Map.entry(22, "SSH"),
            Map.entry(23, "TELNET"),
            Map.entry(25, "SMTP"),
            Map.entry(53, "DNS"),
            Map.entry(67, "DHCP-SERVER"),
            Map.entry(68, "DHCP-CLIENT"),
            Map.entry(69, "TFTP"),
            Map.entry(80, "HTTP"),
            Map.entry(110, "POP3"),
            Map.entry(111, "RPCBIND"),
            Map.entry(123, "NTP"),
            Map.entry(135, "MSRPC"),
            Map.entry(137, "NETBIOS-NS"),
            Map.entry(138, "NETBIOS-DGM"),
            Map.entry(139, "NETBIOS-SSN"),
            Map.entry(143, "IMAP"),
            Map.entry(161, "SNMP"),
            Map.entry(162, "SNMP-TRAP"),
            Map.entry(179, "BGP"),
            Map.entry(389, "LDAP"),
            Map.entry(443, "HTTPS"),
            Map.entry(445, "SMB"),
            Map.entry(465, "SMTPS"),
            Map.entry(500, "IKE"),
            Map.entry(514, "SYSLOG"),
            Map.entry(587, "SMTP-SUBMISSION"),
            Map.entry(631, "IPP"),
            Map.entry(636, "LDAPS"),
            Map.entry(993, "IMAPS"),
            Map.entry(995, "POP3S"),
            Map.entry(1433, "MSSQL"),
            Map.entry(1521, "ORACLE"),
            Map.entry(2049, "NFS"),
            Map.entry(3306, "MYSQL"),
            Map.entry(3389, "RDP"),
            Map.entry(5432, "POSTGRESQL"),
            Map.entry(5900, "VNC"),
            Map.entry(5985, "WINRM-HTTP"),
            Map.entry(5986, "WINRM-HTTPS"),
            Map.entry(6379, "REDIS"),
            Map.entry(8080, "HTTP-ALT"),
            Map.entry(8443, "HTTPS-ALT"),
            Map.entry(9200, "ELASTICSEARCH"),
    ));


    // function is built by ai
    private  long toLong(byte[] b) {
        return ((b[0] & 0xFFL) << 24) | ((b[1] & 0xFFL) << 16)
                | ((b[2] & 0xFFL) << 8)  |  (b[3] & 0xFFL);
    }
    // function built by ai
    private  String toIp(long a) {
        return ((a >>> 24) & 0xFF) + "." + ((a >>> 16) & 0xFF) + "."
                + ((a >>> 8) & 0xFF) + "." + (a & 0xFF);
    }

    // thread --- per host
    // 15 port one thread
    private boolean tcpScan(String target,HashMap<String,ArrayList<Integer>> scanned)  throws IOException {

            InetAddress host=InetAddress.getByName(target);
            if(!host.isReachable(5))
                return false;
            if(!scanned.containsKey(target))
                scanned.put(target,new ArrayList<>());

           int targetPortCount= PORTS.size();
           int perThreadPortCount=targetPortCount/5; // 9 port per thread

            // thread scans 9 ports


            for(Map.Entry<Integer,String> port:PORTS.entrySet() ){
                // looping through ports
                new Thread(()->{
                    Socket sock=new Socket();
                    SocketAddress sockAddr=new InetSocketAddress(host,port.getKey());
                    try {
                        sock.connect(sockAddr);
                        scanned.get(target).add(port.getKey());
                        sock.close();
                    } catch (IOException ignored) {}

                });
            }



            return true;
    }

    private boolean udpScan(String target,HashMap<String,ArrayList<Integer>> scanned) throws SocketException {


            return true;
    }

    private int scanSubnet(InterfaceAddress ia,String protocol){
        InetAddress addr = ia.getAddress();

        int prefix = ia.getNetworkPrefixLength();
        long ip = toLong(addr.getAddress());
        long mask = prefix == 0 ? 0 : (0xFFFFFFFFL << (32 - prefix)) & 0xFFFFFFFFL;
        long network = ip & mask;
        long broadcast = network | (~mask & 0xFFFFFFFFL);

        if (protocol.equalsIgnoreCase("tcp")) {
            for (long candidate = network + 1; candidate < broadcast; candidate++) {
                if (candidate == ip) continue;   // self
                String target = toIp(candidate);
                // per host thread
                Thread scanner = new Thread(() -> {
                    try {
                        tcpScan(target, scannedOutput);
                    } catch (SocketException ignored) {
                    }

                });
                scanner.setDaemon(true);
                scanner.start();

            }


        } else if (protocol.equalsIgnoreCase("udp")) {
            Thread scanner = new Thread(() -> {
                try {
                    udpScan(target, scannedOutput);
                } catch (SocketException ignored) {
                }

            });
            scanner.setDaemon(true);
            scanner.start();
        }
        return 0;
    }

    private int scanInterface(NetworkInterface nic,String protocol) throws IOException {

        for (InterfaceAddress ia : nic.getInterfaceAddresses()) {
            InetAddress addr = ia.getAddress();
            if (!(addr instanceof Inet4Address)) continue;
            new Thread(()->{
                scanSubnet(ia,protocol);
            }).start();


        }


        return 0;
    }


    default int scan(String protocol,boolean isNet) throws SocketException {
        if(!protocol.equalsIgnoreCase("tcp") && !protocol.equalsIgnoreCase("udp")) {
            return -1;
        }

        HashMap<String, ArrayList<Integer>> scannedOutput=new HashMap<>();
        Enumeration<NetworkInterface> nics = NetworkInterface.getNetworkInterfaces();

        // flow hierarchy
        // nic ---> subnet ----> targets ----> ports
        //  nic per thread
        // subnet per thread
        //  target per thread
        //  one  thread for all ports

        while (nics.hasMoreElements()) {

            NetworkInterface nic = nics.nextElement();
            if (!nic.isUp() || nic.isLoopback()) continue;
            new Thread(()->{
                    try {
                        scanInterface(nic,protocol);
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }).start();

        }

        return 0;
}
}
