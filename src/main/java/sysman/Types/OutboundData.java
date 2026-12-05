package sysman.Types;

import java.io.IOException;
import java.io.ObjectOutputStream;
import java.io.Serial;
import java.io.Serializable;
import java.net.Socket;


public class OutboundData implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    // client will track previously requested proto so no need to resend
    private int dataLength=0;
    private byte[] dataBytes=null;

    public void init( int dataLength, byte[] bytes) {
        this.dataLength = dataLength;
        this.dataBytes = bytes;
    }

    // sending serialized object.
    public void send(Socket socket) throws IOException {
      ObjectOutputStream o_out= new ObjectOutputStream(socket.getOutputStream());
      o_out.writeObject(this);
      o_out.flush();
    }

    public int getLength() {
        return dataLength;
    }

    public void negative() {
        this.dataLength=0;
        this.dataBytes=null;
    }

    // define methods for initialization
    //
}
