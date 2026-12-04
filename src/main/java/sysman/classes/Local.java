package sysman.classes;

import sysman.Relevant.InData;
import sysman.abstracts.SystemFn;

import java.io.IOException;

public class Local extends Protocol {
    private int warningCount=0;
   private void hello(){

   }

   private void bye(){
   }

   private void banner(){
        // displays code -- description mapping
   }
   private void warning(){
   }
   private void error(){
   }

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
                       System.err.println("[!] too many warnings!");
                       System.err.println("[!] read the program instruction!");
                       break;
                   }
               }
               else{
                   data.setCode(n);
                   build(data,false); // ignoring returned object
               }




           }catch (IOException e) {
               bye();
               break;
           }

       }
    }
}
