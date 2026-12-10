package sysman.interfaces;
import sysman.Types.OutboundData;

import java.lang.reflect.Array;
import java.net.*;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;


// not requiring jni

public interface NetAPI {

    private OutboundData getUpNics() throws SocketException {
        ArrayList<HashMap<String,String>> subnets = new ArrayList<>();
        Enumeration<NetworkInterface> nics= NetworkInterface.getNetworkInterfaces();
       while(nics.hasMoreElements()){
          NetworkInterface nic= nics.nextElement();

          if(!nic.isUp() && !nic.isLoopback() && !nic.isVirtual() && !nic.isPointToPoint())
              continue;
        nic.inetAddresses()
                 .filter(addr->{return addr instanceof Inet4Address;})
                 .forEach(addr -> {
                   String self= addr.getHostAddress();

                 });

       }
    }

    // thread --- per host
    // 15 port one thread
    default OutboundData tcpScan(){

    }

    default OutboundData udpScan(){

    }

}
