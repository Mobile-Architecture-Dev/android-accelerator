package com.androidaccelerator.p01.ch03.s6_interop;

import java.io.IOException;
import kotlin.Unit;

public final class JavaCaller {
    public static void withoutAnnotations() {
        PlainLoader loader = PlainLoader.Companion.create();
        int size = loader.getMaxSizeMb();
        loader.load("https://x.test/a.png", 0, 0, path -> {
            System.out.println(path + " " + size);
            return Unit.INSTANCE;
        });
    }

    public static void withAnnotations() {
        ImageLoader loader = ImageLoader.create();
        int size = loader.maxSizeMb;
        loader.load("https://x.test/a.png", path -> System.out.println(path + " " + size));
        try {
            loader.clearCache();
        } catch (IOException e) {               // compiles only because of @Throws
            System.out.println(Strings.capitalize("cache not cleared"));
        }
    }
}
