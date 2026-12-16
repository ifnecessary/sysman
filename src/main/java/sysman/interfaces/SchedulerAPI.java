package sysman.interfaces;
import org.jetbrains.annotations.Nullable;
import sysman.GlobalTypes.InboundData;
import sysman.GlobalTypes.OutboundData;

import java.io.IOException;
import java.util.ArrayList;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;


public interface SchedulerAPI extends APIConfig {
    default OutboundData scheduleProcess(
            InboundData in,
           Boolean isNet
    ){
        if(!isNet)
            locScheduleProc(in);
        valScheduleProc(in);
        ArrayList<Object> args=in.getArguments();
        String programPath=args.getFirst().toString();
        int runIn=(Integer) args.get(1);
        String timeUnit_=(String) args.get(2);
        TimeUnit timeUnit=TimeUnit.MINUTES;
        if(timeUnit_.equals("SECONDS"))
            timeUnit=TimeUnit.SECONDS;
        if(timeUnit_.equals("MINUTES"))
            timeUnit=TimeUnit.MINUTES;
        if(timeUnit_.equals("HOURS"))
            timeUnit=TimeUnit.HOURS;
        OutboundData data = new OutboundData();
        AtomicBoolean failedToStartProgram = new AtomicBoolean(false);
        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(5);
        scheduler.schedule(()->{
            try {
                new ProcessBuilder(programPath).start();
            } catch (IOException e) {
                failedToStartProgram.set(true);
            }
        },runIn,timeUnit);
        if(failedToStartProgram.get()){
            return data;
        }
        try {
            data.init(true);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return data;
    }

}
