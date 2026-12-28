package com.androidaccelerator.p01.ch01.zoo.legacy;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ReceiptPrinter {
    private final String currency;
    private final String footer;

    public ReceiptPrinter(String currency, Path footerFile) {
        this.currency = currency;
        try {
            this.footer = Files.readString(footerFile);   // read even when nothing gets printed
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public String print(Order order) {
        return order.id + ": " + OrderUtils.statusLabel(order.status) + "\n"
                + OrderUtils.formatPrice(order.totalMinor, currency) + "\n"
                + footer;
    }
}
