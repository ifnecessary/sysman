package sysman.abstracts;

import sysman.classes.OutData;
import sysman.classes.Process;

import java.util.ArrayList;
import java.util.stream.Stream;


// static methods
// windows process methods
// might include native binary binding


public abstract class ProcessFn {
     OutData dumpProcesses(){
        // Stream is reference to data with useful methods
        ArrayList<sysman.classes.Process> processes_ls=new ArrayList<>();
        Stream<ProcessHandle> processes=ProcessHandle.allProcesses();
        processes.forEach(process->{
            ProcessHandle.Info info = process.info();
            String user= info.user().orElse("-");
            long pid=process.pid();
            Stream<ProcessHandle> children=process.children();
            String name=process.toString();
            sysman.classes.Process p= new sysman.classes.Process(user,name,pid);
            children.forEach(child->{
                p.addChild(new Process(
                        child.info().user().orElse("-"),
                        child.toString(),
                        child.pid()
                ));
            });
            processes_ls.add(p);
        });
        // below i serialize ArrayList and then wrap by OutData class object

        return  null;
    }


}
