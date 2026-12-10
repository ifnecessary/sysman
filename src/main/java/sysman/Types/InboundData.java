package sysman.Types;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;

public class InboundData implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    private int code;
    private ArrayList<String> arguments;
    public int getCode() {
        return code;
    }
    public ArrayList<String> getArgument() {return arguments;}
    public void setCode(int code) {
        this.code = code;
    }
    public void addArgument(String argument) {this.arguments.add(argument);}
}
