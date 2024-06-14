package dev.gyongyosi.dbm.main.game.perk;

import dev.gyongyosi.dbm.api.interfaces.game.perk.PerkItem;
import dev.gyongyosi.dbm.api.util.PerkStatus;

public class PerkItemImpl implements PerkItem {
    private final String name;
    private int amount = 1;
    private PerkStatus status = PerkStatus.DISABLED;
    private boolean changed = false;

    public PerkItemImpl(String name) {
        this.name = name;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public int getAmount() {
        return amount;
    }

    @Override
    public void setAmount(int amount) {
        var oldAmount = this.amount;
        if (amount > 1)
            this.amount = amount;
        else
            throw new IllegalArgumentException("Amount must be greater than 1");
        changed = (changed || oldAmount != amount);
    }

    @Override
    public PerkStatus getStatus() {
        return status;
    }

    @Override
    public void setStatus(PerkStatus status) {
        var oldStatus = this.status;
        this.status = status;
        changed = (changed || oldStatus != status);
    }

    public boolean isChanged() {
        return changed;
    }

    public void resetChanged() {
        changed = false;
    }
}
