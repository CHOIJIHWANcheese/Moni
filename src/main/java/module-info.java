module com.moni.app {
    requires java.desktop;
    requires java.net.http;
    requires java.prefs;
    requires javafx.controls;
    requires javafx.graphics;
    requires com.sun.jna;
    requires com.sun.jna.platform;

    exports com.moni.app to javafx.graphics;
}
