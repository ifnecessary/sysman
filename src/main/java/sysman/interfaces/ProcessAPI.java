package sysman.interfaces;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import sysman.GlobalTypes.InboundData;
import sysman.GlobalTypes.OutboundData;
import sysman.GlobalTypes.Processc;
import sysman.lib.Jysec.Winject;

import java.io.*;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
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
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        ArrayList<Processc> processes_ls=new ArrayList<>();
        Stream<ProcessHandle> processes=ProcessHandle.allProcesses();
        processes.forEach(ph->{
            ProcessHandle.Info info = ph.info();
            String ppid = ph.parent().map(p -> String.valueOf(p.pid())).orElse("-");
            String user = info.user().orElse("-");
            String cpu = info.totalCpuDuration()
                    .map(d -> String.format("%.1fs", d.toMillis() / 1000.0))
                    .orElse("-");
            String started = info.startInstant()
                    .map(i -> i.atZone(ZoneId.systemDefault()).format(fmt))
                    .orElse("-");

            String command = info.command().orElse("-");
            String args = info.arguments()
                    .map(a -> String.join(" ", a))
                    .orElse("");
            String full = args.isEmpty() ? command : command + " " + args;
            processes_ls.add(
                    new Processc(ph.pid(),ppid,user,cpu,started,full)
            );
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
            processes_ls.forEach(Processc::dump);
        }
       return new OutboundData();
    }



    default  OutboundData createProcess(InboundData in, Boolean isNet)  {
        if(!isNet)
            locCreateProcess(in);
        if(!valCrTermProcess(in))
            return validationFail();

        String os= System.getProperty("os.name").toLowerCase();
        String executable=(String) in.getArguments().getFirst();

        int pid=0;

        try {
            // mainly for windows
            List<String> cmd;
            System.out.println(os);
            if(os.contains("win"))
            {
                cmd = new ArrayList<>(List.of("cmd", "/c", "start", "cmd", "/k", executable));
            }
            else{
                cmd=new ArrayList<>(List.of("x-terminal-emulator", "-e", executable));
            }
            ProcessBuilder pb = new ProcessBuilder(cmd);
            pb.redirectOutput(ProcessBuilder.Redirect.DISCARD);
            pb.redirectError(ProcessBuilder.Redirect.DISCARD);
            Process p=pb.start();
            pid = (int)p.pid();
        }catch (IOException e){
            pid=-1;
        }
        if(isNet) {
            OutboundData data = new OutboundData();
            try {
                data.init((Integer)(pid));
            } catch (IOException ignored) {}
            return data;
        }else{
            if(pid==-1) {
                System.out.println("failed to create process");
            }
            else{
                System.out.println("[*] Process has been created with PID: "+pid);
            }
            return new OutboundData();

        }

    }

    default OutboundData terminateProcess(InboundData in, Boolean  isNet){
       // Atomic concept implements "if (condition) then update" approach
        // in multi threaded program it prevents race conditions
        if(!isNet)
            locTerminateProcess(in);
        if(!valCrTermProcess(in))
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
       OutboundData data= new OutboundData();
       data.fail();
       return data;
    }

    default OutboundData injectShellcode(InboundData in, Boolean isNet) {
        if(!isNet)
            locInjectProcess(in);
        if(!valProcessInjection(in))
            return validationFail();
        OutboundData data = new OutboundData();
        long pid=(Integer) in.getArguments().getFirst();

        String  shellcode=in.getArguments().get(1).toString();
        boolean res= Winject.injectCode(pid,shellcode);
        if(!isNet  && res) {
            System.out.println("[*] Process has been injected with PID: " + pid);
            try {
                data.init(true);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        else if(!res) {
            data.fail();
            return data;
        }

        try {
            data.init(true);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return data;

    }

    default OutboundData injectDll(InboundData in, Boolean isNet) {
        if(!isNet)
            locInjectProcess(in);
        if(!valProcessInjection(in))
            return validationFail();
        OutboundData data = new OutboundData();
        long pid=(Integer) in.getArguments().getFirst();
        String  dll=in.getArguments().get(1).toString();
        boolean res= Winject.injectDll(pid,dll);
        if(!isNet  && res) {
            System.out.println("[*] Dll has been injected to Procoess ---> PID: " + pid);
            try {
                data.init(true);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        else if(!res) {
            data.fail();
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
