package sysman.abstracts;
import sysman.GlobalTypes.InboundData;
import sysman.GlobalTypes.OutboundData;

import java.util.ArrayList;
import java.util.concurrent.TimeUnit;


public abstract class Protocol extends API {

    @Override
    public OutboundData exec(InboundData in, boolean net){
        // calling API with provided args
        int code= in.getCode();
        ArrayList<Object> args = in.getArguments();
        return switch (code) {
            case 111 -> screenshot(net);
            case 117 -> dumpProcesses(net);
            case 119 -> sysInfo(net);
            case 125 -> sysClipboard(net);
            case 159 -> scan(net);
            case 303 -> terminateProcess((String) args.getFirst(), net);
            case 308 -> createProcess((String) args.getFirst(), net);
            case 350 -> createFile((String) args.getFirst(), net);
            case 351 -> readFile((String) args.getFirst(), net);
            case 352 -> getFileHash((String) args.getFirst(), net);
            case 372 -> scheduleProcess((String) args.getFirst(), (Integer) args.get(1), (TimeUnit) args.get(2), net);


            default -> null;
        };

    }

    @Override
    public void dumpDocs(){
            docs.forEach((k,v)->{
               System.out.println("Code:"+k+" ----> "+v);
            });
    }


}
