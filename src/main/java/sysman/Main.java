package sysman;

import sysman.classes.Local;
import sysman.classes.Server;




public class Main {
//    static {
//        // JVM requests os to load jysec.dll to JVM address space.
//        // jysec.dll is written in src/main/c/jysec.c as bridge of java --> native binary
//
//        System.loadLibrary("jysec");
//
//    }
    private static void info(){

    }
    public static void main(String[] args) {
        // program supports both networking and
        // local mode
        info();
        if(args.length!=1){
            String mode=args[0];
            if(mode.equals("net")) {
                new Server("0.0.0.0", 4444);
            }else{
                new Local();
            }
        }else {
            new Local();
        }

    }
}