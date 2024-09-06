package dev.gyongyosi.dbm.main.onboarding.advisor;

import dev.gyongyosi.dbm.api.game.player.DbmPlayer;
import dev.gyongyosi.dbm.main.onboarding.advisor.advice.Advice;
import dev.gyongyosi.dbm.main.onboarding.advisor.advice.MissedQuickAttackAdvice;
import dev.gyongyosi.dbm.main.onboarding.advisor.advice.MissedSkillCheckAdvice;

import java.util.HashMap;
import java.util.Map;

class EnabledDbmPlayerAdvisor implements DbmPlayerAdvisor {
    private final Map<Class<? extends Advice>, Advice> adviceMap = new HashMap<>();

    EnabledDbmPlayerAdvisor(DbmPlayer dbmPlayer) {
        adviceMap.put(MissedQuickAttackAdvice.class, new MissedQuickAttackAdvice(dbmPlayer));
        adviceMap.put(MissedSkillCheckAdvice.class, new MissedSkillCheckAdvice(dbmPlayer));
    }

    @Override
    public void missedQuickAttack() {
        adviceMap.get(MissedQuickAttackAdvice.class).increaseCounter();
    }

    @Override
    public void successfulQuickAttack() {
        adviceMap.get(MissedQuickAttackAdvice.class).resetCounter();
    }

    @Override
    public void usedLungeAttack() {
        adviceMap.get(MissedQuickAttackAdvice.class).disable();
    }

    @Override
    public void missedSkillCheck() {
        adviceMap.get(MissedSkillCheckAdvice.class).increaseCounter();
    }

    @Override
    public void successfulSkillCheck() {
        adviceMap.get(MissedSkillCheckAdvice.class).disable();
    }
}
