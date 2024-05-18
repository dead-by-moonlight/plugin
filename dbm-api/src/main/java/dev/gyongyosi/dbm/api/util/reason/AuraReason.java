package dev.gyongyosi.dbm.api.util.reason;

import java.util.Objects;

public class AuraReason extends Reason {
    private final boolean visibility;
    private final boolean onGround;
    private final boolean counter;
    private final boolean onHook;

    AuraReason(AuraReasonBuilder builder) {
        super(builder);
        this.visibility = builder.isVisible();
        this.onGround = builder.isOnGround();
        this.counter = builder.isCounter();
        this.onHook = builder.isOnHook();
    }

    public boolean isVisibility() {
        return visibility;
    }

    public boolean isOnGround() {
        return onGround;
    }

    public boolean isCounter() {
        return counter;
    }

    public boolean isOnHook() {
        return onHook;
    }

    public boolean isCounterOf(AuraReason that) {
        return counter
                && getBlockCoordinate().equals(that.getBlockCoordinate())
                && getItem().equals(that.getItem())
                && getPerk().equals(that.getPerk())
                && getGameComponent().equals(that.getGameComponent())
                && getStatusEffect().equals(that.getStatusEffect())
                && getWorldObject().equals(that.getWorldObject());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AuraReason that)) return false;
        if (!super.equals(o)) return false;
        return visibility == that.visibility && onGround == that.onGround && counter == that.counter;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), visibility, onGround, counter);
    }
}
