package sysman.interfaces;
import sysman.GlobalTypes.InboundData;
import sysman.GlobalTypes.OutboundData;
import sysman.GlobalTypes.SysInfo;
import sysman.GlobalTypes.Thread;

import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import sysman.lib.Jysec.WinLogs;

import javax.print.DocFlavor;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.io.*;
import java.lang.management.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.awt.Toolkit;


// dump sys info
public interface SystemAPI {
     default OutboundData sysInfo(InboundData in,  boolean isNet)  {
       OperatingSystemMXBean osLevel= ManagementFactory.getOperatingSystemMXBean();
       ThreadMXBean threadLevel= ManagementFactory.getThreadMXBean();

       String selfArch= osLevel.getArch();
       String OSv= osLevel.getVersion();
       int cpus=osLevel.getAvailableProcessors();
       HashSet<Thread> threads=new HashSet<Thread>();

       if(!isNet) {
           System.out.println("[*] System Architecture:" + selfArch);
           System.out.println("[*] System Version:" + OSv);
           System.out.println("[*] CPU Count:" + cpus);
           System.out.println("[*] Threads: ");
       }

      long[] tids = threadLevel.getAllThreadIds();
           // useful when multiply thread might work on variable
      AtomicInteger counter = new AtomicInteger();
      counter.set(1);
      Arrays.stream(tids).forEach(tid -> {
      ThreadInfo tinfo = threadLevel.getThreadInfo(tid);
      int priority = tinfo.getPriority();
      String name=tinfo.getThreadName();
      if(!isNet)
        System.out.println("["+counter.getAndIncrement()+ "] Thread "+tinfo.getThreadName()+" Id:"+tid+" Priority:"+priority);
      else {
         threads.add(new Thread(name,tid,priority));
      }
      });

      if(!isNet)
          return new OutboundData();

        SysInfo info=new SysInfo(selfArch,OSv,cpus,threads);
        OutboundData data=new OutboundData();
        // serialize info object for network transmission
        try {
            data.init(info);
        }catch (IOException ignored) {}
        return data;
    }


      default OutboundData sysClipboard(InboundData in, boolean isNet)   {
        Toolkit toolkit= Toolkit.getDefaultToolkit();
        Clipboard clip= toolkit.getSystemClipboard();
        Transferable transferable=clip.getContents(null);
        if(transferable==null)
            return new OutboundData();
        String cb_content="";
        if(transferable.isDataFlavorSupported(DataFlavor.stringFlavor)) {
            try {
                cb_content = (String) transferable.getTransferData(DataFlavor.stringFlavor);
            } catch (UnsupportedFlavorException | IOException e) {
                cb_content = "";
            }
            if (isNet) {
                OutboundData data = new OutboundData();
                try {
                    data.init(cb_content);
                }catch (IOException ignored) {}
                return data;
            } else {
                System.out.println("Current Clipboard Content: "+cb_content);
            }
        }
        return new OutboundData();
    }

    default OutboundData logSysUpdates(InboundData in,  boolean isNet)  {
        HashMap<String, HashMap<String,String>> updates=WinLogs.getRecentSystemUpdates();
        OutboundData data=new OutboundData();
        if(isNet){
            try {
                data.init(updates);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
         return data;
        }

        updates.forEach((s,map)->{
            System.out.println("---------------------------"+s+"------------------------------------");
            System.getProperty("Update                                                  |||    Date");
            map.forEach((k,v)->{
                System.out.println(k+"                                     ||| "+v);
            });
        });
        return data;
    }

}
