package snail.app;

import snail.checkout.Checkout;
import snail.profile.Profile;

public final class App {
    public static void main(String[] args) {
        System.out.println(new Profile().name() + " pays " + new Checkout().receipt(1000));
    }
}
