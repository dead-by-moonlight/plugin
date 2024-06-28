package dev.gyongyosi.dbm.plugin.util;

import dev.gyongyosi.dbm.api.game.sound.SoundEffectTypeEnum;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.EnumSet;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

class ConvertUtilTest {

    private static final Logger LOGGER = Logger.getLogger(ConvertUtilTest.class.getName());

    @Test
    void testSound() {
        Set<SoundEffectTypeEnum> errorTypes = EnumSet.noneOf(SoundEffectTypeEnum.class);
        for (SoundEffectTypeEnum soundType : SoundEffectTypeEnum.values()) {
            try {
                ConvertUtil.toSound(soundType);
            } catch (IllegalArgumentException e) {
                errorTypes.add(soundType);
            }
        }
        LOGGER.log(Level.INFO, "SoundEffectTypeEnum values without mapping: {0}", errorTypes);
        Assertions.assertTrue(errorTypes.isEmpty());
    }
}
