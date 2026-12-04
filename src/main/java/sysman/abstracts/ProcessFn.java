package sysman.abstracts;

import sysman.Relevant.OutData;
import sysman.Relevant.Processc;

import java.io.*;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;


// static methods
// windows process methods
// might include native binary binding


public abstract class ProcessFn {
    private static void dump(){

    }
    public static OutData dumpProcesses(Boolean isNet){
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
        // below ArrayList is serialized and then wrap by OutData class object
        if(isNet) {
            OutData data=new OutData();
            try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                ObjectOutputStream serialization = new ObjectOutputStream(out);
                serialization.writeObject(processes_ls);
                serialization.flush();
                byte[] barray = out.toByteArray();
                data.init(barray.length, barray);
                return data;
            } catch (IOException e) {
                e.printStackTrace();
                // crash process deliberately
                System.exit(1);
            }
        }
        else {
            processes_ls.forEach(process->{
                process.dump(true);
            });
        }
       return null;
    }

    public static OutData createProcess(String executable,boolean isNet){
        Process process = new ProcessBuilder(executable).start();
        long pid=process.pid();
        if(isNet) {
            ByteBuffer buff = ByteBuffer.allocate(Long.BYTES);
            try {
                buff.putLong(pid);
            } catch (IOException e) {
                buff.putLong(-1);
            }
            byte[] arr = buff.array();
            OutData data = new OutData();
            data.init(arr.length, arr);
            return data;
        }
        System.out.println("[*] Process has been created with PID: "+pid);
        return null;
    }

    public static OutData TerminateProcess(long pid,boolean  isNet){

       // Atomic concept in java implements "if condition then update" approach
        // in multi threaded program it prevents race conditions
       AtomicInteger status= new AtomicInteger();
       Optional<ProcessHandle> p= ProcessHandle.of(pid);
       p.ifPresent(handle->{
           if(handle.destroy())
               status.set(1); // 1 = true
       });
       if(isNet) {
           OutData data = new OutData();
           ByteBuffer buff = ByteBuffer.allocate(Integer.BYTES);
           buff.putInt(status.get());
           byte[] x = buff.array();
           data.init(x.length, x);
           return data;
       }
       if(status.get()!=0)
           System.out.println("[*] Process has been terminated with PID: "+pid);
        else
            System.err.println("[*] Process could not be terminated with PID: "+pid);
       return null;
    }
}
