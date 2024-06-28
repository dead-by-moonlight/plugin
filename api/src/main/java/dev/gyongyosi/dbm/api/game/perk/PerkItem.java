package dev.gyongyosi.dbm.api.game.perk;

public interface PerkItem {
    String getName();

    int getAmount();

    void setAmount(int amount);

    PerkStatus getStatus();

    void setStatus(PerkStatus status);
}
