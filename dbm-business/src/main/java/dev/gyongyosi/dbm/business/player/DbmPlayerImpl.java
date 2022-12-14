package dev.gyongyosi.dbm.business.player;

import dev.gyongyosi.dbm.api.interfaces.player.DbmPlayer;
import dev.gyongyosi.dbm.api.interfaces.Game;
import dev.gyongyosi.dbm.api.interfaces.Item;
import dev.gyongyosi.dbm.api.perk.Perk;

import java.util.*;

public class DbmPlayerImpl implements DbmPlayer {

    private static final int MAX_PERKS = 4;
    private static final long JUMP_COOLDOWN = 10;
    private static final HashMap<UUID, ArrayList<Perk>> selectedPerks = new HashMap<>();

    private Set<Perk> perks = new HashSet<>();
    private Item item;

    private final UUID uuid;
    private final Game game;


    public DbmPlayerImpl(UUID uuid, Game game) {
        this.uuid = uuid;
        this.game = game;
    }

    @Override
    public final Game getGame() {
        return game;
    }
}
