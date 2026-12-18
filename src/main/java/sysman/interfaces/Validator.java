package sysman.interfaces;

import sysman.GlobalTypes.InboundData;
import sysman.GlobalTypes.OutboundData;
import java.util.ArrayList;
import java.util.concurrent.TimeUnit;

//  argument count and type checking
public interface Validator {
    default OutboundData validationFail(){
        OutboundData out = new OutboundData();
        out.fail();
        return out;
    }

    default boolean valFileOperations(InboundData in){
        System.out.print("file operations validator fn");
        System.out.println("args size is "+in.getArguments().size());
        if(in.getArguments().size()==1){
           Object arg= in.getArguments().getFirst();
            return arg instanceof String;
        }
        return false;
    }


    default boolean valCrTermProcess(InboundData in){
        ArrayList<Object> args=in.getArguments();
        if(args.size() == 1)
            return args.getFirst() instanceof String;

        return false;

    }


    default boolean valScheduleProc(InboundData in){
        ArrayList<Object> args=in.getArguments();
        if(args.size()==3){
          return  args.get(0) instanceof String &&
                  args.get(1) instanceof Integer &&
                  args.get(2) instanceof String;
        }
        return false;
    }

    // if file is not ended with .enc  fail to decrypt
    // if file ends with .enc fail to encrypt
    default boolean valEnrypt(InboundData in){
        ArrayList<Object> args=in.getArguments();
        if(args.size()==1){
            if(args.getFirst() instanceof String){
                String fname=args.getFirst().toString();
                return !fname.contains(".enc");
            }
            return false;
        }
        return false;
    }
    default boolean valDecrypt(InboundData in){
        ArrayList<Object> args=in.getArguments();
        if(args.size()==2) {
            if(args.getFirst()instanceof String && args.get(1) instanceof String){}
            {
                String fname=args.getFirst().toString();
                String kFName=args.get(1).toString();
                return fname.contains(".enc") && kFName.contains(".key");
            }
            // if not argument string

        }
        return false;
    }
    default boolean valProcessInjection(InboundData in){
        ArrayList<Object> args=in.getArguments();
        if(args.size()==2)
            return args.get(0) instanceof String && args.get(1) instanceof String;

        return false;
    }
}
