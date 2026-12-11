package sysman.interfaces;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import sysman.Types.OutboundData;

import javax.sound.sampled.Port;
import java.io.IOException;
import java.net.*;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;



// not requiring jni


// each function of NetAPI can be used as separate routine.
// it is built liike this deliberately to be reused component
public interface NetAPI {
    record PortPair<A,B>(A service,B number) {}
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
            Map.entry(9200, "ELASTICSEARCH")
    ));


    // toLong() function is built by ai
    private long toLong(byte[] b) {
        return ((b[0] & 0xFFL) << 24) | ((b[1] & 0xFFL) << 16)
                | ((b[2] & 0xFFL) << 8) | (b[3] & 0xFFL);
    }

    // toIp() function built by ai
    private String toIp(long a) {
        return ((a >>> 24) & 0xFF) + "." + ((a >>> 16) & 0xFF) + "."
                + ((a >>> 8) & 0xFF) + "." + (a & 0xFF);
    }


    private ArrayList<PortPair<String,Integer>>  tcpScan(String target, String protocol,boolean isNet) throws IOException {
        InetAddress host = InetAddress.getByName(target);
        if (!host.isReachable(3000)) {
            // sends ICMP packets which might get blocked by some kernel networking modules
            // but for this case its okay
            return null;
        }
        if(!isNet) {
            System.out.println(target+" is up!");
        }
        ArrayList<PortPair<String,Integer>> ports = new ArrayList<>();
            for (Map.Entry<Integer, String> port : PORTS.entrySet()) {
                Socket sock = new Socket();
                SocketAddress sockAddr = new InetSocketAddress(host, port.getKey());
                try {
                    sock.connect(sockAddr);
                    ports.add((new PortPair<>(port.getValue(), port.getKey())));
                    sock.close();
                } catch (IOException ignored) {
                    // executes if port is closed
                }
            }
        if(ports.isEmpty())
                return null;
        return ports;
    }


    private HashMap<String,ArrayList<PortPair<String,Integer>>> scanSubnet(InterfaceAddress ia, String protocol,boolean isNet) {
        InetAddress addr = ia.getAddress();
        int prefix = ia.getNetworkPrefixLength();
        long ip = toLong(addr.getAddress());
        long mask = prefix == 0 ? 0 : (0xFFFFFFFFL << (32 - prefix)) & 0xFFFFFFFFL;
        long network = ip & mask;
        long broadcast = network | (~mask & 0xFFFFFFFFL);
        HashMap<String, ArrayList<PortPair<String,Integer>>> scannedOutput = new HashMap<>();
        for (long candidate = network + 1; candidate < broadcast; candidate++) {
            if (candidate == ip) continue;   // self
            String target = toIp(candidate);
            new Thread(() -> {
                try {
                    ArrayList<PortPair<String,Integer>>  openedPorts = tcpScan(target, protocol,isNet);
                    if (openedPorts != null) {
                        scannedOutput.put(target, openedPorts);
                        if(!isNet){
                            System.out.println("Opened ports on "+ target);
                            openedPorts.forEach((portData) -> {
                                System.out.println("Service: "+portData.service+" Port: "+portData.number);
                            });
                        }
                    }
                } catch (IOException ignored) {
                }
            }).start();
        }
        if (!scannedOutput.isEmpty())
            return scannedOutput;
        return null;
    }

    private ArrayList<HashMap<String, ArrayList<PortPair<String,Integer>>>> scanInterface(
            NetworkInterface nic,
            String protocol,
            boolean isNet
    ) throws IOException {

        // why like this?
        ArrayList<HashMap<String,ArrayList<PortPair<String,Integer>>>> listOfHostPorts = new ArrayList<>();

        for (InterfaceAddress ia : nic.getInterfaceAddresses()) {
            InetAddress addr = ia.getAddress();
            if (!(addr instanceof Inet4Address)) continue;

            if(!isNet){
                System.out.println("Scanning subnet of: " +addr.getHostName());
            }
            // separate threads scanning each subnet
            new Thread(() -> {
                HashMap<String,ArrayList<PortPair<String,Integer>>> res = scanSubnet(ia, protocol,isNet);
                if (res != null)
                    listOfHostPorts.add(res);
            }).start();
        }
        return listOfHostPorts;
    }


    public default OutboundData scan(String protocol, boolean isNet) throws SocketException {
        OutboundData data = new OutboundData();
        if (!protocol.equalsIgnoreCase("tcp") && !protocol.equalsIgnoreCase("udp")) {
            return data;
        }

        Enumeration<NetworkInterface> nics = NetworkInterface.getNetworkInterfaces();
        ArrayList<HashMap<String, ArrayList<PortPair<String,Integer>>>> scanedRes = new ArrayList<>();

        while (nics.hasMoreElements()) {
            NetworkInterface nic = nics.nextElement();
            if (!nic.isUp() || nic.isLoopback()) continue;
            // if iface is not down and is not loopback
            // on each iface separate thread is working
            new Thread(() -> {
                try {
                    ArrayList<HashMap<String, ArrayList<PortPair<String,Integer>>>> scannedIface = scanInterface(nic, protocol,isNet);
                    scanedRes.addAll(scannedIface);
                } catch (IOException ignored) {
                }
            }).start();
        }
        // should be blocked execution till all thread finishes
        try {
            data.init(scanedRes);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return data;
    }
}
