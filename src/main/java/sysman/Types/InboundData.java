package sysman.Types;

import java.io.Serial;
import java.io.Serializable;

public class InboundData implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    private int code;
    private String argument;
    public int getCode() {
        return code;
    }
    public String getArgument() {return argument;}
    public void setCode(int code) {
        this.code = code;
    }
    public void setArgument(String argument) {this.argument = argument;}
}
