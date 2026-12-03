package sysman.classes;
import sysman.Relevant.InData;
import sysman.Relevant.OutData;
import sysman.abstracts.DisplayFn;
import sysman.abstracts.ProcessFn;

import java.util.*;
import java.util.function.Supplier;


public abstract class Protocol {
    // Supplier is type of function with no arg but return type of <T>
    // info apis code range 100-200
    Map<Integer,Supplier<OutData>> info_apis=new HashMap<>();
    // action apis code range 300-400, takes arg
            // process  injection (dll)
            // download file over network
            // heap dump
            // registry dump
            //  registery update
            // installing keylogger

    protected void registerApis(){
        info_apis.put(111,DisplayFn::screenshot);
        info_apis.put(117, ProcessFn::dumpProcesses);


    }

    protected OutData build(InData in){
        Integer code= in.code;
        if(code>=100 && code<=200) {
            Supplier<OutData> api=info_apis.get(code);
            return api.get();
        }
        else if(code>=300 && code<=400) {
            // search in action apis
        }

        return null;
    }

}
