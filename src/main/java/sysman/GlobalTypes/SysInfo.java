package sysman.GlobalTypes;

import java.io.Serial;
import java.io.Serializable;
import java.util.HashSet;

public class SysInfo implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    
    public String arch;
    public String os;
    public int cpus;
    public HashSet<Thread> threads;
    public SysInfo(String arch, String os, int cpus, HashSet<Thread> threads) {
        this.arch = arch;
        this.os = os;
        this.cpus = cpus;
        this.threads = threads;
    }
}
