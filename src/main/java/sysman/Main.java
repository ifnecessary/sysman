package sysman;

import sysman.classes.Server;

public class Main {
    static {
        // JVM requests os to load jysec.dll to JVM address space.
        // jysec.dll is written in src/main/c/jysec.c as bridge of java --> native binary

        System.loadLibrary("jysec");

    }
    public static void main(String[] args) {
      // looking forward to explain every line of program if necessary :)
      // if networking service
        new Server("0.0.0.0",4444);
        // if not networking service then just local terminal process


    }
}