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
 * Vista di registrazione con design Apple Style
 */
public class RegisterView {
    
    private final Stage primaryStage;
    private final LoginView loginView;
    private final MainController controller;
    
    // Componenti UI
    private TextField usernameField;
    private TextField emailField;
    private PasswordField passwordField;
    private PasswordField confirmPasswordField;
    private Button registerButton;
    private Button backButton;
    private Label messageLabel;
    private VBox registerForm;
    
    public RegisterView(Stage primaryStage, LoginView loginView) {
        this.primaryStage = primaryStage;
        this.loginView = loginView;
        this.controller = new MainController();
    }
    
    public Scene createScene() {
        // Container principale
        BorderPane root = new BorderPane();
        root.getStyleClass().add("root");
        
        // Header
        VBox header = createHeader();
        
        // Form di registrazione centrale
        registerForm = createRegisterForm();
        
        // Footer
        VBox footer = createFooter();
        
        // ScrollPane senza barre di scroll
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        
        // Contenitore interno con dimensioni ottimizzate per evitare scrolling
        VBox contentContainer = new VBox(15);
        contentContainer.setAlignment(Pos.CENTER);
        contentContainer.setPadding(new Insets(10));
        contentContainer.getChildren().add(registerForm);
        scrollPane.setContent(contentContainer);
        
        // Layout
        root.setTop(header);
        root.setCenter(scrollPane);
        root.setBottom(footer);
        
        // Animazioni
        setupAnimations();
        
        Scene scene = new Scene(root, 900, 800);
        return scene;
    }
    
    private VBox createHeader() {
        VBox header = new VBox(10);
        header.setAlignment(Pos.CENTER);
        header.setPadding(new Insets(25, 0, 15, 0));
        
        // Logo
        Text logo = new Text("🍎");
        logo.setStyle("-fx-font-size: 48px;");
        
        // Titolo
        Text title = new Text("Crea il tuo account");
        title.getStyleClass().add("title");
        
        // Sottotitolo
        Text subtitle = new Text("Unisciti alla rivoluzione bancaria digitale");
        subtitle.getStyleClass().add("subtitle");
        subtitle.setStyle("-fx-text-fill: #8E8E93;");
        
        header.getChildren().addAll(logo, title, subtitle);
        return header;
    }
    
    private VBox createRegisterForm() {
        VBox form = new VBox(15);
        form.setAlignment(Pos.CENTER);
        form.setMaxWidth(450);
        form.setPadding(new Insets(30));
        form.getStyleClass().add("card");
        
        // Titolo del form
        Text formTitle = new Text("Informazioni Account");
        formTitle.getStyleClass().add("subtitle");
        
        // Campo nome utente
        VBox usernameContainer = createFieldContainer("Nome utente", "Scegli un nome utente unico");
        usernameField = new TextField();
        usernameField.setPromptText("Es. mario.rossi");
        usernameField.getStyleClass().add("text-field");
        usernameField.setPrefHeight(45);
        usernameContainer.getChildren().add(usernameField);
        
        // Campo email
        VBox emailContainer = createFieldContainer("Email", "Inserisci un indirizzo email valido");
        emailField = new TextField();
        emailField.setPromptText("Es. mario.rossi@email.com");
        emailField.getStyleClass().add("text-field");
        emailField.setPrefHeight(45);
        emailContainer.getChildren().add(emailField);
        
        // Campo password
        VBox passwordContainer = createFieldContainer("Password", "Minimo 6 caratteri");
        passwordField = new PasswordField();
        passwordField.setPromptText("Crea una password sicura");
        passwordField.getStyleClass().add("password-field");
        passwordField.setPrefHeight(45);
        passwordContainer.getChildren().add(passwordField);
        
        // Campo conferma password
        VBox confirmPasswordContainer = createFieldContainer("Conferma Password", "Ripeti la password");
        confirmPasswordField = new PasswordField();
        confirmPasswordField.setPromptText("Conferma la password");
        confirmPasswordField.getStyleClass().add("password-field");
        confirmPasswordField.setPrefHeight(45);
        confirmPasswordContainer.getChildren().add(confirmPasswordField);
        
        // Bottoni
        HBox buttonContainer = new HBox(15);
        buttonContainer.setAlignment(Pos.CENTER);
        
        backButton = new Button("← Torna al Login");
        backButton.getStyleClass().addAll("button", "button-secondary");
        backButton.setPrefHeight(50);
        backButton.setOnAction(e -> goBackToLogin());
        
        registerButton = new Button("Crea Account");
        registerButton.getStyleClass().addAll("button", "button-success");
        registerButton.setPrefHeight(50);
        registerButton.setPrefWidth(200);
        registerButton.setOnAction(e -> handleRegister());
        
        buttonContainer.getChildren().addAll(backButton, registerButton);
        
        // Label per messaggi
        messageLabel = new Label();
        messageLabel.getStyleClass().add("body");
        messageLabel.setWrapText(true);
        messageLabel.setVisible(false);
        
        // Termini e condizioni
        VBox termsContainer = new VBox(10);
        termsContainer.setAlignment(Pos.CENTER);
        
        CheckBox termsCheckBox = new CheckBox();
        termsCheckBox.setSelected(true); // Per semplicità, preselezionato
        
        Text termsText = new Text("Accetto i termini e condizioni del servizio");
        termsText.getStyleClass().add("caption");
        
        HBox termsBox = new HBox(8);
        termsBox.setAlignment(Pos.CENTER);
        termsBox.getChildren().addAll(termsCheckBox, termsText);
        
        termsContainer.getChildren().add(termsBox);
        
        // Aggiungi componenti al form
        form.getChildren().addAll(
            formTitle,
            usernameContainer,
            emailContainer,
            passwordContainer,
            confirmPasswordContainer,
            termsContainer,
            buttonContainer,
            messageLabel
        );
        
        // Enter key per registrazione
        confirmPasswordField.setOnAction(e -> handleRegister());
        
        return form;
    }
    
    private VBox createFieldContainer(String labelText, String helpText) {
        VBox container = new VBox(5);
        
        Label label = new Label(labelText);
        label.getStyleClass().add("body");
        label.setStyle("-fx-font-weight: 600;");
        
        Text help = new Text(helpText);
        help.getStyleClass().add("caption");
        
        container.getChildren().addAll(label, help);
        return container;
    }
    
    private VBox createFooter() {
        VBox footer = new VBox(10);
        footer.setAlignment(Pos.CENTER);
        footer.setPadding(new Insets(20, 0, 30, 0));
        
        Text footerText = new Text("Registrandoti accetti i nostri termini di servizio e la privacy policy");
        footerText.getStyleClass().add("caption");
        footerText.setStyle("-fx-text-alignment: center;");
        
        footer.getChildren().add(footerText);
        return footer;
    }
    
    private void handleRegister() {
        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();
        
        // Validazione input
        if (username.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            showMessage("⚠️ Tutti i campi sono obbligatori", "warning");
            return;
        }
        
        if (username.length() < 3) {
            showMessage("⚠️ Il nome utente deve essere di almeno 3 caratteri", "warning");
            return;
        }
        
        if (!isValidEmail(email)) {
            showMessage("⚠️ Inserisci un indirizzo email valido", "warning");
            return;
        }
        
        if (password.length() < 6) {
            showMessage("⚠️ La password deve essere di almeno 6 caratteri", "warning");
            return;
        }
        
        if (!password.equals(confirmPassword)) {
            showMessage("⚠️ Le password non coincidono", "warning");
            return;
        }
        
        // Disabilita il bottone durante la registrazione
        registerButton.setDisable(true);
        registerButton.setText("Creazione account...");
        
        // Simula elaborazione
        new Thread(() -> {
            try {
                Thread.sleep(800);
                
                javafx.application.Platform.runLater(() -> {
                    boolean success = controller.register(username, password, email);
                    
                    if (success) {
                        showMessage("✅ Account creato con successo! Ora puoi effettuare il login.", "success");
                        
                        // Torna al login dopo 2 secondi
                        new Thread(() -> {
                            try {
                                Thread.sleep(2000);
                                javafx.application.Platform.runLater(this::goBackToLogin);
                            } catch (InterruptedException e) {
                                Thread.currentThread().interrupt();
                            }
                        }).start();
                        
                    } else {
                        showMessage("❌ Errore nella creazione dell'account. Nome utente o email potrebbero essere già in uso.", "error");
                        registerButton.setDisable(false);
                        registerButton.setText("Crea Account");
                    }
                });
                
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }).start();
    }
    
    private void goBackToLogin() {
        loginView.show();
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
    }
    
    private boolean isValidEmail(String email) {
        return email.matches("^[A-Za-z0-9+_.-]+@([A-Za-z0-9.-]+\\.[A-Za-z]{2,})$");
    }
    
    private void setupAnimations() {
        // Animazione di entrata per il form
        FadeTransition fadeIn = new FadeTransition(Duration.millis(600), registerForm);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
        fadeIn.play();
        
        // Animazione di slide
        registerForm.setTranslateX(-20);
        javafx.animation.TranslateTransition slideIn = new javafx.animation.TranslateTransition(Duration.millis(600), registerForm);
        slideIn.setFromX(-20);
        slideIn.setToX(0);
        slideIn.play();
    }
}
