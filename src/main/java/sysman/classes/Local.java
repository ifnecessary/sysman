package sysman.classes;

import java.io.IOException;

public class Local {
   private void hello(){

   }

   private void bye(){
   }

   private void banner(){

   }
   private void closeConnection(){}
    Local() {
       hello();
       while(true) {
           banner();
           byte[] input=new byte[1024];
           try {
               int n = System.in.read(input);
               // I have to:
               // decaps OutData locally.
               // OR write 2 versions of all functions
               // for local and for network



           }catch (IOException e) {
               bye();
               break;
           }

       }
    }
}
