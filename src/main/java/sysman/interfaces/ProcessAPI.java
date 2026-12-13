package sysman.interfaces;

import sysman.GlobalTypes.InboundData;
import sysman.GlobalTypes.OutboundData;
import sysman.GlobalTypes.Processc;

import java.io.*;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
// will import my library

// static methods
// windows process methods
// might include native binary binding


public interface ProcessAPI extends APIConfig {

    default OutboundData dumpProcesses(InboundData in,Boolean isNet){
        // Stream is reference to data with useful methods
        ArrayList<Processc> processes_ls=new ArrayList<>();
        Stream<ProcessHandle> processes=ProcessHandle.allProcesses();
        processes.forEach(process->{
            ProcessHandle.Info info = process.info();
            String user= info.user().orElse("-");
            long pid=process.pid();
            Stream<ProcessHandle> children=process.children();
            String name=process.toString();
            Processc p= new Processc(user,name,pid);
            children.forEach(child->{
                p.addChild(new Processc(
                        child.info().user().orElse("-"),
                        child.toString(),
                        child.pid()
                ));
            });
            processes_ls.add(p);
        });
        // below ArrayList is serialized and then wrap by OutboundData class object
        if(isNet) {
            OutboundData data=new OutboundData();
            try {
                data.init(processes_ls);
            } catch (IOException ignored) {}
            return data;
        }
        else {
            processes_ls.forEach(process->{
                process.dump(true);
            });
        }
       return null;
    }


    default  OutboundData createProcess(InboundData in, Boolean isNet){
        if(!isNet)
            locCreateProcess(in);
        if(valCrTermProcess(in))
            return validationFail();

        String executable=in.getArguments().getFirst().toString();
        long pid=0;
        try {
            Process process = new ProcessBuilder(executable).start();
            pid = process.pid();
        }catch (IOException e){
            pid=-1;
        }
        if(isNet) {
            ByteBuffer buff = ByteBuffer.allocate(Long.BYTES);
            buff.putLong(pid);
            byte[] arr = buff.array();
            OutboundData data = new OutboundData();
            data.init(arr);
            return data;
        }
        System.out.println("[*] Process has been created with PID: "+pid);
        return null;
    }

    default OutboundData terminateProcess(InboundData in, Boolean  isNet){
       // Atomic concept implements "if (condition) then update" approach
        // in multi threaded program it prevents race conditions
        if(!isNet)
            locTerminateProcess(in);
        if(valCrTermProcess(in))
            return validationFail();
        String pid=in.getArguments().getFirst().toString();
       AtomicInteger status= new AtomicInteger();
       Optional<ProcessHandle> p= ProcessHandle.of(Integer.parseInt(pid));
       p.ifPresent(handle->{
           if(handle.destroy())
               status.set(1); // 1 = true
       });
       if(isNet) {
           OutboundData data = new OutboundData();
           ByteBuffer buff = ByteBuffer.allocate(Integer.BYTES);
           buff.putInt(status.get());
           byte[] x = buff.array();
           data.init(x);
           return data;
       }
       if(status.get()!=0)
           System.out.println("[*] Process has been terminated with PID: "+pid);
        else
            System.err.println("[*] Process could not be terminated with PID: "+pid);
       return null;
    }


    // jni involved process stuff
}
