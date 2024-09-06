package dev.gyongyosi.dbm.main.onboarding.advisor;

public interface DbmPlayerAdvisor {
    void missedQuickAttack();
    void successfulQuickAttack();
    void usedLungeAttack();

    void missedSkillCheck();
    void successfulSkillCheck();
}
