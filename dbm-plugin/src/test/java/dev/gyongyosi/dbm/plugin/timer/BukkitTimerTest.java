package dev.gyongyosi.dbm.plugin.timer;

import org.bukkit.plugin.java.JavaPlugin;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

public class BukkitTimerTest {

    @Test
    public void onTest() {

        JavaPlugin plugin = Mockito.mock(JavaPlugin.class);

        BukkitTimer timer = new BukkitTimer(plugin, 5);
    }
}
