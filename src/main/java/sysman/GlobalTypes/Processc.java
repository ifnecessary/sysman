package sysman.GlobalTypes;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;


public class Processc implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    private String user;
    private String name;
    private long pid;
    private ArrayList<Processc> children=new ArrayList<>();
   public Processc(String user, String name, long pid) {
        this.user=user;
        this.name = name;
        this.pid = pid;

    }
    public void addChild(Processc child) {
        this.children.add(child);
    }

   public void dump(boolean childrenDump){
       System.out.println("PID:NAME:USER:"+name+" "+user+" "+pid);
       if(childrenDump) {
           System.out.print("Children:");
           for (Processc child : children)
               child.dump(false);
       }
   }




}