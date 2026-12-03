package sysman.classes;

import sysman.Relevant.InData;

import java.io.IOException;

public class Local extends Protocol {
    private int warningCount=0;
   private void hello(){

   }

   private void bye(){
   }

   private void banner(){

   }
   private void warning(){
   }
   private void error(){
   }

   private void closeConnection(){}
   public Local() {
       registerApis();
       hello();
       while(true) {
           banner();
          InData data= new InData();
           byte[] input=new byte[128];
           try {
               int n = System.in.read(input);
               if(n<=0){
                   error();
                   break;
               }
               if(n<100){
                   warning();
                   if(warningCount==3){
                       System.err.println("[*] too many warnings!");
                       break;
                   }
               }
               else{
                   data.setCode(n);
                   build(data,false); // ignoring returned object
               }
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
