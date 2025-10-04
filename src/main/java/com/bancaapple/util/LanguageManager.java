package com.bancaapple.util;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;

/**
 * Gestisce le traduzioni e l'internazionalizzazione dell'applicazione
 */
public class LanguageManager {
    
    private static LanguageManager instance;
    private ResourceBundle bundle;
    private Locale currentLocale;
    
    private static final String BUNDLE_BASE_NAME = "i18n/messages";
    private static final Locale LOCALE_IT = new Locale("it", "IT");
    private static final Locale LOCALE_EN = new Locale("en", "US");
    private static final Locale DEFAULT_LOCALE = LOCALE_IT;
    
    private Map<String, Locale> availableLanguages;
    
    private LanguageManager() {
        initializeLanguages();
        setLocale(DEFAULT_LOCALE);
    }
    
    private void initializeLanguages() {
        availableLanguages = new HashMap<>();
        availableLanguages.put("Italiano", LOCALE_IT);
        availableLanguages.put("English", LOCALE_EN);
    }
    
    public static LanguageManager getInstance() {
        if (instance == null) {
            instance = new LanguageManager();
        }
        return instance;
    }
    
    /**
     * Imposta la lingua corrente
     * @param locale la locale da impostare
     */
    public void setLocale(Locale locale) {
        currentLocale = locale;
        try {
            bundle = ResourceBundle.getBundle(BUNDLE_BASE_NAME, locale);
        } catch (Exception e) {
            System.err.println("Errore nel caricamento del bundle di lingua: " + e.getMessage());
            e.printStackTrace();
            
            // Fallback al default
            bundle = ResourceBundle.getBundle(BUNDLE_BASE_NAME, DEFAULT_LOCALE);
        }
    }
    
    /**
     * Imposta la lingua corrente tramite codice lingua
     * @param languageName il nome della lingua da impostare
     */
    public void setLanguage(String languageName) {
        Locale locale = availableLanguages.get(languageName);
        if (locale != null) {
            setLocale(locale);
        }
    }
    
    /**
     * Ottiene la traduzione di una chiave
     * @param key la chiave da tradurre
     * @return il testo tradotto o la chiave stessa se non trovata
     */
    public String getString(String key) {
        try {
            return bundle.getString(key);
        } catch (Exception e) {
            // Se non troviamo la traduzione, ritorniamo la chiave stessa
            return key;
        }
    }
    
    /**
     * Ottiene la locale corrente
     * @return la locale corrente
     */
    public Locale getCurrentLocale() {
        return currentLocale;
    }
    
    /**
     * Ottiene le lingue disponibili
     * @return mappa delle lingue disponibili (nome, locale)
     */
    public Map<String, Locale> getAvailableLanguages() {
        return availableLanguages;
    }
}