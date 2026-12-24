package de.zyk1or.tweaks.gui;

import de.zyk1or.tweaks.Config;
import de.zyk1or.tweaks.Zyk;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class ZykScreen extends Screen {
    private static final int W = 400;
    private static final int H = 240;
    private static final String SEARCH = "search";
    private static String focused;

    private final List<Hit> hits = new ArrayList<>();
    private Module module;
    private Consumer<ItemStack> picker;
    private String search = "";
    private int category;
    private int scroll;
    private int homeScroll;
    private int contentHeight;
    private int viewHeight;
    private Supplier<String> focusGet;
    private Consumer<String> focusSet;
    private Drag dragging;
    private float scale = 1.0F;
    /** Mausposition aus dem letzten Frame, schon auf die GUI-Größe umgerechnet. */
    private double mouseGuiX;
    private double mouseGuiY;

    public ZykScreen() {
        super(Text.literal("Zyk1or"));
        focused = null;
    }

    public ZykScreen(String moduleId) {
        this();
        this.module = Modules.byId(moduleId);
    }

    static boolean isFocused(String id) {
        return id.equals(focused);
    }

    void focus(String id, Supplier<String> get, Consumer<String> set) {
        focused = id;
        this.focusGet = get;
        this.focusSet = set;
    }

    void pick(Consumer<ItemStack> then) {
        this.picker = then;
        this.search = "";
        this.scroll = 0;
        focused = null;
    }

    static ItemStack stack(String id) {
        Identifier key = Identifier.tryParse(id);
        if (key == null) return ItemStack.EMPTY;
        Item item = Registries.ITEM.get(key);
        return new ItemStack(item);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        // Kein Blur: die Welt bleibt scharf, abgedunkelt wird in render().
    }

    @Override
    public void removed() {
        focused = null;
        Zyk.cfg.save();
    }

    private double sx(double v) {
        return (v - this.width / 2.0) / this.scale + this.width / 2.0;
    }

    private double sy(double v) {
        return (v - this.height / 2.0) / this.scale + this.height / 2.0;
    }

    @Override
    public void render(DrawContext g, int mouseX, int mouseY, float delta) {
        Config c = Zyk.cfg;
        // Passt sich an kleine Fenster an. Während eines Ziehens bleibt die Größe stehen.
        if (this.dragging == null) {
            this.scale = Math.min(c.uiScale, Math.min((this.width - 36.0F) / W, (this.height - 36.0F) / H));
        }
        double mx = sx(mouseX);
        double my = sy(mouseY);
        this.mouseGuiX = mx;
        this.mouseGuiY = my;
        // Schieberegler folgen der Maus, solange gezogen wird.
        if (this.dragging != null) this.dragging.click.at(mx, my);
        this.hits.clear();
        g.fill(0, 0, this.width, this.height, (int) (c.worldDim * 255) << 24);

        g.getMatrices().pushMatrix();
        g.getMatrices().translate(this.width / 2.0F, this.height / 2.0F);
        g.getMatrices().scale(this.scale, this.scale);
        g.getMatrices().translate(-this.width / 2.0F, -this.height / 2.0F);

        int x = (this.width - W) / 2;
        int y = (this.height - H) / 2;
        if (c.bgImage) {
            Ui.wall(g, Ui.theme(), x, y, W, H, c.bgBright);
        } else {
            g.fill(x, y, x + W, y + H, Ui.theme().card());
        }
        Ui.particles(g, x, y, W, H, false);
        Ui.frame(g, x, y, W, H);
        header(g, x, y, mx, my);

        if (this.picker != null) {
            picker(g, x, y, mx, my);
        } else if (this.module != null) {
            module(g, x, y, mx, my);
        } else {
            home(g, x, y, mx, my);
        }
        Ui.decorations(g, x, y, W, H);
        Ui.particles(g, x, y, W, H, true);
        g.getMatrices().popMatrix();
    }

    private void hit(int x, int y, int w, int h, Runnable run) {
        this.hits.add(new Hit(x, y, w, h, (a, b) -> run.run(), null));
    }

    private boolean over(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private void button(DrawContext g, int x, int y, int w, String label, double mx, double my, Runnable run) {
        Ui.card(g, x, y, w, 16, over(mx, my, x, y, w, 16));
        String s = Ui.fit(label, w - 6);
        Ui.label(g, s, x + (w - Ui.width(s)) / 2, y + 4, Ui.theme().text());
        hit(x, y, w, 16, run);
    }

    private void header(DrawContext g, int x, int y, double mx, double my) {
        Ui.card(g, x + 6, y + 6, 224, 24, false);
        String title;
        if (this.picker != null) {
            title = "Item wählen";
        } else if (this.module != null) {
            title = this.module.name();
        } else {
            title = "Essential Tweaks";
        }
        if (this.module == null && this.picker == null) {
            Ui.icon(g, "effects", x + 9, y + 6, 24);
            Ui.label(g, title, x + 37, y + 14, Ui.accent());
        } else {
            button(g, x + 10, y + 10, 22, "<", mx, my, this::back);
            if (this.module != null && this.picker == null) Ui.icon(g, this.module.icon(), x + 36, y + 6, 24);
            Ui.label(g, Ui.fit(title, 160), x + 64, y + 14, Ui.accent());
        }

        int sx = x + 236;
        boolean on = SEARCH.equals(focused);
        Ui.card(g, sx, y + 6, 158, 24, over(mx, my, sx, y + 6, 158, 24));
        if (on) Ui.border(g, sx, y + 6, 158, 24, Ui.accent());
        g.fill(sx + 8, y + 13, sx + 15, y + 14, Ui.accent());
        g.fill(sx + 8, y + 19, sx + 15, y + 20, Ui.accent());
        g.fill(sx + 7, y + 14, sx + 8, y + 19, Ui.accent());
        g.fill(sx + 15, y + 14, sx + 16, y + 19, Ui.accent());
        g.fill(sx + 15, y + 20, sx + 19, y + 23, Ui.accent());
        String shown = this.search;
        while (shown.length() > 1 && Ui.width(shown) > 124) shown = shown.substring(1);
        if (shown.isEmpty() && !on) {
            Ui.label(g, "Suchen...", sx + 25, y + 14, Ui.theme().dim());
        } else {
            Ui.label(g, shown + (System.currentTimeMillis() / 500 % 2 == 0 ? "_" : ""), sx + 25, y + 14, Ui.theme().text());
        }
        hit(sx, y + 6, 158, 24, () -> focus(SEARCH, () -> this.search, s -> {
            this.search = s;
            this.scroll = 0;
            this.homeScroll = 0;
        }));
    }

    private static boolean matches(String text, String query) {
        return text.toLowerCase(Locale.ROOT).contains(query);
    }

    private void home(DrawContext g, int x, int y, double mx, double my) {
        Config c = Zyk.cfg;
        String q = this.search.toLowerCase(Locale.ROOT).trim();
        int tabX = x + 8;
        for (int i = 0; i < Modules.CATEGORIES.length; i++) {
            int n = i;
            int tw = 60;
            button(g, tabX, y + 35, tw, Modules.CATEGORIES[i], mx, my, () -> {
                this.category = n;
                this.homeScroll = 0;
            });
            if (this.category == i) g.fill(tabX + 4, y + 49, tabX + tw - 4, y + 51, Ui.accent());
            tabX += tw + 5;
        }

        int top = y + 55;
        int bottom = y + H - 26;
        int cols = c.columns;
        int cw = (384 - (cols - 1) * 6) / cols;
        int ch = 58;
        int index = 0;
        g.enableScissor(x, top, x + W, bottom);
        for (Module m : Modules.all()) {
            if (this.category != 0 && q.isEmpty() && !m.category().equals(Modules.CATEGORIES[this.category])) continue;
            String found = null;
            if (!q.isEmpty() && !matches(m.name() + " " + m.description(), q)) {
                for (Opt o : m.options()) {
                    if (o.searchable() && matches(o.label, q)) {
                        found = o.label;
                        break;
                    }
                }
                if (found == null) continue;
            }
            int cx = x + 8 + index % cols * (cw + 6);
            int cy = top + 2 + index / cols * (ch + 6) - this.homeScroll;
            index++;
            if (cy + ch < top || cy > bottom) continue;
            boolean hover = over(mx, my, cx, cy, cw, ch) && my >= top && my < bottom;
            Ui.card(g, cx, cy, cw, ch, hover);
            Ui.icon(g, m.icon(), cx + cw / 2 - 12, cy + (hover ? 3 : 5), 24);
            String name = Ui.fit(m.name(), cw - 6);
            Ui.label(g, name, cx + (cw - Ui.width(name)) / 2, cy + 33, Ui.theme().text());
            String sub = found != null ? found : c.descriptions ? m.description() : "";
            sub = Ui.fit(sub, cw - 8);
            Ui.label(g, sub, cx + (cw - Ui.width(sub)) / 2, cy + 45, found != null ? Ui.accent() : Ui.theme().dim());

            boolean keepQuery = found != null;
            clipped(cx, cy, cw, ch, top, bottom, () -> {
                this.module = m;
                this.scroll = 0;
                if (!keepQuery) this.search = "";
            });
            if (m.enabled() != null) {
                boolean active = m.enabled().getAsBoolean();
                g.fill(cx + cw - 13, cy + 4, cx + cw - 4, cy + 13, 0xC0000000);
                g.fill(cx + cw - 11, cy + 6, cx + cw - 6, cy + 11, active ? 0xFF4CE37A : 0xFF8A5560);
                clipped(cx + cw - 16, cy + 1, 15, 15, top, bottom, m.flip());
            }
        }
        g.disableScissor();
        this.viewHeight = bottom - top;
        this.contentHeight = (index + cols - 1) / cols * (ch + 6);
        this.homeScroll = Math.max(0, Math.min(this.homeScroll, this.contentHeight - this.viewHeight));
        if (index == 0) Ui.draw(g, "Nichts gefunden.", x + 12, top + 8, 0xFFFFFFFF);
        scrollbar(g, x, top, bottom, this.homeScroll);

        button(g, x + 8, y + H - 21, 68, "Mod: " + (c.modEnabled ? "AN" : "AUS"), mx, my, () -> c.modEnabled = !c.modEnabled);
        if (c.quick) {
            int bx = x + 82;
            for (int i = 0; i < c.quickCommands.size(); i++) {
                String cmd = c.quickCommands.get(i);
                button(g, bx, y + H - 21, 48, c.quickNames.get(i), mx, my, () -> {
                    this.close();
                    Zyk.command(cmd);
                });
                bx += 52;
            }
        }
    }

    /** Klickfläche auf den sichtbaren Bereich beschnitten. Später hinzugefügte gewinnen. */
    private void clipped(int x, int y, int w, int h, int top, int bottom, Runnable run) {
        int y0 = Math.max(y, top);
        int y1 = Math.min(y + h, bottom);
        if (y1 > y0) hit(x, y0, w, y1 - y0, run);
    }

    private void scrollbar(DrawContext g, int x, int top, int bottom, int pos) {
        if (this.contentHeight <= this.viewHeight) return;
        int h = Math.max(12, this.viewHeight * this.viewHeight / this.contentHeight);
        int sy = top + (this.viewHeight - h) * pos / (this.contentHeight - this.viewHeight);
        g.fill(x + W - 5, top, x + W - 2, bottom, 0x60000000);
        g.fill(x + W - 5, sy, x + W - 2, sy + h, Ui.accent());
    }

    private void module(DrawContext g, int x, int y, double mx, double my) {
        String q = this.search.toLowerCase(Locale.ROOT).trim();
        List<Opt> options = this.module.options();
        if (!q.isEmpty()) options.removeIf(o -> !o.searchable() || !matches(o.label, q));

        int top = y + 35;
        int bottom = y + H - 6;
        int ox = x + 12;
        int ow = W - 24;
        int oy = top + 2 - this.scroll;
        int total = 4;
        g.enableScissor(x, top, x + W, bottom);
        for (Opt o : options) {
            if (oy + o.height() >= top && oy <= bottom) {
                boolean inside = my >= top && my < bottom;
                o.draw(g, ox, oy, ow, inside ? mx : -1, inside ? my : -1);
                int y0 = Math.max(oy, top);
                int y1 = Math.min(oy + o.height() - 2, bottom);
                if (y1 > y0) {
                    int rowY = oy;
                    ClickAt click = (a, b) -> o.click(this, a, b, ox, rowY, ow);
                    this.hits.add(new Hit(ox, y0, ow, y1 - y0, click, o.draggable() ? new Drag(click) : null));
                }
            }
            oy += o.height();
            total += o.height();
        }
        g.disableScissor();
        this.viewHeight = bottom - top;
        this.contentHeight = total;
        this.scroll = Math.max(0, Math.min(this.scroll, total - this.viewHeight));
        if (options.isEmpty()) Ui.draw(g, "Keine Option passt zur Suche.", ox + 4, top + 8, 0xFFFFFFFF);
        scrollbar(g, x, top, bottom, this.scroll);
    }

    private void picker(DrawContext g, int x, int y, double mx, double my) {
        String q = this.search.toLowerCase(Locale.ROOT).trim().replace(' ', '_');
        List<ItemStack> items = new ArrayList<>();
        if (q.isEmpty()) {
            if (this.client != null && this.client.player != null) {
                for (ItemStack s : this.client.player.getInventory().getMainStacks()) {
                    if (!s.isEmpty()) items.add(s);
                }
            }
        } else {
            for (Item item : Registries.ITEM) {
                ItemStack s = new ItemStack(item);
                if (!s.isEmpty() && (Zyk.id(s).contains(q) || matches(s.getName().getString(), this.search.toLowerCase(Locale.ROOT)))) {
                    items.add(s);
                }
                if (items.size() >= 160) break;
            }
        }
        Ui.card(g, x + 8, y + 36, 384, 16, false);
        Ui.label(g, q.isEmpty() ? "Dein Inventar. Tippe in die Suche für alle Items." : items.size() + " Treffer",
                x + 16, y + 40, Ui.theme().dim());
        int top = y + 56;
        int bottom = y + H - 8;
        g.enableScissor(x, top, x + W, bottom);
        for (int i = 0; i < items.size(); i++) {
            ItemStack s = items.get(i);
            int bx = x + 16 + i % 16 * 23;
            int by = top + i / 16 * 23 - this.scroll;
            if (by + 21 < top || by > bottom) continue;
            Ui.card(g, bx, by, 21, 21, over(mx, my, bx, by, 21, 21));
            g.drawItem(s, bx + 2, by + 2);
            g.drawStackOverlay(this.textRenderer, s, bx + 2, by + 2);
            clipped(bx, by, 21, 21, top, bottom, () -> {
                this.picker.accept(s.copy());
                this.picker = null;
                this.search = "";
                this.scroll = 0;
                focused = null;
            });
        }
        g.disableScissor();
        this.viewHeight = bottom - top;
        this.contentHeight = (items.size() + 15) / 16 * 23;
        this.scroll = Math.max(0, Math.min(this.scroll, this.contentHeight - this.viewHeight));
        scrollbar(g, x, top, bottom, this.scroll);
    }

    private void back() {
        focused = null;
        this.search = "";
        this.scroll = 0;
        if (this.picker != null) {
            this.picker = null;
        } else {
            this.module = null;
        }
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() != 0) return false;
        double a = this.mouseGuiX;
        double b = this.mouseGuiY;
        focused = null;
        for (int i = this.hits.size() - 1; i >= 0; i--) {
            Hit h = this.hits.get(i);
            if (over(a, b, h.x, h.y, h.w, h.h)) {
                Ui.sound("click", 0.95F + (float) Math.random() * 0.1F);
                this.dragging = h.drag;
                h.click.at(a, b);
                return true;
            }
        }
        return true;
    }

    @Override
    public boolean mouseReleased(Click click) {
        this.dragging = null;
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        int max = Math.max(0, this.contentHeight - this.viewHeight);
        if (this.module == null && this.picker == null) {
            this.homeScroll = Math.max(0, Math.min(this.homeScroll - (int) (vertical * 20.0), max));
        } else {
            this.scroll = Math.max(0, Math.min(this.scroll - (int) (vertical * 20.0), max));
        }
        return true;
    }

    @Override
    public boolean charTyped(CharInput input) {
        // Einfach lostippen öffnet die Suche.
        if (focused == null) {
            if (input.asString().isBlank()) return false;
            focus(SEARCH, () -> this.search, s -> {
                this.search = s;
                this.scroll = 0;
                this.homeScroll = 0;
            });
        }
        String s = this.focusGet.get();
        if (s.length() < 64) this.focusSet.accept(s + input.asString());
        return true;
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        int key = input.getKeycode();
        if (focused != null) {
            if (key == 259) {
                String s = this.focusGet.get();
                if (!s.isEmpty()) this.focusSet.accept(s.substring(0, s.length() - 1));
            } else if (key == 257 || key == 256) {
                focused = null;
            }
            return true;
        }
        if (key == 256 && (this.module != null || this.picker != null || !this.search.isEmpty())) {
            back();
            return true;
        }
        return super.keyPressed(input);
    }

    private interface ClickAt {
        void at(double x, double y);
    }

    private record Drag(ClickAt click) {
    }

    private record Hit(int x, int y, int w, int h, ClickAt click, Drag drag) {
    }
}
