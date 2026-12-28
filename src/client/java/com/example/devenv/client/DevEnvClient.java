package com.example.devenv.client;

import com.example.devenv.client.render.StaffLayer;
import com.example.devenv.client.render.StaffModel;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityTypes;

public class DevEnvClient implements ClientModInitializer {
	private static final Identifier HUD_TEXT_ID = Identifier.fromNamespaceAndPath("devenv", "hud_text");
	private static final String MESSAGE = "devenv mod is running!";

	@Override
	public void onInitializeClient() {
		HudElementRegistry.addLast(HUD_TEXT_ID, DevEnvClient::renderHudText);

		ModelLayerRegistry.registerModelLayer(StaffModel.LAYER, StaffModel::createLayer);
		LivingEntityRenderLayerRegistrationCallback.EVENT.register((entityType, entityRenderer, registrationHelper, context) -> {
			if (entityType == EntityTypes.PLAYER && entityRenderer instanceof AvatarRenderer<?> avatarRenderer) {
				registrationHelper.register(new StaffLayer(avatarRenderer, context.getModelSet()));
			}
		});
	}

	private static void renderHudText(GuiGraphicsExtractor graphics) {
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.player == null) {
			return;
		}

		Font font = minecraft.font;
		int x = 8;
		int y = 8;

		// Dark translucent backdrop so the text stays readable in any scene.
		graphics.fill(x - 4, y - 4, x + font.width(MESSAGE) + 4, y + font.lineHeight + 4, 0x80000000);
		graphics.text(font, MESSAGE, x, y, 0xFFFFFFFF, true);
	}
}
