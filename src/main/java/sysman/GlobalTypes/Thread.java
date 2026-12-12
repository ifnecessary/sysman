package sysman.GlobalTypes;

public class Thread {
    private String name;
    private long tid;
    private int priority;
    public Thread(String name, long tid, int priority) {
        this.name = name;
        this.tid = tid;
        this.priority = priority;
    }
    public String getName() {
        return name;
    }
    public long getTid() {
        return tid;
    }
    public int getPriority() {
        return priority;
    }
}
