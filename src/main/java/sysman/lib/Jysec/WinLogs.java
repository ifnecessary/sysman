package sysman.lib.Jysec;

import java.util.ArrayList;
import java.util.HashMap;

public abstract class WinLogs {

    static {
        System.loadLibrary("jysec");
    }
    static public native HashMap<String,HashMap<String,String>> getRecentSystemUpdates();
}
