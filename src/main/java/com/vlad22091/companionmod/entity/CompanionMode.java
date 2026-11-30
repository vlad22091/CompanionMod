package com.vlad22091.companionmod.entity;

public enum CompanionMode {
    FOLLOW,
    STAY;

    public static CompanionMode byName(String name) {
        try {
            return valueOf(name);
        } catch (IllegalArgumentException e) {
            return STAY;
        }
    }
}