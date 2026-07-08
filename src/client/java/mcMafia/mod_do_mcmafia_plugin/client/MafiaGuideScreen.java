package mcMafia.mod_do_mcmafia_plugin.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public final class MafiaGuideScreen extends Screen {
    private static final Page[] PAGES = {
            new Page("CEL GRY", Formatting.GOLD, new String[]{
                    "Mafia to gra dedukcyjna prowadzona przez Mistrza Gry.",
                    "Osada szuka Mafii; Mafia eliminuje mieszka\u0144c\u00F3w noc\u0105.",
                    "Nie ujawniaj swojej roli. Obserwuj, s\u0142uchaj i przekonuj."}),
            new Page("ROLE", Formatting.RED, new String[]{
                    "Mafia - wsp\u00F3lnie wybiera nocn\u0105 ofiar\u0119.",
                    "Szeryf - noc\u0105 sprawdza rol\u0119 jednej osoby.",
                    "Anio\u0142 - chroni osob\u0119; nie mo\u017Ce chroni\u0107 tej samej 2 noce.",
                    "B\u0142azen - wygrywa tylko po eliminacji w g\u0142osowaniu dnia.",
                    "Osadnik - dedukuje i g\u0142osuje bez nocnej umiej\u0119tno\u015Bci."}),
            new Page("NOC", Formatting.DARK_BLUE, new String[]{
                    "W nocy \u017Cywi gracze \u015Bpi\u0105 i nie mog\u0105 podgl\u0105da\u0107.",
                    "MG kolejno budzi Mafi\u0119, Anio\u0142a (je\u015Bli gra) i Szeryfa.",
                    "Trzymaj przedmiot i kliknij gracza, na kt\u00F3rego patrzysz.",
                    "Mafia musi jednomy\u015Blnie wskaza\u0107 ten sam cel.",
                    "Wyb\u00F3r mo\u017Cna zmieni\u0107 do zatwierdzenia go przez MG."}),
            new Page("DZIE\u0143 I G\u0141OSOWANIE", Formatting.YELLOW, new String[]{
                    "Po ujawnieniu wyniku gracze dyskutuj\u0105.",
                    "Runda 1: ka\u017Cdy \u017Cywy wskazuje jednego podejrzanego.",
                    "Dwie osoby z najwi\u0119ksz\u0105 liczb\u0105 g\u0142os\u00F3w broni\u0105 si\u0119.",
                    "Runda 2: wszyscy wybieraj\u0105 jedn\u0105 z tych dw\u00F3ch os\u00F3b.",
                    "Wi\u0119kszo\u015B\u0107 eliminuje; remis rozstrzyga losowanie."}),
            new Page("STEROWANIE I ZASADY", Formatting.GREEN, new String[]{
                    "Celuj wzrokiem i u\u017Cywaj przedmiot\u00F3w akcji z paska.",
                    "Nie pr\u00F3buj zdejmowa\u0107 przedmiot\u00F3w nocnego zaciemnienia.",
                    "Widok trzecioosobowy jest wy\u0142\u0105czony przez ca\u0142y czas.",
                    "Roz\u0142\u0105czenie aktywnego gracza wstrzymuje rozgrywk\u0119.",
                    "Martwi trafiaj\u0105 do osobnego pokoju i nie wracaj\u0105 do gry."}),
            new Page("WARUNKI ZWYCI\u0118STWA", Formatting.AQUA, new String[]{
                    "Osada wygrywa po usuni\u0119ciu ca\u0142ej Mafii.",
                    "Mafia wygrywa, gdy ma przewag\u0119 nad reszt\u0105 \u017Cywych",
                    "lub pozostaje w sytuacji jeden na jednego.",
                    "B\u0142azen wygrywa, je\u015Bli wyrzuci go g\u0142osowanie dnia.",
                    "Nocna \u015Bmier\u0107 B\u0142azna nie daje mu zwyci\u0119stwa."})
    };

    private final Screen parent;
    private int page;

    public MafiaGuideScreen(Screen parent) {
        super(Text.literal("Poradnik Minecraft Mafia"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        rebuildButtons();
    }

    private void rebuildButtons() {
        this.clearChildren();
        int y = this.height - 32;
        ButtonWidget previous = this.addDrawableChild(ButtonWidget.builder(Text.literal("< Poprzednia"), b -> {
            page--;
            rebuildButtons();
        }).dimensions(this.width / 2 - 154, y, 100, 20).build());
        previous.active = page > 0;
        this.addDrawableChild(ButtonWidget.builder(Text.literal("Wr\u00F3\u0107"), b -> close())
                .dimensions(this.width / 2 - 50, y, 100, 20).build());
        ButtonWidget next = this.addDrawableChild(ButtonWidget.builder(Text.literal("Nast\u0119pna >"), b -> {
            page++;
            rebuildButtons();
        }).dimensions(this.width / 2 + 54, y, 100, 20).build());
        next.active = page < PAGES.length - 1;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Draw Minecraft's background and widgets first, then place the guide
        // content above the panorama instead of letting it be overwritten.
        super.render(context, mouseX, mouseY, delta);
        int panelHalfWidth = Math.min(300, this.width / 2 - 20);
        context.fill(this.width / 2 - panelHalfWidth, 12,
                this.width / 2 + panelHalfWidth, this.height - 43, 0xD0101010);

        Page current = PAGES[page];
        context.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal("MINECRAFT ").formatted(Formatting.WHITE, Formatting.BOLD)
                        .append(Text.literal("MAFIA").formatted(Formatting.RED, Formatting.BOLD)),
                this.width / 2, 24, 0xFFFFFFFF);
        context.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal(current.title).formatted(current.color, Formatting.BOLD),
                this.width / 2, 54, 0xFFFFFFFF);
        int y = 86;
        for (String line : current.lines) {
            context.drawCenteredTextWithShadow(this.textRenderer, Text.literal(line), this.width / 2, y, 0xFFFFFFFF);
            y += 20;
        }
        context.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal((page + 1) + " / " + PAGES.length).formatted(Formatting.GRAY),
                this.width / 2, this.height - 51, 0xFFAAAAAA);
    }

    @Override
    public void close() {
        this.client.setScreen(parent);
    }

    private record Page(String title, Formatting color, String[] lines) {}
}
