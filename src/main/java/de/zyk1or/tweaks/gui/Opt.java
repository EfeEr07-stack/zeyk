package de.zyk1or.tweaks.gui;

import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import net.minecraft.client.gui.DrawContext;

/** Eine Zeile (oder ein Block) in einem Modul. */
public abstract class Opt {
    public final String label;

    protected Opt(String label) {
        this.label = label;
    }

    public int height() {
        return 20;
    }

    public boolean searchable() {
        return true;
    }

    public boolean draggable() {
        return false;
    }

    public abstract void draw(DrawContext g, int x, int y, int w, double mx, double my);

    public void click(ZykScreen screen, double mx, double my, int x, int y, int w) {
    }

    protected boolean hover(double mx, double my, int x, int y, int w) {
        return mx >= x && mx < x + w && my >= y && my < y + height() - 2;
    }

    protected void base(DrawContext g, int x, int y, int w, double mx, double my) {
        Ui.card(g, x, y, w, 18, hover(mx, my, x, y, w));
        Ui.label(g, Ui.fit(label, w - 130), x + 8, y + 5, Ui.theme().text());
    }

    public static Opt toggle(String label, BooleanSupplier get, Consumer<Boolean> set) {
        return new Opt(label) {
            @Override
            public void draw(DrawContext g, int x, int y, int w, double mx, double my) {
                base(g, x, y, w, mx, my);
                boolean on = get.getAsBoolean();
                int sx = x + w - 34;
                g.fill(sx, y + 4, sx + 26, y + 14, on ? Ui.accent() : 0x80606070);
                int knob = on ? sx + 17 : sx + 1;
                g.fill(knob, y + 3, knob + 8, y + 15, 0xFFFFFFFF);
                g.fill(knob + 2, y + 5, knob + 6, y + 13, on ? Ui.accent() : 0xFF808090);
            }

            @Override
            public void click(ZykScreen screen, double mx, double my, int x, int y, int w) {
                set.accept(!get.getAsBoolean());
            }
        };
    }

    public static Opt slider(String label, Supplier<Float> get, Consumer<Float> set, float min, float max, String unit) {
        return new Opt(label) {
            @Override
            public boolean draggable() {
                return true;
            }

            @Override
            public void draw(DrawContext g, int x, int y, int w, double mx, double my) {
                base(g, x, y, w, mx, my);
                float v = get.get();
                int bx = x + w - 118;
                int fill = (int) (Math.max(0.0F, Math.min(1.0F, (v - min) / (max - min))) * 70);
                g.fill(bx, y + 8, bx + 70, y + 10, 0x80606070);
                g.fill(bx, y + 8, bx + fill, y + 10, Ui.accent());
                g.fill(bx + fill - 2, y + 4, bx + fill + 2, y + 14, Ui.accent());
                String shown = unit.equals("%") ? Math.round(v * 100.0F) + "%" : Math.round(v) + unit;
                Ui.label(g, shown, x + w - 8 - Ui.width(shown), y + 5, Ui.theme().dim());
            }

            @Override
            public void click(ZykScreen screen, double mx, double my, int x, int y, int w) {
                double f = Math.max(0.0, Math.min(1.0, (mx - (x + w - 118)) / 70.0));
                set.accept(min + (float) f * (max - min));
            }
        };
    }

    public static Opt number(String label, IntSupplier get, IntConsumer set, int min, int max, String unit) {
        return slider(label, () -> (float) get.getAsInt(), v -> set.accept(Math.round(v)), min, max, unit);
    }

    /** Klick = weiter, Klick auf die linke Hälfte des Wertes = zurück. */
    public static Opt cycle(String label, String[] names, IntSupplier get, IntConsumer set) {
        return new Opt(label) {
            @Override
            public void draw(DrawContext g, int x, int y, int w, double mx, double my) {
                base(g, x, y, w, mx, my);
                String s = Ui.fit(names[Math.floorMod(get.getAsInt(), names.length)], 108);
                Ui.label(g, "<", x + w - 126, y + 5, Ui.theme().dim());
                Ui.label(g, s, x + w - 64 - Ui.width(s) / 2, y + 5, Ui.accent());
                Ui.label(g, ">", x + w - 8, y + 5, Ui.theme().dim());
            }

            @Override
            public void click(ZykScreen screen, double mx, double my, int x, int y, int w) {
                int step = mx >= x + w - 130 && mx < x + w - 64 ? -1 : 1;
                set.accept(Math.floorMod(get.getAsInt() + step, names.length));
            }
        };
    }

    public static Opt action(String label, Runnable run) {
        return new Opt(label) {
            @Override
            public void draw(DrawContext g, int x, int y, int w, double mx, double my) {
                Ui.card(g, x, y, w, 18, hover(mx, my, x, y, w));
                String s = Ui.fit(label, w - 12);
                Ui.label(g, s, x + (w - Ui.width(s)) / 2, y + 5, Ui.accent());
            }

            @Override
            public void click(ZykScreen screen, double mx, double my, int x, int y, int w) {
                run.run();
            }
        };
    }

    public static Opt text(String label, Supplier<String> get, Consumer<String> set) {
        return new Opt(label) {
            @Override
            public void draw(DrawContext g, int x, int y, int w, double mx, double my) {
                base(g, x, y, w, mx, my);
                boolean focused = ZykScreen.isFocused(label);
                String s = get.get();
                while (s.length() > 1 && Ui.width(s) > 112) s = s.substring(1);
                int bx = x + w - 124;
                g.fill(bx, y + 2, bx + 120, y + 16, 0x70000000);
                if (focused) Ui.border(g, bx, y + 2, 120, 14, Ui.accent());
                Ui.draw(g, s + (focused && System.currentTimeMillis() / 500 % 2 == 0 ? "_" : ""), bx + 4, y + 5, 0xFFFFFFFF);
            }

            @Override
            public void click(ZykScreen screen, double mx, double my, int x, int y, int w) {
                screen.focus(label, get, set);
            }
        };
    }

    public static Opt header(String label) {
        return new Opt(label) {
            @Override
            public boolean searchable() {
                return false;
            }

            @Override
            public int height() {
                return 16;
            }

            @Override
            public void draw(DrawContext g, int x, int y, int w, double mx, double my) {
                int tw = Ui.width(label);
                g.fill(x, y + 4, x + tw + 12, y + 14, 0xA0000000);
                Ui.draw(g, label, x + 6, y + 5, Ui.accent());
                g.fill(x + tw + 16, y + 9, x + w, y + 10, Ui.alpha(Ui.accent(), 0.4F));
            }
        };
    }

    public static Opt info(String label) {
        return new Opt(label) {
            @Override
            public int height() {
                return 16;
            }

            @Override
            public void draw(DrawContext g, int x, int y, int w, double mx, double my) {
                Ui.card(g, x, y, w, 14, false);
                Ui.label(g, Ui.fit(label, w - 14), x + 8, y + 3, Ui.theme().dim());
            }
        };
    }

    /** Freier Block mit eigener Höhe, z.B. Galerie oder Auslosung. */
    public static Opt custom(String label, int height, Painter painter, Clicker clicker) {
        return new Opt(label) {
            @Override
            public int height() {
                return height;
            }

            @Override
            public void draw(DrawContext g, int x, int y, int w, double mx, double my) {
                painter.draw(g, x, y, w, mx, my);
            }

            @Override
            public void click(ZykScreen screen, double mx, double my, int x, int y, int w) {
                if (clicker != null) clicker.click(mx, my, x, y, w);
            }
        };
    }

    public interface Painter {
        void draw(DrawContext g, int x, int y, int w, double mx, double my);
    }

    public interface Clicker {
        void click(double mx, double my, int x, int y, int w);
    }

    static void addAll(List<Opt> list, Opt... opts) {
        for (Opt o : opts) list.add(o);
    }
}
