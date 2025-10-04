package com.bancaapple.gui;

import com.bancaapple.controller.MainController;
import com.bancaapple.entity.ContoCorrente;
import javafx.animation.FadeTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.List;

/**
 * Dashboard principale del sistema bancario
 */
public class DashboardView {
    
    private final Stage primaryStage;
    private final MainController controller;
    
    // Componenti UI
    private VBox mainContent;
    private Label patrimonioLabel;
    private ListView<ContoCorrente> contiListView;
    private Button nuovoContoButton;
    private Button versamentoButton;
    private Button prelievoButton;
    private Button spesaCartaButton;
    private Label messageLabel;
    
    public DashboardView(Stage primaryStage, MainController controller) {
        this.primaryStage = primaryStage;
        this.controller = controller;
    }
    
    public Scene createScene() {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("root");
        
        // Navigation bar
        HBox navBar = createNavigationBar();
        
        // Content principale
        mainContent = createMainContent();
        
        // Layout
        root.setTop(navBar);
        root.setCenter(mainContent);
        
        // Carica dati iniziali
        refreshData();
        
        // Animazioni
        setupAnimations();
        
        Scene scene = new Scene(root, 1200, 800);
        return scene;
    }
    
    private HBox createNavigationBar() {
        HBox navBar = new HBox();
        navBar.getStyleClass().add("nav-bar");
        navBar.setPadding(new Insets(15, 30, 15, 30));
        navBar.setAlignment(Pos.CENTER_LEFT);
        navBar.setSpacing(30);
        
        // Logo e titolo
        HBox logoSection = new HBox(10);
        logoSection.setAlignment(Pos.CENTER_LEFT);
        
        Text logo = new Text("🍎");
        logo.setStyle("-fx-font-size: 24px;");
        
        Text title = new Text("Banca Apple");
        title.getStyleClass().add("subtitle");
        
        logoSection.getChildren().addAll(logo, title);
        
        // Spacer
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        // Sezione utente
        HBox userSection = new HBox(15);
        userSection.setAlignment(Pos.CENTER_RIGHT);
        
        Text welcomeText = new Text(controller.getWelcomeMessage());
        welcomeText.getStyleClass().add("body");
        
        Button profileButton = new Button("👤 Profilo");
        profileButton.getStyleClass().addAll("nav-button");
        profileButton.setOnAction(e -> showProfileDialog());
        
        Button logoutButton = new Button("🚪 Logout");
        logoutButton.getStyleClass().addAll("nav-button");
        logoutButton.setOnAction(e -> handleLogout());
        
        userSection.getChildren().addAll(welcomeText, profileButton, logoutButton);
        
        navBar.getChildren().addAll(logoSection, spacer, userSection);
        return navBar;
    }
    
    private VBox createMainContent() {
        VBox content = new VBox(30);
        content.setPadding(new Insets(30));
        content.setAlignment(Pos.TOP_CENTER);
        
        // Header con patrimonio totale
        VBox headerSection = createHeaderSection();
        
        // Sezione conti correnti
        VBox contiSection = createContiSection();
        
        // Sezione operazioni
        VBox operazioniSection = createOperazioniSection();
        
        // Message label
        messageLabel = new Label();
        messageLabel.getStyleClass().add("body");
        messageLabel.setWrapText(true);
        messageLabel.setVisible(false);
        
        content.getChildren().addAll(headerSection, contiSection, operazioniSection, messageLabel);
        return content;
    }
    
    private VBox createHeaderSection() {
        VBox header = new VBox(15);
        header.setAlignment(Pos.CENTER);
        header.getStyleClass().add("card");
        header.setPadding(new Insets(30));
        header.setMaxWidth(800);
        
        Text title = new Text("Il tuo Patrimonio");
        title.getStyleClass().add("subtitle");
        
        patrimonioLabel = new Label("€ 0,00");
        patrimonioLabel.getStyleClass().addAll("title", "currency");
        patrimonioLabel.setStyle("-fx-text-fill: #007AFF;");
        
        Text subtitle = new Text("Totale di tutti i tuoi conti correnti");
        subtitle.getStyleClass().add("body");
        subtitle.setStyle("-fx-text-fill: #8E8E93;");
        
        header.getChildren().addAll(title, patrimonioLabel, subtitle);
        return header;
    }
    
    private VBox createContiSection() {
        VBox section = new VBox(20);
        section.setAlignment(Pos.CENTER);
        section.setMaxWidth(800);
        
        // Header della sezione
        HBox sectionHeader = new HBox();
        sectionHeader.setAlignment(Pos.CENTER_LEFT);
        
        Text title = new Text("💳 I tuoi Conti Correnti");
        title.getStyleClass().add("subtitle");
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        nuovoContoButton = new Button("+ Nuovo Conto");
        nuovoContoButton.getStyleClass().addAll("button", "button-success");
        nuovoContoButton.setOnAction(e -> showNuovoContoDialog());
        
        sectionHeader.getChildren().addAll(title, spacer, nuovoContoButton);
        
        // Lista conti
        contiListView = new ListView<>();
        contiListView.getStyleClass().add("list-view");
        contiListView.setPrefHeight(250);
        contiListView.setCellFactory(listView -> new ContoListCell());
        
        VBox contiContainer = new VBox(15);
        contiContainer.getStyleClass().add("card");
        contiContainer.setPadding(new Insets(20));
        contiContainer.getChildren().addAll(sectionHeader, contiListView);
        
        section.getChildren().add(contiContainer);
        return section;
    }
    
    private VBox createOperazioniSection() {
        VBox section = new VBox(20);
        section.setAlignment(Pos.CENTER);
        section.setMaxWidth(800);
        
        Text title = new Text("💰 Operazioni Rapide");
        title.getStyleClass().add("subtitle");
        
        // Griglia bottoni operazioni
        GridPane operationsGrid = new GridPane();
        operationsGrid.setHgap(20);
        operationsGrid.setVgap(20);
        operationsGrid.setAlignment(Pos.CENTER);
        
        versamentoButton = createOperationButton("⬆️ Versamento", "Aggiungi denaro al conto", "#34C759");
        versamentoButton.setOnAction(e -> showVersamentoDialog());
        
        prelievoButton = createOperationButton("⬇️ Prelievo", "Preleva denaro dal conto", "#FF9500");
        prelievoButton.setOnAction(e -> showPrelievoDialog());
        
        spesaCartaButton = createOperationButton("💳 Spesa Carta", "Registra spesa con carta", "#AF52DE");
        spesaCartaButton.setOnAction(e -> showSpesaCartaDialog());
        
        Button bonificoButton = createOperationButton("💸 Bonifico", "Trasferisci denaro", "#007AFF");
        bonificoButton.setOnAction(e -> showBonificoDialog());
        
        operationsGrid.add(versamentoButton, 0, 0);
        operationsGrid.add(prelievoButton, 1, 0);
        operationsGrid.add(spesaCartaButton, 0, 1);
        operationsGrid.add(bonificoButton, 1, 1);
        
        VBox operationsContainer = new VBox(20);
        operationsContainer.getStyleClass().add("card");
        operationsContainer.setPadding(new Insets(30));
        operationsContainer.setAlignment(Pos.CENTER);
        operationsContainer.getChildren().addAll(title, operationsGrid);
        
        section.getChildren().add(operationsContainer);
        return section;
    }
    
    private Button createOperationButton(String title, String description, String color) {
        Button button = new Button();
        button.setPrefSize(180, 100);
        button.getStyleClass().add("button");
        button.setStyle("-fx-background-color: " + color + ";");
        
        VBox content = new VBox(5);
        content.setAlignment(Pos.CENTER);
        
        Text titleText = new Text(title);
        titleText.getStyleClass().add("body");
        titleText.setStyle("-fx-font-weight: bold; -fx-fill: white;");
        
        Text descText = new Text(description);
        descText.getStyleClass().add("caption");
        descText.setStyle("-fx-fill: white; -fx-text-alignment: center;");
        descText.setWrappingWidth(160);
        
        content.getChildren().addAll(titleText, descText);
        button.setGraphic(content);
        
        return button;
    }
    
    // === DIALOG METHODS ===
    
    private void showNuovoContoDialog() {
        Dialog<ContoCorrente.TipoConto> dialog = new Dialog<>();
        dialog.setTitle("Nuovo Conto Corrente");
        dialog.setHeaderText("Che tipo di conto vuoi aprire?");
        
        ButtonType standardType = new ButtonType("Conto Standard", ButtonBar.ButtonData.OK_DONE);
        ButtonType cartaType = new ButtonType("Conto con Carta", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelType = new ButtonType("Annulla", ButtonBar.ButtonData.CANCEL_CLOSE);
        
        dialog.getDialogPane().getButtonTypes().addAll(standardType, cartaType, cancelType);
        
        VBox content = new VBox(15);
        content.setPadding(new Insets(20));
        
        Text description = new Text("Scegli il tipo di conto corrente da aprire:");
        description.getStyleClass().add("body");
        
        VBox standardOption = new VBox(5);
        Text standardTitle = new Text("📊 Conto Standard");
        standardTitle.getStyleClass().add("body");
        standardTitle.setStyle("-fx-font-weight: bold;");
        Text standardDesc = new Text("Conto base per versamenti e prelievi");
        standardDesc.getStyleClass().add("caption");
        standardOption.getChildren().addAll(standardTitle, standardDesc);
        
        VBox cartaOption = new VBox(5);
        Text cartaTitle = new Text("💳 Conto con Carta");
        cartaTitle.getStyleClass().add("body");
        cartaTitle.setStyle("-fx-font-weight: bold;");
        Text cartaDesc = new Text("Conto con carta per pagamenti e limite mensile");
        cartaDesc.getStyleClass().add("caption");
        cartaOption.getChildren().addAll(cartaTitle, cartaDesc);
        
        content.getChildren().addAll(description, standardOption, cartaOption);
        dialog.getDialogPane().setContent(content);
        
        dialog.setResultConverter(buttonType -> {
            if (buttonType == standardType) {
                return ContoCorrente.TipoConto.STANDARD;
            } else if (buttonType == cartaType) {
                return ContoCorrente.TipoConto.CON_CARTA;
            }
            return null;
        });
        
        dialog.showAndWait().ifPresent(tipo -> {
            boolean success = controller.createConto(tipo);
            if (success) {
                showMessage("✅ Nuovo conto creato con successo!", "success");
                refreshData();
            } else {
                showMessage("❌ Errore nella creazione del conto", "error");
            }
        });
    }
    
    private void showVersamentoDialog() {
        if (controller.getContiCorrente().isEmpty()) {
            showMessage("⚠️ Devi avere almeno un conto per effettuare un versamento", "warning");
            return;
        }
        
        TransactionDialog dialog = new TransactionDialog("Versamento", "⬆️", controller.getContiCorrente());
        dialog.showAndWait().ifPresent(result -> {
            boolean success = controller.versamento(result.iban, result.importo);
            if (success) {
                showMessage("✅ Versamento completato con successo!", "success");
                refreshData();
            } else {
                showMessage("❌ Errore nel versamento", "error");
            }
        });
    }
    
    private void showPrelievoDialog() {
        if (controller.getContiCorrente().isEmpty()) {
            showMessage("⚠️ Devi avere almeno un conto per effettuare un prelievo", "warning");
            return;
        }
        
        TransactionDialog dialog = new TransactionDialog("Prelievo", "⬇️", controller.getContiCorrente());
        dialog.showAndWait().ifPresent(result -> {
            boolean success = controller.prelievo(result.iban, result.importo);
            if (success) {
                showMessage("✅ Prelievo completato con successo!", "success");
                refreshData();
            } else {
                showMessage("❌ Errore nel prelievo", "error");
            }
        });
    }
    
    private void showSpesaCartaDialog() {
        List<ContoCorrente> contiConCarta = controller.getContiCorrente().stream()
                .filter(c -> c.getTipoConto() == ContoCorrente.TipoConto.CON_CARTA)
                .toList();
        
        if (contiConCarta.isEmpty()) {
            showMessage("⚠️ Devi avere un conto con carta per registrare spese", "warning");
            return;
        }
        
        TransactionDialog dialog = new TransactionDialog("Spesa con Carta", "💳", contiConCarta);
        dialog.showAndWait().ifPresent(result -> {
            boolean success = controller.spesaCarta(result.iban, result.importo);
            if (success) {
                showMessage("✅ Spesa registrata con successo!", "success");
                refreshData();
            } else {
                showMessage("❌ Errore nella registrazione della spesa", "error");
            }
        });
    }
    
    private void showBonificoDialog() {
        showMessage("🚧 Funzionalità bonifico in arrivo prossimamente!", "info");
    }
    
    private void showProfileDialog() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Profilo Utente");
        alert.setHeaderText("Informazioni Account");
        
        VBox content = new VBox(10);
        content.setPadding(new Insets(20));
        
        if (controller.getCurrentPersona() != null) {
            Text personaInfo = new Text(controller.getCurrentPersona().toString());
            personaInfo.getStyleClass().add("body");
            content.getChildren().add(personaInfo);
        }
        
        alert.getDialogPane().setContent(content);
        alert.showAndWait();
    }
    
    private void handleLogout() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Conferma Logout");
        alert.setHeaderText("Sei sicuro di voler uscire?");
        alert.setContentText("Dovrai effettuare nuovamente il login.");
        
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
    
    // === UTILITY METHODS ===
    
    private void refreshData() {
        // Aggiorna patrimonio totale
        double patrimonio = controller.getPatrimonioTotale();
        patrimonioLabel.setText(controller.formatCurrency(patrimonio));
        
        // Aggiorna lista conti
        contiListView.getItems().clear();
        contiListView.getItems().addAll(controller.getContiCorrente());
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
        
        // Auto-hide dopo 4 secondi
        new Thread(() -> {
            try {
                Thread.sleep(4000);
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
    
    private void setupAnimations() {
        FadeTransition fadeIn = new FadeTransition(Duration.millis(1000), mainContent);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
        fadeIn.play();
    }
    
    // === INNER CLASSES ===
    
    private static class ContoListCell extends ListCell<ContoCorrente> {
        @Override
        protected void updateItem(ContoCorrente conto, boolean empty) {
            super.updateItem(conto, empty);
            
            if (empty || conto == null) {
                setText(null);
                setGraphic(null);
            } else {
                HBox container = new HBox(15);
                container.setAlignment(Pos.CENTER_LEFT);
                container.setPadding(new Insets(10));
                
                // Icona tipo conto
                Text icon = new Text(conto.getTipoConto() == ContoCorrente.TipoConto.CON_CARTA ? "💳" : "📊");
                icon.setStyle("-fx-font-size: 20px;");
                
                // Informazioni conto
                VBox info = new VBox(3);
                
                Text iban = new Text("IBAN: " + conto.getIban());
                iban.getStyleClass().add("body");
                iban.setStyle("-fx-font-weight: bold;");
                
                Text saldo = new Text("Saldo: " + String.format("€ %.2f", conto.getSaldo().doubleValue()));
                saldo.getStyleClass().addAll("body", "currency");
                saldo.setStyle("-fx-text-fill: #34C759;");
                
                Text tipo = new Text("Tipo: " + conto.getTipoConto());
                tipo.getStyleClass().add("caption");
                
                info.getChildren().addAll(iban, saldo, tipo);
                
                container.getChildren().addAll(icon, info);
                setGraphic(container);
                setText(null);
            }
        }
    }
    
    public static class TransactionResult {
        public final String iban;
        public final double importo;
        
        public TransactionResult(String iban, double importo) {
            this.iban = iban;
            this.importo = importo;
        }
    }
}
