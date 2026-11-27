package com.offeria.service;

import com.offeria.entity.Payment;
import com.offeria.enums.PaymentStatus;
import org.springframework.stereotype.Component;

/** Simulation explicite : aucun argent n'est débité, le paiement est marqué « démo ». */
@Component
public class DemoPaymentProvider implements PaymentProvider {
    @Override public String name() { return "DEMO"; }
    @Override public boolean isDemo() { return true; }
    @Override public Payment charge(Payment p) {
        p.setProvider(name());
        p.setDemo(true);
        p.setStatus(PaymentStatus.DEMO);
        return p;
    }
}
