package com.knockbackmeter;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.world.InteractionResult;

public class KnockbackMeterClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        KnockbackConfig.load();

        AttackEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
            if (level.isClientSide()) {
                KnockbackTracker.onAttack(player, entity);
            }
            return InteractionResult.PASS;
        });

        ClientTickEvents.END_CLIENT_TICK.register(KnockbackTracker::tick);
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> KnockbackTracker.reset());
    }
}
