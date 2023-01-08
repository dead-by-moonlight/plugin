package dev.gyongyosi.dbm.plugin.compatibility;

import java.util.List;

public class Patch {
    private int from;
    private List<Task> tasks;

    public int getFrom() {
        return from;
    }

    public void setFrom(int from) {
        this.from = from;
    }

    public List<Task> getTasks() {
        return tasks;
    }

    public void setTasks(List<Task> tasks) {
        this.tasks = tasks;
    }
}
