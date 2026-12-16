package sysman.GlobalTypes;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;


public class Processc implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
   private long pid;
   private String ppid;
   private String user;
   private String cpu;
   private String started;
   private String name;


    public Processc(
                    long pid,
                    String ppid,
                    String user,
                    String cpu,
                    String started,
                    String name
                    ) {
       this.ppid = ppid;
       this.user = user;
       this.cpu = cpu;
       this.started = started;
       this.name = name;

    }

    public void dump(){
        // passed formater string is written by AI.
        System.out.printf("%-8d %-8s %-20s %-10s %-20s %s%n",
                pid, ppid, format(user, 20), cpu, started, format(name, 60));
    }

    private String format(String s, int max) {
        return s.length() <= max ? s : s.substring(0, max - 3) + "...";
    }


}