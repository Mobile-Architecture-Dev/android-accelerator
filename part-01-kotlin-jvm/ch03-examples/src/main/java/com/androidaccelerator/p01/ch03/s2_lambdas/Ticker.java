package com.androidaccelerator.p01.ch03.s2_lambdas;

import java.util.ArrayList;
import java.util.List;

/** Works like android.os.Handler here: it removes a callback only if it's the same object. */
public final class Ticker {
    private final List<Runnable> callbacks = new ArrayList<>();

    public void postEverySecond(Runnable callback) { callbacks.add(callback); }

    public void removeCallbacks(Runnable callback) { callbacks.removeIf(c -> c == callback); }

    public int size() { return callbacks.size(); }
}
