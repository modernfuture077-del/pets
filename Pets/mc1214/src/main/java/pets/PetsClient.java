package pets;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

public class PetsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Config.load();
        KeyBinding open = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "Меню питомцев", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_O, "Pets"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            Follower.tick(client);
            while (open.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new PetScreen());
            }
        });

        WorldRenderEvents.AFTER_ENTITIES.register(ctx -> {
            if (ctx.consumers() == null) return;
            Vec3d cam = ctx.camera().getPos();
            PetRenderer.render(ctx.matrixStack(), ctx.consumers().getBuffer(RenderLayer.getDebugQuads()),
                cam.x, cam.y, cam.z, ctx.tickCounter().getTickDelta(false));
        });
    }
}
