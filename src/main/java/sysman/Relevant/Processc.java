package sysman.Relevant;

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

}