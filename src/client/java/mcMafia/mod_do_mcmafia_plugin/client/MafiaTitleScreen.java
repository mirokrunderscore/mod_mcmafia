package mcMafia.mod_do_mcmafia_plugin.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;

import java.net.URI;

/** Self-contained main menu: no vanilla title widgets or logo are rendered. */
public final class MafiaTitleScreen extends Screen {
    public static final String PRODUCTION_SERVER = "mcMafia.exaroton.me";
    public static final String DEVELOPMENT_SERVER = "localhost";
    private static final URI VIDEO_URL = URI.create("https://www.youtube.com/watch?v=S8ycWySMn3k");
    private static final Identifier VIDEO_THUMBNAIL = Identifier.of(
            "mod_do_mcmafia_plugin", "textures/gui/video_thumbnail.png");
    private static final Identifier CUSTOM_LOGO = Identifier.of(
            "mod_do_mcmafia_plugin", "textures/gui/minecraft_mafia.png");

    private int videoX;
    private int videoY;
    private int videoWidth;
    private int videoHeight;

    public MafiaTitleScreen() {
        super(Text.literal("Minecraft Mafia"));
    }

    @Override
    protected void init() {
        int buttonWidth = 240;
        int left = this.width / 2 - buttonWidth / 2;
        int top = Math.max(145, this.height / 2);

        Text joinLabel = Text.empty()
                .append(Text.literal("Do\u0142\u0105cz do ").formatted(Formatting.WHITE))
                .append(Text.literal("Mafii").formatted(Formatting.RED, Formatting.BOLD));
        this.addDrawableChild(ButtonWidget.builder(joinLabel, button -> connect())
                .dimensions(left, top, buttonWidth, 20).build());
        this.addDrawableChild(ButtonWidget.builder(
                        Text.literal("Poradnik").formatted(Formatting.GOLD),
                        button -> this.client.setScreen(new MafiaGuideScreen(this)))
                .dimensions(left, top + 24, buttonWidth, 20).build());
        this.addDrawableChild(ButtonWidget.builder(Text.translatable("menu.options"),
                        button -> this.client.setScreen(new OptionsScreen(this, this.client.options)))
                .dimensions(left, top + 48, 117, 20).build());
        this.addDrawableChild(ButtonWidget.builder(Text.translatable("menu.quit"), button -> this.client.scheduleStop())
                .dimensions(left + 123, top + 48, 117, 20).build());

        // Responsive 16:9 card; retain the requested 50 px margin where space permits.
        videoWidth = Math.min(320, Math.max(120, this.width / 4));
        videoWidth = Math.min(videoWidth, Math.max(120, this.width - 100));
        videoHeight = videoWidth * 9 / 16;
        videoX = Math.max(10, this.width - videoWidth - 50);
        videoY = 50;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Screen.render paints the panorama in 1.21.4, so custom layers must
        // be drawn after it or they are completely covered.
        super.render(context, mouseX, mouseY, delta);

        int logoAreaLeft = 20;
        int logoAreaRight = Math.max(logoAreaLeft + 180, videoX - 20);
        int logoWidth = Math.min(502, logoAreaRight - logoAreaLeft);
        int logoHeight = logoWidth * 560 / 2006;
        int logoX = logoAreaLeft + (logoAreaRight - logoAreaLeft - logoWidth) / 2;
        context.drawTexture(RenderLayer::getGuiTextured, CUSTOM_LOGO,
                logoX, 18, 0, 0,
                logoWidth, logoHeight, 2006, 560, 2006, 560);

        boolean hovered = isOverVideo(mouseX, mouseY);
        context.fill(videoX - 3, videoY - 3, videoX + videoWidth + 3, videoY + videoHeight + 3,
                hovered ? 0xFFFF3333 : 0xCC111111);
        context.drawTexture(RenderLayer::getGuiTextured, VIDEO_THUMBNAIL,
                videoX, videoY, 0, 45, videoWidth, videoHeight, 480, 270, 480, 360);

    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && isOverVideo(mouseX, mouseY)) {
            Util.getOperatingSystem().open(VIDEO_URL);
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private boolean isOverVideo(double mouseX, double mouseY) {
        return mouseX >= videoX && mouseX < videoX + videoWidth
                && mouseY >= videoY && mouseY < videoY + videoHeight;
    }

    private void connect() {
        String address = Screen.hasShiftDown() ? DEVELOPMENT_SERVER : PRODUCTION_SERVER;
        ServerInfo info = new ServerInfo("Minecraft Mafia", address, ServerInfo.ServerType.OTHER);
        ConnectScreen.connect(this, this.client, ServerAddress.parse(address), info, false, null);
    }
}
