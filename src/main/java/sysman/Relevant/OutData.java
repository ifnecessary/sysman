package sysman.Relevant;

import java.io.IOException;
import java.io.ObjectOutputStream;
import java.io.Serial;
import java.io.Serializable;
import java.net.Socket;


public class OutData implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    // client will track previously requested proto so no need to resend

    public boolean isNetwork;
    public int dataLength;
    private byte[] dataBytes;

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


}
