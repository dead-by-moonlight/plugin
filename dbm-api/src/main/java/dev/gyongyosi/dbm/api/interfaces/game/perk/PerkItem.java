package dev.gyongyosi.dbm.api.interfaces.game.perk;

import dev.gyongyosi.dbm.api.util.PerkStatus;

public interface PerkItem {
    String getName();

    int getAmount();
    void setAmount(int amount);

    PerkStatus getStatus();

    void setStatus(PerkStatus status);
}
