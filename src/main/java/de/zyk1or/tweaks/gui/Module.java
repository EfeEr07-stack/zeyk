package de.zyk1or.tweaks.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/** Ein Modul im Menü. enabled/flip sind null, wenn es nichts zum An-/Ausschalten gibt. */
public record Module(String id, String name, String description, String icon, String category,
                     BooleanSupplier enabled, Runnable flip, Consumer<List<Opt>> builder) {

    public List<Opt> options() {
        List<Opt> list = new ArrayList<>();
        builder.accept(list);
        return list;
    }
}
