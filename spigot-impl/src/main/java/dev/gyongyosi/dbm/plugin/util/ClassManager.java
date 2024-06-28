package dev.gyongyosi.dbm.plugin.util;

import dev.gyongyosi.dbm.plugin.command.CommandManager;

public class ClassManager {

    private ClassManager() {

    }

    public static boolean isClassLoaded(String className) {
        try {
            Class.forName(className, false, CommandManager.class.getClassLoader());
        } catch (LinkageError | ClassNotFoundException e) {
            return false;
        }
        return true;
    }
}
