package dev.gyongyosi.dbm.spigot.command.test;

import dev.gyongyosi.dbm.api.game.reason.SkillCheckReasonBuilder;
import dev.gyongyosi.dbm.api.game.skillcheck.SkillCheck;
import dev.gyongyosi.dbm.main.game.player.DbmPlayerImpl;
import dev.gyongyosi.dbm.main.game.player.SurvivorImpl;
import dev.gyongyosi.dbm.spigot.command.Executable;
import org.bukkit.command.CommandSender;

import java.util.Optional;

public class CommandSkillCheck implements Executable {
    private final DbmPlayerImpl player;

    public CommandSkillCheck(DbmPlayerImpl player) {
        this.player = player;
    }

    @Override
    public void execute(CommandSender sender) {
        if (player instanceof SurvivorImpl survivorImpl) {
            Optional<SkillCheck> opt = survivorImpl.getTrial().createSkillCheck(survivorImpl, new SkillCheckReasonBuilder().setDbmPlayer(survivorImpl).build());
            if (opt.isEmpty())
                return;
            SkillCheck sc = opt.get();
            sc.addFailRunnable(() -> survivorImpl.sendMessage("Failed Skill Check"));
            sc.addGoodRunnable(() -> survivorImpl.sendMessage("Good Skill Check"));
            sc.addGreatRunnable(() -> survivorImpl.sendMessage("Great Skill Check"));
            survivorImpl.showSkillCheck(sc);
        } else
            sender.sendMessage("Player is not a Survivor.");
    }
}
