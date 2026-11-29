package sysman.classes;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.net.Socket;

public class OutData implements Serializable {
    public String proto;
    public int dataLength;
    private byte[] data;
    public OutData(String proto, int dataLength, byte[] data) {
        this.proto = proto;
        this.dataLength = dataLength;
        this.data = data;
    }
    public byte[] getData() {
        // caller cant modify og object.
        return this.data.clone();
    }

    // sending serialized object.
    public void send(Socket socket) throws IOException {
      ObjectOutputStream o_out= new ObjectOutputStream(socket.getOutputStream());
      o_out.writeObject(this);
      o_out.flush();
    }


}
