module com.pvz {
    requires java.desktop;
    requires javafx.controls;
    requires javafx.graphics;

    exports com.pvz;
    exports com.pvz.config;
    exports com.pvz.core;
    exports com.pvz.model.plant;
    exports com.pvz.model.zombie;
    exports com.pvz.attack;
    exports com.pvz.factory;
    exports com.pvz.damage;
    exports com.pvz.observer;
    exports com.pvz.render;
    exports com.pvz.ui;
}
