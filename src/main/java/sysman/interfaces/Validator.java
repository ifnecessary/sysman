package sysman.interfaces;

import sysman.GlobalTypes.InboundData;
import sysman.GlobalTypes.OutboundData;

import java.util.ArrayList;

public interface Validator {
    default OutboundData validationFail(){
        OutboundData out = new OutboundData();
        out.fail();
        return out;
    }

    default boolean valFileReadWrite(InboundData in){
        return in.getArguments().size()==1;
    }


    default boolean valCrTermProcess(InboundData in){
        ArrayList<Object> args=in.getArguments();
        return args.size() == 1;
    }


    default boolean valScheduleProc(InboundData in){
        return in.getArguments().size()==3;
    }
}
