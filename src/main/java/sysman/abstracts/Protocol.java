package sysman.abstracts;
import sysman.GlobalTypes.InboundData;
import sysman.GlobalTypes.OutboundData;


import java.util.Properties;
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
        info_apis.put(159,this::scan);

    }

    @Override
    public void registerActionApis() {
        action_apis.put(303,this::terminateProcess);
        action_apis.put(308,this::createProcess);
        action_apis.put(350,this::createFile);
        action_apis.put(351,this::readFile);
        action_apis.put(352,this::getFileHash);
        tetraaction_apis.put(372,this::scheduleProcess);

    }


    // build also is responsible for preparing arguments for apis
    @Override
    public OutboundData build(InboundData in, boolean net){
        Integer code= in.getCode();
        // extract args from in (provided in sequence by client)
        // api functions itself ask for args if not net mode
        // in that case provided args are null automatically set by local api before executing build()

        if(code>=100 && code<=200) {
            // 100-200 range for mono args
            // function itself asks for args if net
            Function<Boolean, OutboundData> api=info_apis.get(code);
            // update on passing arguments
            return api.apply(net);
        }
        else if(code>=300 && code<=400) {
            // pass extracted args in sequence
            // 300-400 bi args
        }else if(code>=500 && code<=600) {
            // 500-600 tri args
        }
        else if(code>=700 && code<=800) {
            // 700-800 tetra args
        }
        return null;
    }



}
