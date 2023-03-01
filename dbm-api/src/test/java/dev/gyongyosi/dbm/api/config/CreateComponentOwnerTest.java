package dev.gyongyosi.dbm.api.config;

import dev.gyongyosi.dbm.api.DeadByMoonlightAPI;
import dev.gyongyosi.dbm.api.interfaces.game.worldobject.Generator;
import dev.gyongyosi.dbm.api.interfaces.language.LanguageFile;
import dev.gyongyosi.dbm.api.interfaces.player.DbmPlayer;
import dev.gyongyosi.dbm.api.interfaces.player.Survivor;
import dev.gyongyosi.dbm.api.language.LanguageManager;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.logging.Logger;

public class CreateComponentOwnerTest {

    @Test
    public void test() {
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
        DeadByMoonlightAPI.registerComponentOwner(o);
        LanguageManager.setPrimary("test");
        Assertions.assertEquals("testString", LanguageManager.getString("test").get());
    }

    static class LanguageFileImpl implements LanguageFile {

        @Override
        public String getLanguage() {
            return "test";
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

        @Override
        public void reloadFile() {

        }
    }

    static class GeneratorTest implements Generator {

        public GeneratorTest() {

        }

        @Override
        public void regressStart(double amount, double multiplier) {

        }

        @Override
        public void regressProgress(double multiplier) {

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
        public boolean isInteractable() {
            return false;
        }

        @Override
        public void setInteractable(boolean isInteractable) {

        }

        @Override
        public Set<Survivor> getSurvivors() {
            return null;
        }

        @Override
        public void startInteraction(DbmPlayer player) {

        }
    }
}
