package com.mercatoApi.config;

import java.util.Objects;

import com.google.cloud.firestore.Firestore;

/**
 * Holds a singleton Firestore instance so DAOs can share the same connection.
 */
public final class FirestoreProvider {

    private static volatile Firestore instance;

    private FirestoreProvider() {
        // utility
    }

    public static void initialize(Firestore firestore) {
        instance = Objects.requireNonNull(firestore, "firestore");
    }

    public static Firestore get() {
        Firestore current = instance;
        if (current == null) {
            throw new IllegalStateException("Firestore ainda não foi inicializado");
        }
        return current;
    }
}
