package sysman.Types;

import java.io.*;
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
    // define methods for initialization specifics

    public void init(){
        // work on this abstraction
    }

    // sending serialized object.
    public void send(Socket socket) throws IOException {
        // stream is abstraction around action on data + write to destination
        // destination might be other stream or real world entity format
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
      ObjectOutputStream o_out= new ObjectOutputStream(baos);
      o_out.writeObject(this);
      // to write all internally possibly buffered bytes(by JVM) to destintion instantly i flush()
      o_out.flush();
     byte[]dataBytes= baos.toByteArray();
     OutputStream out = socket.getOutputStream();
     out.write(dataBytes);
     out.flush();
     out.close();
    }

    public int getLength() {return dataLength;}
    public byte[] getData() {return dataBytes;}

}
