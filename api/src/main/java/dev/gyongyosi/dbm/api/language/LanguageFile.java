package dev.gyongyosi.dbm.api.language;

import java.util.Locale;
import java.util.Optional;

public interface LanguageFile {
    Locale getLanguage();

    Optional<String> getString(String path);
}
