package dev.gyongyosi.dbm.main.config;

import dev.gyongyosi.dbm.api.DeadByMoonlightApi;
import dev.gyongyosi.dbm.api.config.ComponentOwner;
import dev.gyongyosi.dbm.api.config.ComponentOwnerBuilder;
import dev.gyongyosi.dbm.api.config.WorldObjectConfig;
import dev.gyongyosi.dbm.api.game.worldobject.WorldObjectCore;
import dev.gyongyosi.dbm.api.language.LanguageFile;
import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.main.SingleThreadApiInstance;
import dev.gyongyosi.dbm.main.language.LanguageManagerImpl;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.logging.Logger;

class CreateComponentOwnerTest {

    @Test
    void test() throws NoSuchFieldException, IllegalAccessException {
        Logger logger = Logger.getLogger(CreateComponentOwnerTest.class.getName());
        LanguageFile lf = new LanguageFileImpl();
        Map<String, Object> woMap = Map.of(
                "generator.classpath", "dev.gyongyosi.dbm.main.test.worldobject.TestGenerator",
                "generator.material", "ENDER_CHEST",
                "generator.spawn.amount", 7,
                "generator.spawn.horizontalDistance", 40,
                "generator.spawn.verticalDistance", 0,
                "generator.repairAmount", 5
        );
        ComponentOwner o = new ComponentOwnerBuilder(logger).addLanguageFile(lf).setConfig(WorldObjectConfig.class, woMap).build();
        LanguageManagerImpl.setPrimary(Locale.ENGLISH);
        LanguageManagerImpl.setSecondary(Locale.ENGLISH);
        var field = DeadByMoonlightApi.class.getDeclaredField("apiInstance");
        field.setAccessible(true);
        field.set(null, new SingleThreadApiInstance(null));
        DeadByMoonlightApi.getApiInstance().registerComponentOwner(o);
        Assertions.assertEquals("testString", LanguageManager.getInstance().getString("test").orElseThrow());
        Assertions.assertEquals(1, DeadByMoonlightApi.getApiInstance().getComponentsOfType(WorldObjectCore.class).size());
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
