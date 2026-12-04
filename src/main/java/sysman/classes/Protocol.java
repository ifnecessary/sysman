package sysman.classes;
import sysman.Relevant.InData;
import sysman.Relevant.OutData;
import sysman.abstracts.DisplayFn;
import sysman.abstracts.ProcessFn;
import sysman.abstracts.RegistryFn;
import sysman.abstracts.SystemFn;
import sysman.interfaces.Proto;

import java.util.*;
import java.util.function.BiFunction;
import java.util.function.Supplier;
import java.util.function.Function;

public abstract class Protocol implements Proto {
    // Supplier is type of function with no arg but return type of <T>
    // info apis code range 100-200

  protected  Map<Integer,Function<Boolean,OutData>> info_apis=new HashMap<>();
  protected Map<Integer, BiFunction<Boolean,String,OutData>> action_apis=new HashMap<>();

    // action apis code range 300-400, takes arg
    // for each JNI needed implementation implement reusable component as library

            // process  injection (dll) (jni)
            // download file over network
            // heap dump (jni)
            // registry dump (jni)
            //  registery update (jni)
            // installing keylogger ...
            // create file
            // encrypt / decrypt file or directory content
            // somethinig relate to lsass process (jni)


    public void registerApis(){
        info_apis.put(111,DisplayFn::screenshot);
        info_apis.put(117, ProcessFn::dumpProcesses);
        info_apis.put(119,SystemFn::sysInfo);
        info_apis.put(125,SystemFn::sysClipboard);

        // infos:
        // browser cached  info.
        // browser history?
        // drivers  (jni)s
        //

    }

    public OutData build(InData in,boolean net){
        Integer code= in.getCode();
        if(code>=100 && code<=200) {
            Function<Boolean,OutData> api=info_apis.get(code);
            return api.apply(net);
        }
        else if(code>=300 && code<=400) {
            // search in action apis
        }

        return null;
    }



}
