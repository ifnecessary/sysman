package sysman.abstracts;
import sysman.Relevant.OutData;
import sysman.Relevant.SysInfo;
import sysman.Relevant.Thread;


import java.lang.management.ManagementFactory;
import java.lang.management.OperatingSystemMXBean;
import java.lang.management.ThreadInfo;
import java.lang.management.ThreadMXBean;
import java.util.Arrays;
import java.util.HashSet;
import java.util.concurrent.atomic.AtomicInteger;


// dump sys info
public abstract class SystemFn {

    public static OutData sysInfo(boolean isNet){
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
        // serialize info object


        OutData out=new OutData();
        return out;
    }

}
