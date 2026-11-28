package com.avoid.jadenman;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

public final class JadenManClient implements ClientModInitializer {
    private static KeyBinding glideKey;

    @Override
    public void onInitializeClient() {
        JadenConfig.load();

        glideKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.jadenman.glide",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_R,
                KeyBinding.Category.create(Identifier.of("jadenman", "main"))
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (glideKey.wasPressed()) {
                JadenConfig.enabled = !JadenConfig.enabled;
                JadenConfig.save();
                notifyPlayer(client, "Glide " + (JadenConfig.enabled ? "enabled" : "disabled"));
            }

            if (!JadenConfig.enabled || client.player == null || client.world == null) return;
            if (client.player.isOnGround() || client.player.isTouchingWater() || client.player.isFallFlying()) return;
            if (!client.options.jumpKey.isPressed()) return;

            Vec3d velocity = client.player.getVelocity();
            Vec3d look = client.player.getRotationVec(1.0F);
            double horizontal = Math.sqrt(look.x * look.x + look.z * look.z);
            if (horizontal < 0.001) return;

            // Gentle air-glide: preserve forward movement and limit downward speed.
            double vx = velocity.x + (look.x / horizontal) * 0.035;
            double vz = velocity.z + (look.z / horizontal) * 0.035;
            double vy = Math.max(velocity.y, -0.08);
            client.player.setVelocity(vx, vy, vz);
        });

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(literal("jadenman")
                        .then(literal("enable").executes(context -> setEnabled(context.getSource().getClient(), true)))
                        .then(literal("disable").executes(context -> setEnabled(context.getSource().getClient(), false)))
                        .then(literal("toggle").executes(context -> setEnabled(context.getSource().getClient(), !JadenConfig.enabled)))
                        .then(literal("status").executes(context -> {
                            notifyPlayer(context.getSource().getClient(), "Glide is " + (JadenConfig.enabled ? "enabled" : "disabled"));
                            return 1;
                        }))
                )
        );
    }

    private static int setEnabled(MinecraftClient client, boolean value) {
        JadenConfig.enabled = value;
        JadenConfig.save();
        notifyPlayer(client, "Glide " + (value ? "enabled" : "disabled"));
        return 1;
    }

    private static void notifyPlayer(MinecraftClient client, String message) {
        if (client.player != null) client.player.sendMessage(Text.literal("[Jaden Man] " + message), false);
    }
}
