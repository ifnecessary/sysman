package sysman.interfaces;
import sysman.classes.InData;
import sysman.classes.OutData;

// action implementations
// this interface will contain protocol specific data builds
// this interface stores collection of all implementations
public interface Protocol {

    default OutData build(InData in){
        OutData data;
        String proto=in.proto;


        return data;
    }



    default void screenshot(){

    }

}
