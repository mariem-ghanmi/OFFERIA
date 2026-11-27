package com.offeria.service;

import org.springframework.stereotype.Component;

/** Aucun fournisseur SMS configuré : OFFERIA ne prétend jamais envoyer de SMS. */
@Component
public class NoopSmsGateway implements SmsGateway {
    @Override public boolean configured() { return false; }
    @Override public void send(String phoneE164, String message) {
        throw new UnsupportedOperationException("SMS non configuré");
    }
}
