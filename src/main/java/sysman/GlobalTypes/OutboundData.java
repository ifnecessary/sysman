package sysman.GlobalTypes;


import java.io.*;
import java.net.Socket;


public class OutboundData implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    // client will track previously requested proto so no need to resend
    private boolean craftFailed=false;
    private int dataLength=0;
    private byte[] dataBytes=null;
    private byte[] serializeObject(Object obj)throws IOException{
        // serialize obj
        ByteArrayOutputStream byteStream = new ByteArrayOutputStream();
        ObjectOutputStream oos=new ObjectOutputStream(byteStream);
        oos.writeObject(obj);
        oos.flush();
        return byteStream.toByteArray();
    }

    public void init(byte[] data) {
        this.dataLength = data.length;
        this.dataBytes = data;
    }

    public void init(Object dataObj) throws IOException{
      // reciever side will have access to all types stored in Types package
        // so  recieved side will deserialize recieved object for spec type

       init(serializeObject(dataObj));
    }


    // sending serialized object.
    public void send(Socket socket) throws IOException {
        // stream is abstraction around action on data + write to destination
        // destination might be other stream or real world entity format
      ByteArrayOutputStream baos = new ByteArrayOutputStream();
      ObjectOutputStream o_out= new ObjectOutputStream(baos);
      o_out.writeObject(this);
      o_out.flush(); // to write all internally possibly buffered bytes(by JVM) to destintion instantly
      byte[]dataBytes= baos.toByteArray();
     OutputStream out = socket.getOutputStream();
     out.write(dataBytes);
     out.flush();
     out.close();
    }

    public int getLength() {return dataLength;}
    public byte[] getData() {return dataBytes;}
    public boolean failed() {return craftFailed;}
    public void fail(){
        this.craftFailed=true;
    }
}
