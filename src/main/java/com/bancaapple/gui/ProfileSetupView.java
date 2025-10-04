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
 * Vista per il completamento del profilo utente
 */
public class ProfileSetupView {
    
    private final Stage primaryStage;
    private final MainController controller;
    
    // Componenti UI
    private TextField nomeField;
    private TextField cognomeField;
    private TextField codiceFiscaleField;
    private TextField capField;
    private TextField indirizzoField;
    private TextField telefonoField;
    private Button completeButton;
    private Button logoutButton;
    private Label messageLabel;
    private VBox profileForm;
    private ProgressBar progressBar;
    
    public ProfileSetupView(Stage primaryStage, MainController controller) {
        this.primaryStage = primaryStage;
        this.controller = controller;
    }
    
    public Scene createScene() {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("root");
        
        // Header
        VBox header = createHeader();
        
        // Form centrale
        profileForm = createProfileForm();
        
        // Footer
        VBox footer = createFooter();
        
        // ScrollPane per permettere lo scroll verticale
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        
        // Contenitore interno per il contenuto scrollabile
        VBox contentContainer = new VBox(20);
        contentContainer.setAlignment(Pos.CENTER);
        contentContainer.setPadding(new Insets(20));
        contentContainer.getChildren().add(profileForm);
        scrollPane.setContent(contentContainer);
        
        // Layout
        root.setTop(header);
        root.setCenter(scrollPane);
        root.setBottom(footer);
        
        // Animazioni
        setupAnimations();
        
        Scene scene = new Scene(root, 950, 850);
        return scene;
    }
    
    private VBox createHeader() {
        VBox header = new VBox(20);
        header.setAlignment(Pos.CENTER);
        header.setPadding(new Insets(40, 0, 20, 0));
        
        // Logo e benvenuto
        Text logo = new Text("🍎");
        logo.setStyle("-fx-font-size: 48px;");
        
        Text welcomeText = new Text(controller.getWelcomeMessage());
        welcomeText.getStyleClass().add("title");
        
        Text subtitle = new Text("Completa il tuo profilo per iniziare");
        subtitle.getStyleClass().add("subtitle");
        subtitle.setStyle("-fx-text-fill: #8E8E93;");
        
        // Progress bar
        progressBar = new ProgressBar(0.5);
        progressBar.setPrefWidth(300);
        progressBar.getStyleClass().add("progress-bar");
        
        Text progressText = new Text("Passo 2 di 3: Informazioni Personali");
        progressText.getStyleClass().add("body");
        
        header.getChildren().addAll(logo, welcomeText, subtitle, progressBar, progressText);
        return header;
    }
    
    private VBox createProfileForm() {
        VBox form = new VBox(25);
        form.setAlignment(Pos.CENTER);
        form.setMaxWidth(500);
        form.setPadding(new Insets(40));
        form.getStyleClass().add("card");
        
        // Titolo del form
        Text formTitle = new Text("Dati Personali");
        formTitle.getStyleClass().add("subtitle");
        
        Text description = new Text("Inserisci i tuoi dati per completare l'apertura del conto");
        description.getStyleClass().add("body");
        description.setStyle("-fx-text-fill: #8E8E93;");
        
        // Griglia per i campi
        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(20);
        grid.setAlignment(Pos.CENTER);
        
        // Prima riga: Nome e Cognome
        VBox nomeContainer = createFieldContainer("Nome *", "Il tuo nome");
        nomeField = new TextField();
        nomeField.setPromptText("Es. Mario");
        nomeField.getStyleClass().add("text-field");
        nomeField.setPrefHeight(45);
        nomeContainer.getChildren().add(nomeField);
        
        VBox cognomeContainer = createFieldContainer("Cognome *", "Il tuo cognome");
        cognomeField = new TextField();
        cognomeField.setPromptText("Es. Rossi");
        cognomeField.getStyleClass().add("text-field");
        cognomeField.setPrefHeight(45);
        cognomeContainer.getChildren().add(cognomeField);
        
        grid.add(nomeContainer, 0, 0);
        grid.add(cognomeContainer, 1, 0);
        
        // Seconda riga: Codice Fiscale
        VBox cfContainer = createFieldContainer("Codice Fiscale *", "16 caratteri alfanumerici");
        codiceFiscaleField = new TextField();
        codiceFiscaleField.setPromptText("Es. RSSMRA80A01H501Z");
        codiceFiscaleField.getStyleClass().add("text-field");
        codiceFiscaleField.setPrefHeight(45);
        codiceFiscaleField.textProperty().addListener((obs, oldText, newText) -> {
            if (newText.length() > 16) {
                codiceFiscaleField.setText(oldText);
            } else {
                codiceFiscaleField.setText(newText.toUpperCase());
            }
        });
        cfContainer.getChildren().add(codiceFiscaleField);
        
        grid.add(cfContainer, 0, 1);
        GridPane.setColumnSpan(cfContainer, 2);
        
        // Terza riga: CAP
        VBox capContainer = createFieldContainer("CAP *", "Codice Avviamento Postale");
        capField = new TextField();
        capField.setPromptText("Es. 00100");
        capField.getStyleClass().add("text-field");
        capField.setPrefHeight(45);
        capField.textProperty().addListener((obs, oldText, newText) -> {
            if (!newText.matches("\\d*") || newText.length() > 5) {
                capField.setText(oldText);
            }
        });
        capContainer.getChildren().add(capField);
        
        grid.add(capContainer, 0, 2);
        
        // Quarta riga: Indirizzo (opzionale)
        VBox indirizzoContainer = createFieldContainer("Indirizzo", "Via, numero civico, città (opzionale)");
        indirizzoField = new TextField();
        indirizzoField.setPromptText("Es. Via Roma 123, Roma");
        indirizzoField.getStyleClass().add("text-field");
        indirizzoField.setPrefHeight(45);
        indirizzoContainer.getChildren().add(indirizzoField);
        
        grid.add(indirizzoContainer, 0, 3);
        GridPane.setColumnSpan(indirizzoContainer, 2);
        
        // Quinta riga: Telefono (opzionale)
        VBox telefonoContainer = createFieldContainer("Telefono", "Numero di telefono (opzionale)");
        telefonoField = new TextField();
        telefonoField.setPromptText("Es. +39 333 1234567");
        telefonoField.getStyleClass().add("text-field");
        telefonoField.setPrefHeight(45);
        telefonoContainer.getChildren().add(telefonoField);
        
        grid.add(telefonoContainer, 1, 2);
        
        // Bottoni
        HBox buttonContainer = new HBox(15);
        buttonContainer.setAlignment(Pos.CENTER);
        
        logoutButton = new Button("← Logout");
        logoutButton.getStyleClass().addAll("button", "button-secondary");
        logoutButton.setPrefHeight(50);
        logoutButton.setOnAction(e -> handleLogout());
        
        completeButton = new Button("Completa Profilo →");
        completeButton.getStyleClass().addAll("button", "button-success");
        completeButton.setPrefHeight(50);
        completeButton.setPrefWidth(200);
        completeButton.setOnAction(e -> handleCompleteProfile());
        
        buttonContainer.getChildren().addAll(logoutButton, completeButton);
        
        // Label per messaggi
        messageLabel = new Label();
        messageLabel.getStyleClass().add("body");
        messageLabel.setWrapText(true);
        messageLabel.setVisible(false);
        
        // Nota sui campi obbligatori
        Text requiredNote = new Text("* Campi obbligatori");
        requiredNote.getStyleClass().add("caption");
        requiredNote.setStyle("-fx-text-fill: #FF3B30;");
        
        form.getChildren().addAll(
            formTitle,
            description,
            grid,
            requiredNote,
            buttonContainer,
            messageLabel
        );
        
        return form;
    }
    
    private VBox createFieldContainer(String labelText, String helpText) {
        VBox container = new VBox(5);
        container.setPrefWidth(230);
        
        Label label = new Label(labelText);
        label.getStyleClass().add("body");
        label.setStyle("-fx-font-weight: 600;");
        
        Text help = new Text(helpText);
        help.getStyleClass().add("caption");
        help.setWrappingWidth(220);
        
        container.getChildren().addAll(label, help);
        return container;
    }
    
    private VBox createFooter() {
        VBox footer = new VBox(10);
        footer.setAlignment(Pos.CENTER);
        footer.setPadding(new Insets(20, 0, 30, 0));
        
        Text footerText = new Text("I tuoi dati sono protetti e utilizzati solo per i servizi bancari");
        footerText.getStyleClass().add("caption");
        
        footer.getChildren().add(footerText);
        return footer;
    }
    
    private void handleCompleteProfile() {
        String nome = nomeField.getText().trim();
        String cognome = cognomeField.getText().trim();
        String codiceFiscale = codiceFiscaleField.getText().trim();
        String cap = capField.getText().trim();
        String indirizzo = indirizzoField.getText().trim();
        String telefono = telefonoField.getText().trim();
        
        // Validazione campi obbligatori
        if (nome.isEmpty() || cognome.isEmpty() || codiceFiscale.isEmpty() || cap.isEmpty()) {
            showMessage("⚠️ Completa tutti i campi obbligatori", "warning");
            return;
        }
        
        // Validazione codice fiscale
        if (codiceFiscale.length() != 16) {
            showMessage("⚠️ Il codice fiscale deve essere di 16 caratteri", "warning");
            return;
        }
        
        // Validazione CAP
        if (cap.length() != 5) {
            showMessage("⚠️ Il CAP deve essere di 5 cifre", "warning");
            return;
        }
        
        // Disabilita il bottone
        completeButton.setDisable(true);
        completeButton.setText("Completamento in corso...");
        
        // Simula elaborazione
        new Thread(() -> {
            try {
                Thread.sleep(1000);
                
                javafx.application.Platform.runLater(() -> {
                    boolean success = controller.completaProfile(nome, cognome, codiceFiscale, 
                            cap, indirizzo.isEmpty() ? null : indirizzo, 
                            telefono.isEmpty() ? null : telefono);
                    
                    if (success) {
                        showMessage("✅ Profilo completato con successo!", "success");
                        
                        // Aggiorna progress bar
                        progressBar.setProgress(1.0);
                        
                        // Vai alla dashboard
                        new Thread(() -> {
                            try {
                                Thread.sleep(1500);
                                javafx.application.Platform.runLater(this::goToDashboard);
                            } catch (InterruptedException e) {
                                Thread.currentThread().interrupt();
                            }
                        }).start();
                        
                    } else {
                        showMessage("❌ Errore nel completamento del profilo. Il codice fiscale potrebbe essere già registrato.", "error");
                        completeButton.setDisable(false);
                        completeButton.setText("Completa Profilo →");
                    }
                });
                
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }).start();
    }
    
    private void handleLogout() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Conferma Logout");
        alert.setHeaderText("Sei sicuro di voler uscire?");
        alert.setContentText("Dovrai effettuare nuovamente il login e completare il profilo.");
        
        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                controller.logout();
                LoginView loginView = new LoginView(primaryStage);
                Scene loginScene = loginView.createScene();
                loginScene.getStylesheets().add(getClass().getResource("/css/apple-style.css").toExternalForm());
                primaryStage.setScene(loginScene);
            }
        });
    }
    
    private void goToDashboard() {
        DashboardView dashboard = new DashboardView(primaryStage, controller);
        Scene dashboardScene = dashboard.createScene();
        dashboardScene.getStylesheets().add(getClass().getResource("/css/apple-style.css").toExternalForm());
        primaryStage.setScene(dashboardScene);
    }
    
    private void showMessage(String text, String type) {
        messageLabel.setText(text);
        messageLabel.setVisible(true);
        
        messageLabel.getStyleClass().removeAll("success", "error", "warning", "info");
        messageLabel.getStyleClass().add(type);
        
        FadeTransition fade = new FadeTransition(Duration.millis(300), messageLabel);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.play();
    }
    
    private void setupAnimations() {
        FadeTransition fadeIn = new FadeTransition(Duration.millis(800), profileForm);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
        fadeIn.play();
        
        profileForm.setTranslateY(20);
        javafx.animation.TranslateTransition slideIn = new javafx.animation.TranslateTransition(Duration.millis(800), profileForm);
        slideIn.setFromY(20);
        slideIn.setToY(0);
        slideIn.play();
    }
}
