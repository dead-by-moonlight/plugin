package dev.gyongyosi.dbm.api.language;

import dev.gyongyosi.dbm.api.interfaces.language.LanguageFile;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class LanguageManager {
    private static final List<LanguageFile> languageFiles = new ArrayList<>();
    private static String primary, secondary;

    public static Optional<String> getString(String path) {
        List<LanguageFile> primaryFiles = languageFiles.stream().filter(x -> x.getLanguage().equals(primary)).toList();
        for (LanguageFile lf : primaryFiles) {
            if (lf.getString(path).isPresent()) {
                return Optional.of(lf.getString(path).get());
            }
        }

        List<LanguageFile> secondaryFiles = languageFiles.stream().filter(x -> x.getLanguage().equals(secondary)).toList();
        for (LanguageFile lf : secondaryFiles) {
            if (lf.getString(path).isPresent()) {
                return Optional.of(lf.getString(path).get());
            }
        }

        return Optional.empty();
    }

    public static Optional<List<String>> getStringList(String path) {
        List<LanguageFile> primaryFiles = languageFiles.stream().filter(x -> x.getLanguage().equals(primary)).toList();
        for (LanguageFile lf : primaryFiles) {
            if (lf.getString(path).isPresent()) {
                return Optional.of(lf.getStringList(path).get());
            }
        }

        List<LanguageFile> secondaryFiles = languageFiles.stream().filter(x -> x.getLanguage().equals(secondary)).toList();
        for (LanguageFile lf : secondaryFiles) {
            if (lf.getString(path).isPresent()) {
                return Optional.of(lf.getStringList(path).get());
            }
        }

        return Optional.empty();
    }

    public static String getString(String path, String defaultText) {
        Optional<String> s = getString(path);
        return s.orElse(defaultText);
    }

    public static List<String> getStringList(String path, List<String> defaultTextList) {
        Optional<List<String>> s = getStringList(path);
        return s.orElse(defaultTextList);
    }

    /**
     * Converts a list of string to one long string with \n inserted after every element of the list.
     * @param list The text list
     * @return The string containing \n characters.
     */
    public static String convertListToMultilineString(List<String> list){
        StringBuilder sb = new StringBuilder();
        for(String line : list){
            sb.append(line).append('\n');
        }
        return sb.toString();
    }

    public static void setPrimary(String language) {
        primary = language;
    }

    public static void setSecondary(String language) {
        secondary = language;
    }

    public static void addLanguageFile(LanguageFile languageFile) {
        languageFiles.add(languageFile);
    }
}
