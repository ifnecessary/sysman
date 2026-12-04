package sysman.abstracts;
import sysman.Relevant.OutData;
import sysman.Relevant.SysInfo;
import sysman.Relevant.Thread;


import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.io.*;
import java.lang.management.ManagementFactory;
import java.lang.management.OperatingSystemMXBean;
import java.lang.management.ThreadInfo;
import java.lang.management.ThreadMXBean;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashSet;
import java.util.concurrent.atomic.AtomicInteger;
import java.awt.Toolkit;


// dump sys info
public abstract class SystemFn {
    public static OutData sysInfo(boolean isNet)  {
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
          return null;

        SysInfo info=new SysInfo(selfArch,OSv,cpus,threads);
        // serialize info object for network transmission
        try(ByteArrayOutputStream baos=new ByteArrayOutputStream()) {
            ObjectOutputStream oos = new ObjectOutputStream(baos);
            oos.writeObject(info);
            byte[] onWire = baos.toByteArray();
            OutData out = new OutData();
            // remote client knows and has access to class to deserialize
            // such classes are stored in package Relevant
            out.init(onWire.length, onWire);
            return out;
        }catch (Exception e) {
            System.err.println(e.toString());
            System.exit(-1);
        }
        return null;
    }


    public static OutData sysClipboard(boolean isNet)   {
        Toolkit toolkit= Toolkit.getDefaultToolkit();
        Clipboard clip= toolkit.getSystemClipboard();
        Transferable transferable=clip.getContents(null);
        String cb_content="";
        if(transferable.isDataFlavorSupported(DataFlavor.stringFlavor)) {
            try {
                cb_content = (String) transferable.getTransferData(DataFlavor.stringFlavor);
            } catch (UnsupportedFlavorException | IOException e) {
                cb_content = "";
            }
            if (isNet) {
                OutData data = new OutData();
                // encodes string with UTF-8 encoding system
                // in memory raw cb_content is stored with ASCII/UTF-8 encoding system.
                byte[] bytes = cb_content.getBytes(StandardCharsets.UTF_8);
                data.init(bytes.length, bytes);
                return data;
            } else {
                System.out.println("Current Clipboard Content: "+cb_content);
            }
        }
        return null;
    }

}
