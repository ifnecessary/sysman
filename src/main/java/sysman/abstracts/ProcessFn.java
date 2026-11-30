package sysman.abstracts;

import sysman.Relevant.OutData;
import sysman.Relevant.Processc;

import java.io.*;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Optional;
import java.util.stream.Stream;


// static methods
// windows process methods
// might include native binary binding


public abstract class ProcessFn {
    public static OutData dumpProcesses(){
        // Stream is reference to data with useful methods
        OutData data=new OutData();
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
        // streams...
       try(ByteArrayOutputStream out=new ByteArrayOutputStream()) {
           ObjectOutputStream serialization= new ObjectOutputStream(out);
           serialization.writeObject(processes_ls);
           serialization.flush();
           byte[] barray=out.toByteArray();
           data.init(barray.length,barray);
           return data;
       }
       catch (IOException e) {
            e.printStackTrace();
            // crash process deliberately
            System.exit(1);
       }
       return null;
    }

    public static OutData createProcess(String executable){
        ByteBuffer buff=ByteBuffer.allocate(Long.BYTES);
        try {
            Process process = new ProcessBuilder(executable).start();
            buff.putLong(process.pid());
        }catch (IOException e){
            buff.putLong(-1);
        }
        byte[]  arr= buff.array();
        OutData data= new  OutData();
        data.init(arr.length,arr);
        return data;
    }

    public static OutData TerminateProcess(long pid){
       OutData data= new OutData();
       int status=0;
       Optional<ProcessHandle> p= ProcessHandle.of(pid);
       p.ifPresent(handle->{
           if(handle.destroy())
               status=1;
       });
       ByteBuffer buff=ByteBuffer.allocate(Integer.BYTES);
       buff.putInt(status);
       byte[] x= buff.array();
      data.init(x.length,x);
      return data;
    }
}
