package dev.gyongyosi.dbm.main.event;

import dev.gyongyosi.dbm.api.interfaces.event.Modifiable;
import dev.gyongyosi.dbm.api.interfaces.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.util.MathOperationEnum;

import java.util.*;

public class ModifiablePlayerEventImpl extends PlayerEventImpl implements Modifiable {
    private final EnumMap<MathOperationEnum, LinkedList<Double>> operationMap = new EnumMap<>(MathOperationEnum.class);
    private final double baseNumber;
    private boolean isCancelled = false;

    public ModifiablePlayerEventImpl(DbmPlayer dbmPlayer, double baseNumber) {
        super(dbmPlayer);
        this.baseNumber = baseNumber;
        Arrays.stream(MathOperationEnum.values()).forEach(e -> operationMap.put(e, new LinkedList<>()));
    }

    @Override
    public final void addOperation(MathOperationEnum operation, double number) {
        if (operation == MathOperationEnum.DIVIDE && number == 0D)
            throw new ArithmeticException("Cannot divide by zero.");

        var l = operationMap.get(operation);
        if (l == null)
            l = new LinkedList<>();
        l.addLast(number);
        operationMap.put(operation, l);
    }

    @Override
    public final double getBaseNumber() {
        return baseNumber;
    }

    public final double calculateResult() {
        if (isCancelled)
            return 0d;
        double result = baseNumber;
        var enumList = new ArrayList<>(Arrays.asList(MathOperationEnum.values()));
        enumList.sort(Comparator.comparingInt(MathOperationEnum::getOrder));
        for (var e : enumList) {
            var nums = operationMap.get(e);
            for (double num : nums)
                switch (e) {
                    case MULTIPLY -> result *= num;
                    case DIVIDE -> result /= num;
                    case ADD -> result += num;
                    case SUBTRACT -> result -= num;
                    default -> throw new IllegalArgumentException("No operation defined for " + e);
                }
        }
        return result;
    }

    @Override
    public boolean isCancelled() {
        return isCancelled;
    }

    @Override
    public void setCancelled(boolean isCancelled) {
        this.isCancelled = isCancelled;
    }
}
