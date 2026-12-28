package com.androidaccelerator.p01.ch01.zoo.legacy;

public final class Order {
    public final String id;
    public final String email;
    public final int status;
    public final long totalMinor;

    public Order(String id, String email, int status, long totalMinor) {
        this.id = id;
        this.email = email;
        this.status = status;
        this.totalMinor = totalMinor;
    }
}
