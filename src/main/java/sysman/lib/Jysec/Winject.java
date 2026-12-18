package sysman.lib.Jysec;

public abstract class Winject {
    static {
        System.loadLibrary("jysec");
    }

    static  public native boolean injectDll(long pid,String dllPath);
    static public native boolean injectCode(long pid,String code);

}
