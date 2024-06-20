package dev.gyongyosi.dbm.api.config;

import dev.gyongyosi.dbm.api.DeadByMoonlightAPI;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.Generator;
import dev.gyongyosi.dbm.api.interfaces.language.LanguageFile;
import dev.gyongyosi.dbm.api.language.LanguageManager;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.logging.Logger;

class CreateComponentOwnerTest {

    @Test
    void test() {
        Logger logger = Logger.getLogger(CreateComponentOwnerTest.class.getName());
        LanguageFile lf = new LanguageFileImpl();
        Map<String, Object> woMap = Map.of(
                "generator.classpath", "dev.gyongyosi.dbm.api.config.CreateComponentOwnerTest$GeneratorTest",
                "generator.material", "ENDER_CHEST",
                "generator.spawn.amount", 7,
                "generator.spawn.horizontalDistance", 40,
                "generator.spawn.verticalDistance", 0,
                "generator.repairAmount", 5

        );
        ComponentOwner o = new ComponentOwner(logger, List.of(lf), null, null, null, woMap);
        LanguageManager.setPrimary(Locale.ENGLISH);
        LanguageManager.setSecondary(Locale.ENGLISH);
        DeadByMoonlightAPI.registerComponentOwner(o);
        Assertions.assertEquals("testString", LanguageManager.getString("test").get());
    }

    static class LanguageFileImpl implements LanguageFile {

        @Override
        public Locale getLanguage() {
            return new Locale("en");
        }

        @Override
        public Optional<String> getString(String path) {
            if (path.equals("test"))
                return Optional.of("testString");
            return Optional.empty();
        }

        @Override
        public Optional<List<String>> getStringList(String path) {
            if (path.equals("testList"))
                return Optional.of(List.of("testString1", "testString2"));
            return Optional.empty();
        }
    }

    static class GeneratorTest implements Generator {

        public GeneratorTest() {

        }

        @Override
        public void regressStart(double amount, double multiplier) {

        }

        @Override
        public void regress(double amount) {

        }

        @Override
        public boolean isRegressing() {
            return false;
        }

        @Override
        public boolean isDone() {
            return false;
        }

        @Override
        public int getMaxProgress() {
            return 0;
        }

        @Override
        public void kickSurvivors() {

        }

        @Override
        public boolean isBlocked() {
            return false;
        }

        @Override
        public void setBlocked(boolean isBlocked) {

        }

    }
}
