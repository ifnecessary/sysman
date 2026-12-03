package sysman.abstracts;
import sysman.Relevant.OutData;


import java.lang.management.ManagementFactory;
import java.lang.management.OperatingSystemMXBean;
import java.lang.management.ThreadInfo;
import java.lang.management.ThreadMXBean;
import java.util.Arrays;


public abstract class SystemFn {
    public static OutData SysInfo(){
       OutData out=new OutData();
       OperatingSystemMXBean osLevel= ManagementFactory.getOperatingSystemMXBean();
       ThreadMXBean threadLevel= ManagementFactory.getThreadMXBean();

       String selfArch= osLevel.getArch();
       String OSv= osLevel.getVersion();
       int cpus=osLevel.getAvailableProcessors();

       long[] tids=threadLevel.getAllThreadIds();
       ThreadInfo[] thInfos= threadLevel.getThreadInfo(tids);

       Arrays.stream(tids).forEach(tid->{

        });


        return out;
    }

}
