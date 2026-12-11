package sysman.interfaces;
import sysman.Types.OutboundData;
import sysman.abstracts.API;

import java.util.List;
import java.util.concurrent.*;
import javax.tools.*;


// mplement ths. does not require JNI.


public interface SchedulerAPI extends ProcessAPI {
    // getting program path aand schedule to execute

    default OutboundData scheduleProcess(String programPath,int runIn,TimeUnit unit, Boolean isNet){
        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(5);
        // execute  when
        scheduler.schedule(()->{createProcess(programPath,false);},runIn,unit);
        return null;
    }

}
