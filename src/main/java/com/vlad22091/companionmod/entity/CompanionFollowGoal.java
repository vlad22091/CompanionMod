package com.vlad22091.companionmod.entity;

import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;

import java.util.EnumSet;

/** Мінімальна ціль «іти за власником». Без телепорту; пізніше її замінять власні маршрути. */
public class CompanionFollowGoal extends Goal {
    private final CompanionEntity companion;
    private final double speed;
    private final float startDistance;
    private final float stopDistance;
    private Player owner;
    private int recalcDelay;

    public CompanionFollowGoal(CompanionEntity companion, double speed,
                               float startDistance, float stopDistance) {
        this.companion = companion;
        this.speed = speed;
        this.startDistance = startDistance;
        this.stopDistance = stopDistance;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (companion.getMode() != CompanionMode.FOLLOW) return false;
        Player o = companion.getOwner(); // null, якщо власник в іншому вимірі чи не в мережі
        if (o == null || o.isSpectator()) return false;
        if (companion.distanceToSqr(o) < startDistance * startDistance) return false;
        this.owner = o;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        if (companion.getMode() != CompanionMode.FOLLOW) return false;
        if (owner == null || owner.isRemoved()) return false;
        if (companion.getNavigation().isDone()) return false;
        return companion.distanceToSqr(owner) > stopDistance * stopDistance;
    }

    @Override
    public void start() {
        recalcDelay = 0;
    }

    @Override
    public void stop() {
        owner = null;
        companion.getNavigation().stop();
    }

    @Override
    public void tick() {
        companion.getLookControl().setLookAt(owner, 10.0F, companion.getMaxHeadXRot());
        if (--recalcDelay <= 0) {
            recalcDelay = this.adjustedTickDelay(10);
            companion.getNavigation().moveTo(owner, speed);
        }
    }
}