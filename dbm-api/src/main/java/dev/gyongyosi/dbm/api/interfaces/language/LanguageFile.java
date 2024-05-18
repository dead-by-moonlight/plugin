package dev.gyongyosi.dbm.api.interfaces.language;

import java.util.List;
import java.util.Optional;

public interface LanguageFile {
    String getLanguage();

    Optional<String> getString(String path);

    Optional<List<String>> getStringList(String path);

    void reloadFile();
}
