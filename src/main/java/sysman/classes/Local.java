package sysman.classes;

import sysman.GlobalTypes.InboundData;
import sysman.abstracts.Backend;

import java.io.IOException;
import java.nio.ByteBuffer;

public class Local extends Backend {
    private void instruction(){

   }

   private void bye(){
   }

   private void banner(){
        dumpDocs();
   }
   private void warning(){
   }
   private void error(){
   }

   public Local() {

       instruction();
       while(true) {
           banner();
           ByteBuffer buff=ByteBuffer.allocate(64);
           buff.putLong(0);
           try {
               if(System.in.read(buff.array())==0){
                   error();
                   break;
               }
               else{

                   int code=buff.getInt();
                   if(code!=0 && (code<100 || code>400)){
                       warning();
                       int warningCount = 0;
                       if(warningCount ==3){
                           System.err.println("[!] too many warnings!");
                           System.err.println("[!] read the program instruction!");
                           break;
                       }
                   }
                   else if(code==0) {
                       throw new IOException("quit");
                   }
                   else {
                       InboundData data = new InboundData();
                       // set all args to null
                       data.setCode(code);
                       execute(data, false); // ignoring returned object which is null for net false
                   }
               }
           }catch (IOException e) {
               bye();
               break;
           }

       }
    }
}
