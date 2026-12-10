package sysman.abstracts;
import sysman.Types.InboundData;
import sysman.Types.OutboundData;


import java.util.function.Function;

public abstract class Protocol extends API {
    // no jni  involved functions:
    //  encrypt/decrrypt file
    //  script and task scheduler
    //  network scanner + simple nic dump data
    // done

    @Override
    public void registerInfoApis(){
        info_apis.put(111, this::screenshot);
        info_apis.put(117, this::dumpProcesses);
        info_apis.put(119, this::sysInfo);
        info_apis.put(125,this::sysClipboard); // ?
    
    }

    @Override
    public void registerActionApis() {
        action_apis.put(202,this::terminateProcess);
        action_apis.put(222,this::createProcess);


    }


    @Override
    public OutboundData build(InboundData in, boolean net){
        Integer code= in.getCode();
        if(code>=100 && code<=200) {
            Function<Boolean, OutboundData> api=info_apis.get(code);
            // update on passing arguments
            return api.apply(net);
        }
        else if(code>=300 && code<=400) {
            // search in action apis
        }

        return null;
    }



}
