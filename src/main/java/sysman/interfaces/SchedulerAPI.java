package sysman.interfaces;
import org.jetbrains.annotations.Nullable;
import sysman.GlobalTypes.OutboundData;

import java.io.IOException;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;


public interface SchedulerAPI {
    default OutboundData scheduleProcess(
           @Nullable String programPath,
           @Nullable Integer runIn,
           @Nullable  TimeUnit unit,
           @Nullable  Boolean isNet
    ){
        OutboundData data = new OutboundData();
        AtomicBoolean failedToStartProgram = new AtomicBoolean(false);
        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(5);
        scheduler.schedule(()->{
            try {
                new ProcessBuilder(programPath).start();
            } catch (IOException e) {
                failedToStartProgram.set(true);
            }
        },runIn,unit);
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
