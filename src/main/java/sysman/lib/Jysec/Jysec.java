package sysman.lib.Jysec;


public abstract class Jysec {
    static {
        // JVM requests os to load jysec.dll to JVM address space.
        // jysec.dll is written in src/main/c/jysec.c as bridge of java --> native binary
        System.loadLibrary("jysec.dll");
    }


}
