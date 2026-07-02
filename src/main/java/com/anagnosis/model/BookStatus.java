package com.anagnosis.model;

public enum BookStatus {
    A_LIRE("À lire"),
    EN_COURS("En cours"),
    LU("Lu");

    private final String label;

    BookStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}
