package dev.gyongyosi.dbm.main.game.player;

import dev.gyongyosi.dbm.api.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.game.player.PointCategoryEnum;
import dev.gyongyosi.dbm.api.game.toggleable.Toggleable;
import dev.gyongyosi.dbm.api.game.toggleable.ToggleableEventTypeEnum;
import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.api.message.MessageBuilder;
import dev.gyongyosi.dbm.api.message.MessageColorEnum;
import dev.gyongyosi.dbm.main.event.player.both.modifiableevent.GetPointsEventImpl;

import java.text.DecimalFormat;
import java.util.*;

public class PointManager {
    private static final int MAX_POINTS = 8000;
    private final double[] points = new double[4];
    private Toggleable timer;
    private final DbmPlayer dbmPlayer;
    private final DecimalFormat f = new DecimalFormat("###0.00");
    private PointCategoryEnum pointCategory = null;
    private double accumulatedPoints = 0;
    private String lastReason = null;

    PointManager(DbmPlayer dbmPlayer) {
        this.dbmPlayer = dbmPlayer;
    }

    void init() {
        Arrays.fill(points, 0);
        this.timer = dbmPlayer.getTrial().createToggleable(40);
        this.timer.addRunnable(ToggleableEventTypeEnum.OFF, this::reset);
    }

    private void reset() {
        if (accumulatedPoints > 0) {
            int slot = pointCategory.getPosition();
            points[slot] = Math.min(points[slot] + accumulatedPoints, MAX_POINTS);
            // TODO
            //if (getPlayer() != null) // If the player disconnects mid-game
            dbmPlayer.sendMessage(
                    new MessageBuilder().setMessage(LanguageManager.getInstance().getString("core.points.category." + pointCategory.toString().toLowerCase(Locale.ROOT)).orElse("<Text not found>")).setColor(MessageColorEnum.DARK_GREEN).toMessage(),
                    new MessageBuilder().setMessage(": ").toMessage(),
                    new MessageBuilder().setMessage(lastReason + " +" + f.format(accumulatedPoints) + " (" + f.format(points[slot]) + "/" + MAX_POINTS + ")").setColor(MessageColorEnum.GREEN).toMessage()
            );
            accumulatedPoints = 0;
            lastReason = null;
            pointCategory = null;
        }
    }

    void addPoints(PointCategoryEnum category, double amount, String reason, boolean instantlySay) {
        Objects.requireNonNull(reason);
        Objects.requireNonNull(category);
        if ((this.pointCategory != category || !reason.equalsIgnoreCase(lastReason)))
            reset();
        GetPointsEventImpl event = new GetPointsEventImpl(dbmPlayer, category, amount);
        dbmPlayer.getTrial().runEvent(event);
        double result = event.calculateResult();
        if (!event.isCancelled() && result > 0) {
            this.pointCategory = category;
            accumulatedPoints += result;
            lastReason = reason;
            timer.on();
            timer.reset();
            if (instantlySay)
                reset();
        }
    }

    List<Double> getPoints() {
        List<Double> list = new ArrayList<>();
        for (int i = 0; i < 4; i++)
            list.add(points[i]);
        list.add(getTotalPoints());
        return list;
    }

    private double getTotalPoints() {
        double sum = 0;
        for (int i = 0; i < 4; i++)
            sum += points[i];
        return sum;
    }
}
