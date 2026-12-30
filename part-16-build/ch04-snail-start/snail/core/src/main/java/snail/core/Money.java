package snail.core;

public final class Money {
    private Money() {}

    public static String format(int cents) {
        return cents / 100 + "." + String.format("%02d", cents % 100);
    }
}
