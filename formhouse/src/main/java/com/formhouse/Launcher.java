package com.formhouse;

/**
 * Fat-jar / .exe entry point. Routing through a plain main() avoids
 * "JavaFX runtime components are missing". IntelliJ and javafx:run use App.
 */
public final class Launcher {
    private Launcher() {}

    public static void main(String[] args) {
        App.main(args);
    }
}
