package dev.gyongyosi.dbm.spigot.command;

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
