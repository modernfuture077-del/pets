package pets;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

public class PetsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Config.load();
        KeyBinding open = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "Меню питомцев", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_O, KeyBinding.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            Follower.tick(client);
            while (open.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new PetScreen());
            }
        });

        WorldRenderEvents.AFTER_ENTITIES.register(ctx -> {
            if (ctx.consumers() == null) return;
            Vec3d cam = ctx.worldState().cameraRenderState.pos;
            PetRenderer.render(ctx.matrices(), ctx.consumers().getBuffer(RenderLayers.debugQuads()),
                cam.x, cam.y, cam.z,
                MinecraftClient.getInstance().getRenderTickCounter().getTickProgress(false));
        });
    }
}
