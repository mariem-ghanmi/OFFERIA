package com.offeria.service;

/** Passerelle SMS abstraite. Aucun fournisseur n'est fourni : voir NoopSmsGateway. */
public interface SmsGateway {
    boolean configured();
    void send(String phoneE164, String message);
}
