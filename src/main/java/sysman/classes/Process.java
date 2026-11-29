package sysman.classes;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.stream.Stream;


public class Process implements Serializable {
    private String user;
    private String name;
    private long pid;
    private ArrayList<Process> children=new ArrayList<>();
    public Process(String user,String name, long pid) {
        this.user=user;
        this.name = name;
        this.pid = pid;

    }
    public void addChild(Process child) {
        this.children.add(child);
    }

}
