package sysman.interfaces;

import sysman.GlobalTypes.InboundData;

public interface Prompter {
    default void locScheduleProc(InboundData in){

    }
    default void locFileReadWritie(InboundData in){
    }
    default  void locCreateProcess(InboundData in){
        // prompt local user
    }
    default void locTerminateProcess(InboundData in){
        // prompt local user
    }
    default void locFileHash(InboundData in){

    }
    default void locEncryptFile(InboundData in){
    }
    default void locDecryptFile(InboundData in){

    }
}
