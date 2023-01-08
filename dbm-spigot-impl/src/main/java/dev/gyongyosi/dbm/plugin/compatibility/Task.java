package dev.gyongyosi.dbm.plugin.compatibility;

import java.util.List;

public class Task {
    private String command;
    private List<String> arguments;

    public String getCommand() {
        return command;
    }

    public void setCommand(String command) {
        this.command = command;
    }

    public List<String> getArguments() {
        return arguments;
    }

    public void setArguments(List<String> arguments) {
        this.arguments = arguments;
    }
}
