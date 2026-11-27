package com.offeria.service;

import com.offeria.entity.Payment;

/** Architecture de paiement prête à brancher. Aucun fournisseur réel n'est intégré : seule l'implémentation DÉMO existe. */
public interface PaymentProvider {
    String name();
    boolean isDemo();
    Payment charge(Payment payment);
}
