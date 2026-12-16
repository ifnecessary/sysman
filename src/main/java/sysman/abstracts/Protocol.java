package sysman.abstracts;
import sysman.GlobalTypes.InboundData;
import sysman.GlobalTypes.OutboundData;

import java.util.ArrayList;
import java.util.concurrent.TimeUnit;
import java.util.function.BiFunction;


public abstract class Protocol extends API {

    @Override
    public OutboundData dispatch(InboundData in, boolean net){
        int code= in.getCode();
        try {
            BiFunction<InboundData, Boolean, OutboundData> api = apis.get(code);
            return api.apply(in,net);
        }catch (NullPointerException e) {
            OutboundData outboundData = new OutboundData();
            outboundData.fail();
            return outboundData;
        }

    }

    @Override
    public void dumpDocs(){
             System.out.println("API Code:");
            docs.forEach((k,v)->{
               System.out.println(k+" ----> "+v);
            });
    }


}
