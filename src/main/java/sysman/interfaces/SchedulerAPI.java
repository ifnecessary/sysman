package sysman.interfaces;
import sysman.Types.OutboundData;
import sysman.abstracts.API;

import java.util.List;
import java.util.concurrent.*;
import javax.tools.*;


// mplement ths. does not require JNI.

public interface SchedulerAPI extends ProcessAPI {
    // getting program path aand schedule to execute

    default OutboundData oneTimeTask(String programPath,Boolean isNet){
        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
        // execute  when
        scheduler.schedule(()->{createProcess(programPath,false);},);
        return null;
    }
    default  OutboundData intervalTask(String programPath){

        return null;
    }

}
