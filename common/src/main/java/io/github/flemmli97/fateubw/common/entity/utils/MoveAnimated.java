package io.github.flemmli97.fateubw.common.entity.utils;

public interface MoveAnimated {

    MoveStateTracker moveStateTracker();

    default float getMoveTick(float partialTick) {
        return this.moveStateTracker().getMoveTick(partialTick);
    }

    default float interpolatedMoveTick(float partialTick) {
        return this.moveStateTracker().interpolatedMoveTick(partialTick);
    }

    default float interpolatedMoveTickOf(MoveType type, float partialTick) {
        return this.moveStateTracker().interpolatedMoveTickOf(type, partialTick);
    }
}
