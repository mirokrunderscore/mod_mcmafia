package mcMafia.mod_do_mcmafia_plugin.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;

public class Mod_do_mcmafia_pluginClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            // Enforce this every tick. This also catches F5 presses made during loading
            // and resets a third-person preference saved in options.txt.
            if (client.options.getPerspective() != Perspective.FIRST_PERSON) {
                client.options.setPerspective(Perspective.FIRST_PERSON);
            }

            if (client.currentScreen instanceof TitleScreen
                    || client.currentScreen instanceof MultiplayerScreen) {
                client.setScreen(new MafiaTitleScreen());
            }
        });
    }
}
