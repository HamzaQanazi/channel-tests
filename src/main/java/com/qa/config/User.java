package com.qa.config;

/** The test account. Values come from ConfigReader (env vars or config.properties), never from code. */
public enum User {
    A("userA");

    private final String prefix;

    User(String prefix) {
        this.prefix = prefix;
    }

    public String email() {
        return ConfigReader.get(prefix + ".email");
    }

    public String password() {
        return ConfigReader.get(prefix + ".password");
    }

    /** Name shown in the Rainbow UI. */
    public String displayName() {
        return ConfigReader.get(prefix + ".displayName");
    }

    @Override
    public String toString() {
        return "User " + name();
    }
}
