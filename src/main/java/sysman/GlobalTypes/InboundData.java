package sysman.GlobalTypes;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;


// add arguments field !
public class InboundData implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    private int code;
    private ArrayList<Object> arguments;

    public int getCode() {
        return code;
    }
    public void setCode(int code) {
        this.code = code;
    }

    public ArrayList<Object> getArgument() {return arguments;}
    public void addArgument(Object argument) {this.arguments.add(argument);}



}
