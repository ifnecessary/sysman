package sysman.Relevant;

import java.io.Serial;
import java.io.Serializable;

public class InData implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    private int code;

    public int getCode() {
        return code;
    }
    public void setCode(int code) {
        this.code = code;
    }
}
