package io.github.flemmli97.fateubw.common.entity.utils;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BooleanSupplier;

/**
 * State Tracker to smoothly interpolate between state changes
 */
public class ConditionStateTracker {

    private final Map<ResourceLocation, State> states = new HashMap<>();

    private final Map<ResourceLocation, ActiveHandler> active = new HashMap<>();

    public ConditionStateTracker registerState(ResourceLocation id, BooleanSupplier active, int transition) {
        this.active.put(id, new ActiveHandler(active, transition));
        return this;
    }

    public void tick() {
        this.active.forEach((id, handler) -> {
            State state = this.states.computeIfAbsent(id, k -> new State(handler.transition()));
            state.active = handler.active().getAsBoolean();
            if (state.active) {
                state.transition = Math.min(state.transitionMax, ++state.transition);
            } else {
                state.transition = Math.max(-1, --state.transition);
            }
        });
    }

    public float getProgress(ResourceLocation id, float partialTick) {
        State state = this.states.get(id);
        if (state == null) return 0;
        return Mth.clamp((state.transition + (state.active ? partialTick : -partialTick)) / (float) state.transitionMax, 0, 1);
    }

    public record ActiveHandler(BooleanSupplier active, int transition) {
    }

    private static class State {

        private final int transitionMax;

        private boolean active;
        private int transition;

        private State(int transitionMax) {
            this.transitionMax = transitionMax;
        }
    }
}
