package dev.gyongyosi.dbm.plugin.compatibility;

import org.bukkit.Bukkit;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.CustomClassLoaderConstructor;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ConfigUpdater {

    private static Patches patches;

    public static void updateFile(final File file) throws IOException {
        List<String> lines = new ArrayList<>();
        Files.lines(file.toPath()).forEachOrdered(lines::add);
        List<String> versionLines = lines.stream().map(String::trim).filter(line -> line.startsWith("version:")).collect(Collectors.toList());
        int version;
        if (versionLines.size() > 1)
            throw new IllegalStateException("File '" + file.getName() + "' contains more than one line starting with 'version:'. Please edit the file so that there is only one line describing the version.");
        if (versionLines.size() == 1) {
            String versionString = versionLines.get(0).substring(8).trim();
            try {
                version = Integer.parseInt(versionString);
            }
            catch (NumberFormatException e){
                throw new IllegalStateException("The version of file '" + file.getName() + "' is not a number. Please correct the version manually.");
            }
        }
        else {
            Bukkit.getLogger().info("File '" + file.getName() + "' does not contain a version tag. Assuming the file is from version '1.7.1' since that is the last Dead by Moonlight version that did not have configuration file version control.");
            version = 0;
            lines.add("version: " + version);
        }

        List<String> newLines = applyPatches(lines, version);

        Files.write(file.toPath(), newLines);
    }

    private static List<String> applyPatches(final List<String> startingLines, int version){
        List<String> lines = new ArrayList<>(startingLines);
        int amountOfPatches = patches.getPatches().size();
        while (version != amountOfPatches) {
            int finalVersion = version;
            Patch patch = ConfigUpdater.patches.getPatches().stream().filter(p -> p.getFrom() == finalVersion).collect(Collectors.toList()).get(0);
            lines = applyPatch(lines, patch);
            version++;
        }

        String versionLine = lines.stream().map(String::trim).filter(line -> line.startsWith("version:")).collect(Collectors.toList()).get(0);
        lines.remove(versionLine);
        versionLine = "version: " + version;
        lines.add(versionLine);
        return lines;
    }

    private static List<String> applyPatch(final List<String> startingLines, final Patch patch){
        List<Task> tasks = patch.getTasks();
        List<String> lines = startingLines;
        for (Task task : tasks){
            lines = applyTask(lines, task);
        }
        return lines;
    }

    private static List<String> applyTask(final List<String> lines, final Task task){
        return lines.stream().map(l -> applyTaskLine(l, task)).collect(Collectors.toList());
    }

    private static String applyTaskLine(final String line, final Task task){
        switch (task.getCommand()){
            case "replace":
                return line.replace(task.getArguments().get(0), task.getArguments().get(1));
            default:
                return line;
        }
    }

    static {
        InputStream inputStream = ConfigUpdater.class.getClassLoader().getResourceAsStream("patches.yml");
        Yaml yaml = new Yaml(new CustomClassLoaderConstructor(Patch.class.getClassLoader()));
        patches = yaml.loadAs(inputStream, Patches.class);
    }
}
