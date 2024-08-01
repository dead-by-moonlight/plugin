package dev.gyongyosi.dbm.helper.spigot;

import dev.gyongyosi.dbm.api.game.sound.SoundEffectTypeEnum;
import dev.gyongyosi.dbm.helper.spigot.util.Converter;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.EnumSet;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

class ConverterTest {

    private static final Logger LOGGER = Logger.getLogger(ConverterTest.class.getName());
    private static final Converter CONVERTER = new Converter();

    @Test
    void testSound() {
        Set<SoundEffectTypeEnum> errorTypes = EnumSet.noneOf(SoundEffectTypeEnum.class);
        for (SoundEffectTypeEnum soundType : SoundEffectTypeEnum.values()) {
            try {
                CONVERTER.toSound(soundType);
            } catch (IllegalArgumentException e) {
                errorTypes.add(soundType);
            }
        }
        LOGGER.log(Level.INFO, "SoundEffectTypeEnum values without mapping: {0}", errorTypes);
        Assertions.assertTrue(errorTypes.isEmpty());
    }
}
