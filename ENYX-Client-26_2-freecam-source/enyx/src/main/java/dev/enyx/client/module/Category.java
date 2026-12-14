package dev.enyx.client.module;

public enum Category {
    COMBAT("Combat"), MOVEMENT("Movement"), PLAYER("Player"), RENDER("Render"), CLIENT("Client");

    public final String title;

    Category(String title) { this.title = title; }
}
