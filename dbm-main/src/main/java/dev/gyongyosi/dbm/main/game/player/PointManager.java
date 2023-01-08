package dev.gyongyosi.dbm.main.game.player;

import dev.gyongyosi.dbm.api.interfaces.Toggleable;
import dev.gyongyosi.dbm.api.interfaces.event.player.both.modifiableevent.GetPointsEvent;
import dev.gyongyosi.dbm.api.interfaces.player.DbmPlayer;
import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.api.timer.ToggleableEventManager;
import dev.gyongyosi.dbm.api.util.MessageBuilder;
import dev.gyongyosi.dbm.api.util.MessageColorEnum;
import dev.gyongyosi.dbm.api.util.PointCategoryEnum;
import dev.gyongyosi.dbm.api.util.TimerEventTypeEnum;
import dev.gyongyosi.dbm.main.event.player.both.modifiableevent.GetPointsEventImpl;

import java.util.ArrayList;
import java.util.Locale;

public class PointManager {
    final int MAX_POINTS = 8000;
    int[] points = new int[4];
    int slot;
    PointCategoryEnum pointCategory;
    double accumulatedPoints;
    String lastReason;
    final Toggleable timer;
    final DbmPlayer dbmPlayer;

    PointManager(Toggleable timer, DbmPlayer dbmPlayer){
        this.timer = timer;
        this.dbmPlayer = dbmPlayer;
        ToggleableEventManager.addRunnable(this.timer, TimerEventTypeEnum.OFF, this::reset);
        timer.on();
    }

    private void reset(){
        if (accumulatedPoints > 0) {
            points[slot] = (int)Math.min(Math.round(points[slot] + accumulatedPoints), MAX_POINTS);
            // TODO
            //if (getPlayer() != null) // If the player disconnects mid-game
            dbmPlayer.sendMessage(
                    new MessageBuilder().setMessage(LanguageManager.getString("core.points.category." + pointCategory.toString().toLowerCase(Locale.ROOT)).orElse("<Text not found>")).setColor(MessageColorEnum.DARK_GREEN).toMessage(),
                    new MessageBuilder().setMessage(": ").toMessage(),
                    new MessageBuilder().setMessage(lastReason + " +" + Math.round(accumulatedPoints) + " (" + points[slot] + "/" + MAX_POINTS + ")").setColor(MessageColorEnum.GREEN).toMessage()
            );
            slot = 0;
            accumulatedPoints = 0;
            lastReason = null;
        }
    }

    void addPoints(PointCategoryEnum category, double amount, String reason, boolean instantlySay){
        int slot = category.getPosition();
        if ((this.slot != slot || !reason.equalsIgnoreCase(lastReason)))
            reset();
        GetPointsEvent event = new GetPointsEventImpl(dbmPlayer, category, amount);
        dbmPlayer.getGame().runEvent(event);
        this.slot = slot;
        this.pointCategory = category;
        accumulatedPoints += event.getValue();
        lastReason = reason;
        timer.on();
        if (instantlySay)
            reset();
    }

    ArrayList<Integer> getPoints(){
        ArrayList<Integer> list = new ArrayList<>();
        for (int i = 0; i < 4; i++)
            list.add(points[i]);
        list.add(getTotalPoints());
        return list;
    }

    private int getTotalPoints(){
        int sum = 0;
        for (int i = 0; i < 4; i++)
            sum += points[i];
        return sum;
    }
}
