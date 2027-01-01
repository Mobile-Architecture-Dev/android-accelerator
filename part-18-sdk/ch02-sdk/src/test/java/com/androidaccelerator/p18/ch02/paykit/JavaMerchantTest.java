package com.androidaccelerator.p18.ch02.paykit;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** If this file doesn't compile any more, we've forgotten the customers who write Java. */
class JavaMerchantTest {
    @Test
    void aPaymentInJava() {
        PayConfig config = new PayConfig.Builder("m-1").setEnvironment(Environment.PRODUCTION).build();
        List<String> receipts = new ArrayList<>();
        new PayKit(config, Runnable::run).pay(new PayRequest("order-7", 1999, "EUR"), result -> {
            if (result instanceof PayResult.Paid paid) receipts.add(paid.getReceiptId());
        });
        assertEquals(List.of("sandbox-order-7"), receipts);
    }
}
