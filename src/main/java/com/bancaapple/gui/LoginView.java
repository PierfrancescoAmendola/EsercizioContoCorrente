package com.bancaapple.gui;

import com.bancaapple.controller.MainController;
import javafx.animation.FadeTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.util.Duration;

/**
 * Vista di login con design Apple Style
 */
public class LoginView {
    
    private final Stage primaryStage;
    private final MainController controller;
    
    // Componenti UI
    private TextField usernameField;
    private PasswordField passwordField;
    private Button loginButton;
    private Button registerButton;
    private Label messageLabel;
    private VBox loginForm;
    
    public LoginView(Stage primaryStage) {
        this.primaryStage = primaryStage;
        this.controller = new MainController();
    }
    
    public Scene createScene() {
        // Container principale
        BorderPane root = new BorderPane();
        root.getStyleClass().add("root");
        
        // Header con logo e titolo
        VBox header = createHeader();
        
        // Form di login centrale
        loginForm = createLoginForm();
        
        // Footer con informazioni
        VBox footer = createFooter();
        
        // ScrollPane senza barre di scroll
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        
        // Contenitore interno con dimensioni ottimizzate per evitare scrolling
        VBox contentContainer = new VBox(20);
        contentContainer.setAlignment(Pos.CENTER);
        contentContainer.setPadding(new Insets(10));
        contentContainer.getChildren().add(loginForm);
        scrollPane.setContent(contentContainer);
        
        // Layout
        root.setTop(header);
        root.setCenter(scrollPane);
        root.setBottom(footer);
        
        // Animazione di entrata
        setupAnimations();
        
        Scene scene = new Scene(root, 900, 700);
        return scene;
    }
    
    private VBox createHeader() {
        VBox header = new VBox(15);
        header.setAlignment(Pos.CENTER);
        header.setPadding(new Insets(30, 0, 15, 0));
        
        // Logo/Icona (emoji come placeholder)
        Text logo = new Text("🍎");
        logo.setStyle("-fx-font-size: 64px;");
        
        // Titolo principale
        Text title = new Text("Banca Apple");
        title.getStyleClass().addAll("title");
        
        // Sottotitolo
        Text subtitle = new Text("Il futuro del banking, oggi");
        subtitle.getStyleClass().addAll("subtitle");
        subtitle.setStyle("-fx-text-fill: #8E8E93;");
        
        header.getChildren().addAll(logo, title, subtitle);
        return header;
    }
    
    private VBox createLoginForm() {
        VBox form = new VBox(15);
        form.setAlignment(Pos.CENTER);
        form.setMaxWidth(400);
        form.setPadding(new Insets(30));
        form.getStyleClass().add("card");
        
        // Titolo del form
        Text formTitle = new Text("Accedi al tuo account");
        formTitle.getStyleClass().add("subtitle");
        
        // Campo username
        VBox usernameContainer = new VBox(8);
        Label usernameLabel = new Label("Nome utente");
        usernameLabel.getStyleClass().add("body");
        usernameField = new TextField();
        usernameField.setPromptText("Inserisci il tuo nome utente");
        usernameField.getStyleClass().add("text-field");
        usernameField.setPrefHeight(45);
        usernameContainer.getChildren().addAll(usernameLabel, usernameField);
        
        // Campo password
        VBox passwordContainer = new VBox(8);
        Label passwordLabel = new Label("Password");
        passwordLabel.getStyleClass().add("body");
        passwordField = new PasswordField();
        passwordField.setPromptText("Inserisci la tua password");
        passwordField.getStyleClass().add("password-field");
        passwordField.setPrefHeight(45);
        passwordContainer.getChildren().addAll(passwordLabel, passwordField);
        
        // Bottone di login
        loginButton = new Button("Accedi");
        loginButton.getStyleClass().add("button");
        loginButton.setPrefWidth(Double.MAX_VALUE);
        loginButton.setPrefHeight(50);
        loginButton.setOnAction(e -> handleLogin());
        
        // Link per registrazione
        HBox registerContainer = new HBox(5);
        registerContainer.setAlignment(Pos.CENTER);
        Text registerText = new Text("Non hai un account? ");
        registerText.getStyleClass().add("body");
        registerButton = new Button("Registrati");
        registerButton.getStyleClass().addAll("button", "button-secondary");
        registerButton.setOnAction(e -> showRegisterForm());
        registerContainer.getChildren().addAll(registerText, registerButton);
        
        // Label per messaggi
        messageLabel = new Label();
        messageLabel.getStyleClass().add("body");
        messageLabel.setWrapText(true);
        messageLabel.setVisible(false);
        
        // Aggiungi componenti al form
        form.getChildren().addAll(
            formTitle,
            usernameContainer,
            passwordContainer,
            loginButton,
            registerContainer,
            messageLabel
        );
        
        // Enter key per login
        passwordField.setOnAction(e -> handleLogin());
        
        return form;
    }
    
    private VBox createFooter() {
        VBox footer = new VBox(10);
        footer.setAlignment(Pos.CENTER);
        footer.setPadding(new Insets(20, 0, 40, 0));
        
        Text footerText = new Text("© 2024 Banca Apple. Tutti i diritti riservati.");
        footerText.getStyleClass().add("caption");
        
        Text versionText = new Text("Versione 1.0.0 - Sistema Sicuro e Affidabile");
        versionText.getStyleClass().add("caption");
        
        footer.getChildren().addAll(footerText, versionText);
        return footer;
    }
    
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();
        
        // Validazione input
        if (username.isEmpty() || password.isEmpty()) {
            showMessage("⚠️ Inserisci nome utente e password", "warning");
            return;
        }
        
        // Disabilita il bottone durante il login
        loginButton.setDisable(true);
        loginButton.setText("Accesso in corso...");
        
        // Simula un piccolo delay per UX migliore
        new Thread(() -> {
            try {
                Thread.sleep(500); // Simula elaborazione
                
                javafx.application.Platform.runLater(() -> {
                    boolean success = controller.login(username, password);
                    
                    if (success) {
                        showMessage("✅ Accesso effettuato con successo!", "success");
                        
                        // Transizione alla dashboard
                        transitionToDashboard();
                        
                    } else {
                        showMessage("❌ Nome utente o password non validi", "error");
                        loginButton.setDisable(false);
                        loginButton.setText("Accedi");
                    }
                });
                
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }).start();
    }
    
    private void showRegisterForm() {
        RegisterView registerView = new RegisterView(primaryStage, this);
        Scene registerScene = registerView.createScene();
        registerScene.getStylesheets().add(getClass().getResource("/css/apple-style.css").toExternalForm());
        
        primaryStage.setScene(registerScene);
    }
    
    private void transitionToDashboard() {
        // Controlla se il profilo è completo
        if (!controller.isProfileComplete()) {
            // Mostra form di completamento profilo
            ProfileSetupView profileSetup = new ProfileSetupView(primaryStage, controller);
            Scene profileScene = profileSetup.createScene();
            profileScene.getStylesheets().add(getClass().getResource("/css/apple-style.css").toExternalForm());
            primaryStage.setScene(profileScene);
        } else {
            // Vai direttamente alla dashboard
            DashboardView dashboard = new DashboardView(primaryStage, controller);
            Scene dashboardScene = dashboard.createScene();
            dashboardScene.getStylesheets().add(getClass().getResource("/css/apple-style.css").toExternalForm());
            primaryStage.setScene(dashboardScene);
        }
    }
    
    private void showMessage(String text, String type) {
        messageLabel.setText(text);
        messageLabel.setVisible(true);
        
        // Applica stile in base al tipo
        messageLabel.getStyleClass().removeAll("success", "error", "warning", "info");
        messageLabel.getStyleClass().add(type);
        
        // Animazione fade in
        FadeTransition fade = new FadeTransition(Duration.millis(300), messageLabel);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.play();
        
        // Auto-hide dopo 5 secondi per messaggi di successo
        if ("success".equals(type)) {
            new Thread(() -> {
                try {
                    Thread.sleep(2000);
                    javafx.application.Platform.runLater(() -> {
                        FadeTransition fadeOut = new FadeTransition(Duration.millis(300), messageLabel);
                        fadeOut.setFromValue(1);
                        fadeOut.setToValue(0);
                        fadeOut.setOnFinished(e -> messageLabel.setVisible(false));
                        fadeOut.play();
                    });
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }).start();
        }
    }
    
    private void setupAnimations() {
        // Animazione di entrata per il form
        FadeTransition fadeIn = new FadeTransition(Duration.millis(800), loginForm);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
        fadeIn.play();
        
        // Animazione di slide per il form
        loginForm.setTranslateY(30);
        javafx.animation.TranslateTransition slideIn = new javafx.animation.TranslateTransition(Duration.millis(800), loginForm);
        slideIn.setFromY(30);
        slideIn.setToY(0);
        slideIn.play();
    }
    
    // Metodo per tornare a questa vista (chiamato da RegisterView)
    public void show() {
        Scene scene = createScene();
        scene.getStylesheets().add(getClass().getResource("/css/apple-style.css").toExternalForm());
        primaryStage.setScene(scene);
    }
}
