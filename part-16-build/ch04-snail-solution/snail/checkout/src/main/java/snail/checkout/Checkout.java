package snail.checkout;

import snail.core.Money;

public final class Checkout {
    public String receipt(int cents) {
        int tax = cents / 5;
        return Money.format(cents + tax) + " (tax " + Money.format(tax) + ")";
    }
}
