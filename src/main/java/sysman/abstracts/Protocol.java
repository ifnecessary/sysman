package sysman.abstracts;
import sysman.Types.InboundData;
import sysman.Types.OutboundData;


import java.util.function.Function;

public abstract class Protocol extends API {
    @Override
    public void registerInfoApis(){
        info_apis.put(111, this::screenshot);
        info_apis.put(117, this::dumpProcesses);
        info_apis.put(119, this::sysInfo);
        info_apis.put(125,this::sysClipboard); // ?

        // infos:
        // browser cached  info. (jni)
        // browser history? (jni)
        // drivers  (jni)s
        // logs (jni)
        // more without jni
        //

    
    }

    @Override
    public void registerActionApis() {

    }


    @Override
    public OutboundData build(InboundData in, boolean net){
        Integer code= in.getCode();
        if(code>=100 && code<=200) {
            Function<Boolean, OutboundData> api=info_apis.get(code);
            return api.apply(net);
        }
        else if(code>=300 && code<=400) {
            // search in action apis
        }

        return null;
    }



}
