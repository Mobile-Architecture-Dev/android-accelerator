package snail.profile;

import snail.network.Api;

public final class Profile {
    public String name() {
        return new Api().user();
    }
}
