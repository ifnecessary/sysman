package sysman.interfaces;

import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.net.*;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;


// not requiring jni


// each function of NetAPI can be used as separate routine.
// it is built liike this deliberately to be reused component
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
            Map.entry(9200, "ELASTICSEARCH")
    ));


    // toLong() function is built by ai
    private  long toLong(byte[] b) {
        return ((b[0] & 0xFFL) << 24) | ((b[1] & 0xFFL) << 16)
                | ((b[2] & 0xFFL) << 8)  |  (b[3] & 0xFFL);
    }
    // toIp() function built by ai
    private  String toIp(long a) {
        return ((a >>> 24) & 0xFF) + "." + ((a >>> 16) & 0xFF) + "."
                + ((a >>> 8) & 0xFF) + "." + (a & 0xFF);
    }


    private ArrayList<Integer> L4Scan(String target,String protocol)  throws IOException {

            InetAddress host=InetAddress.getByName(target);
            if(!host.isReachable(5)){
                return null;
            }
            ArrayList<Integer> ports=new ArrayList<>();
            for(Map.Entry<Integer,String> port:PORTS.entrySet()){
                    Socket sock=new Socket();
                    SocketAddress sockAddr=new InetSocketAddress(host,port.getKey());
                    try {
                        sock.connect(sockAddr);
                        ports.add(port.getKey());
                        sock.close();
                    } catch (IOException ignored) {}
            }
            return ports;
    }



    private HashMap<String, ArrayList<Integer>> scanSubnet(InterfaceAddress ia, String protocol) {
        InetAddress addr = ia.getAddress();
        int prefix = ia.getNetworkPrefixLength();
        long ip = toLong(addr.getAddress());
        long mask = prefix == 0 ? 0 : (0xFFFFFFFFL << (32 - prefix)) & 0xFFFFFFFFL;
        long network = ip & mask;
        long broadcast = network | (~mask & 0xFFFFFFFFL);
        // host ip <---> [list of opened ports]
        HashMap<String, ArrayList<Integer>> scannedOutput=new HashMap<>();
        for (long candidate = network + 1; candidate < broadcast; candidate++) {
                if (candidate == ip) continue;   // self
                String target = toIp(candidate);

                new Thread(() -> {
                    try {
                    @Nullable
                    ArrayList<Integer> openedPorts=L4Scan(target, protocol);
                    if(openedPorts!=null){
                        scannedOutput.put(target, openedPorts);
                    }
                    } catch (IOException ignored) {}
                }).start();
        }
        if(!scannedOutput.isEmpty())
             return scannedOutput;
        return null;
    }

    private ArrayList<HashMap<String,ArrayList<Integer>>> scanInterface(
            NetworkInterface nic,
            String protocol
    ) throws IOException {

        ArrayList<HashMap<String,ArrayList<Integer>>> listOfHostPorts=new ArrayList<>();

        for (InterfaceAddress ia : nic.getInterfaceAddresses()) {
            InetAddress addr = ia.getAddress();
            if (!(addr instanceof Inet4Address)) continue;
            new Thread(()->{
             String selfAddress=addr.getHostName();
             @Nullable
             HashMap<String,ArrayList<Integer>> res= scanSubnet(ia,protocol);
             if(res!=null)
                 listOfHostPorts.add(res);
            }).start();
        }
        return listOfHostPorts;
    }


    default  ArrayList<HashMap<String,ArrayList<Integer>>> scan(String protocol,boolean isNet) throws SocketException {
        if(!protocol.equalsIgnoreCase("tcp") && !protocol.equalsIgnoreCase("udp")) {
            return -1;
        }

        Enumeration<NetworkInterface> nics = NetworkInterface.getNetworkInterfaces();
        ArrayList<HashMap<String,ArrayList<Integer>>> scanedRes=new ArrayList<>();

        while (nics.hasMoreElements()) {

            NetworkInterface nic = nics.nextElement();
            if (!nic.isUp() || nic.isLoopback()) continue;
            // if iface is not down and is not loopback
            // on each iface separate thread is working
            new Thread(()->{
                    try {
                    ArrayList<HashMap<String,ArrayList<Integer>>> scannedIface=scanInterface(nic,protocol);
                    scanedRes.addAll(scannedIface);
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }).start();
        }

        return scanedRes;
}

}
