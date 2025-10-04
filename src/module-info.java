/**
 * 
 */
/**
 * 
 */
module com.bancaapple {
    requires java.base;
    // JavaFX modules
    requires javafx.controls;
    requires javafx.fxml;
    
    // Database
    requires java.sql;
    requires com.h2database;
    
    // JSON processing
    requires com.fasterxml.jackson.databind;
    requires com.fasterxml.jackson.core;
    requires com.fasterxml.jackson.annotation;
    
    // Password hashing
    requires bcrypt;
    requires bytes;
    
    // Desktop integration
    requires java.desktop;
    
    // Exports for JavaFX
    exports com.bancaapple to javafx.fxml;
    exports com.bancaapple.gui to javafx.fxml;
    exports com.bancaapple.controller to javafx.fxml;
}