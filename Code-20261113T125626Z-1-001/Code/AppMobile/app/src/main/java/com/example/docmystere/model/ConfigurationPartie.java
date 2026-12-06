package com.example.docmystere.model;

/**
 * Interface ConfigurationPartie.
 * Implémentée par ModeJeu — garantit que chaque mode
 * peut valider sa configuration avant de démarrer.
 */
public interface ConfigurationPartie {
    boolean valider();
}
