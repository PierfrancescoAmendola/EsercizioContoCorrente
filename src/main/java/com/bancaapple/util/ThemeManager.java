package com.bancaapple.util;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.scene.Scene;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;

/**
 * Gestisce i temi dell'applicazione (chiaro/scuro)
 */
public class ThemeManager {
    
    private static ThemeManager instance;
    private static final String LIGHT_THEME_CSS = "/css/apple-style.css";
    private static final String DARK_THEME_CSS = "/css/apple-style-dark.css";
    
    private final BooleanProperty darkModeProperty = new SimpleBooleanProperty(false);
    
    private ThemeManager() {
        // Singleton
    }
    
    public static ThemeManager getInstance() {
        if (instance == null) {
            instance = new ThemeManager();
        }
        return instance;
    }
    
    /**
     * Applica il tema attualmente selezionato alla scena
     * @param scene La scena a cui applicare il tema
     */
    public void applyTheme(Scene scene) {
        if (scene == null) return;
        
        scene.getStylesheets().clear();
        
        if (darkModeProperty.get()) {
            scene.getStylesheets().add(getClass().getResource(DARK_THEME_CSS).toExternalForm());
        } else {
            scene.getStylesheets().add(getClass().getResource(LIGHT_THEME_CSS).toExternalForm());
        }
    }
    
    /**
     * Applica il tema attualmente selezionato al dialog
     * @param dialog Il dialog a cui applicare il tema
     */
    public void applyTheme(Dialog<?> dialog) {
        if (dialog == null) return;
        
        Scene scene = dialog.getDialogPane().getScene();
        applyTheme(scene);
    }
    
    /**
     * Attiva la modalità scura
     */
    public void enableDarkMode() {
        darkModeProperty.set(true);
    }
    
    /**
     * Disattiva la modalità scura
     */
    public void enableLightMode() {
        darkModeProperty.set(false);
    }
    
    /**
     * Inverte il tema corrente
     */
    public void toggleTheme() {
        darkModeProperty.set(!darkModeProperty.get());
    }
    
    /**
     * Controlla se la modalità scura è attiva
     * @return true se la modalità scura è attiva
     */
    public boolean isDarkMode() {
        return darkModeProperty.get();
    }
    
    /**
     * Property che indica se la modalità scura è attiva
     * @return BooleanProperty per dark mode
     */
    public BooleanProperty darkModeProperty() {
        return darkModeProperty;
    }
}