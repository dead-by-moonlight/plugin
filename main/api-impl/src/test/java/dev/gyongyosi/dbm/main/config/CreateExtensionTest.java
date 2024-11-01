package dev.gyongyosi.dbm.main.config;

import dev.gyongyosi.dbm.api.ApiHolder;
import dev.gyongyosi.dbm.api.config.WorldObjectConfig;
import dev.gyongyosi.dbm.api.extension.Extension;
import dev.gyongyosi.dbm.api.extension.ExtensionBuilder;
import dev.gyongyosi.dbm.api.game.worldobject.WorldObjectCore;
import dev.gyongyosi.dbm.api.language.LanguageFile;
import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.main.SingleThreadApi;
import dev.gyongyosi.dbm.main.language.LanguageManagerImpl;
import dev.gyongyosi.dbm.main.test.TestPerkCache;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.logging.Logger;

class CreateExtensionTest {

    @Test
    void test() throws NoSuchFieldException, IllegalAccessException {
        Logger logger = Logger.getLogger(CreateExtensionTest.class.getName());
        LanguageFile lf = new LanguageFileImpl();
        Map<String, Object> woMap = Map.of(
                "generator.classpath", "dev.gyongyosi.dbm.main.test.worldobject.TestGenerator",
                "generator.material", "ENDER_CHEST",
                "generator.defaultArenaGlobalConfigs.spawn.amount", 7,
                "generator.defaultArenaGlobalConfigs.spawn.horizontalDistance", 40,
                "generator.defaultArenaGlobalConfigs.spawn.verticalDistance", 0,
                "generator.defaultArenaGlobalConfigs.repairAmount", 5
        );
        Extension e = new ExtensionBuilder(logger).addLanguageFile(lf).setConfig(WorldObjectConfig.class, woMap).build();
        LanguageManagerImpl.setPrimary(Locale.ENGLISH);
        LanguageManagerImpl.setSecondary(Locale.ENGLISH);
        var field = ApiHolder.class.getDeclaredField("deadByMoonlightApi");
        field.setAccessible(true);
        field.set(null, new SingleThreadApi(null, new TestPerkCache()));
        ApiHolder.getApi().registerExtension(e);
        Assertions.assertEquals("testString", LanguageManager.getInstance().getString("test").orElseThrow());
        Assertions.assertEquals(1, ApiHolder.getApi().getComponentsOfType(WorldObjectCore.class).size());
    }

    static class LanguageFileImpl implements LanguageFile {

        @Override
        public Locale getLanguage() {
            return new Locale.Builder().setLanguage("en").build();
        }

        @Override
        public Optional<String> getString(String path) {
            if (path.equals("test"))
                return Optional.of("testString");
            return Optional.empty();
        }
    }
}
