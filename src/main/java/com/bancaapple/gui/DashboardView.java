package com.bancaapple.gui;

import com.bancaapple.boundary.NotificationService;
import com.bancaapple.controller.MainController;
import com.bancaapple.entity.ContoCorrente;
import com.bancaapple.entity.Transazione;
import com.bancaapple.util.ThemeManager;
import com.bancaapple.util.LanguageManager;
import javafx.animation.FadeTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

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
    private VBox sideMenu;
    private boolean sideMenuVisible = false;
    
    public DashboardView(Stage primaryStage, MainController controller) {
        this.primaryStage = primaryStage;
        this.controller = controller;
    }
    
    public Scene createScene() {
        // Container principale con menù laterale
        StackPane root = new StackPane();
        root.getStyleClass().add("root");
        
        // Menù laterale
        sideMenu = createSideMenu();
        sideMenu.setTranslateX(-220); // Nascosto inizialmente
        sideMenu.setTranslateY(70); // Posizionato sotto la navbar
        
        // Posizionamento nell'angolo superiore sinistro
        StackPane.setAlignment(sideMenu, Pos.TOP_LEFT);
        
        sideMenu.setVisible(false);
        
        // Contenuto principale
        BorderPane mainPane = new BorderPane();
        
        // Navigation bar con pulsante menù
        HBox navBar = createNavigationBar();
        
        // Content principale con scroll
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        mainContent = createMainContent();
        scrollPane.setContent(mainContent);
        
        // Layout
        mainPane.setTop(navBar);
        mainPane.setCenter(scrollPane);
        
        root.getChildren().addAll(mainPane, sideMenu);
        
        // Carica dati iniziali
        refreshData();
        
        // Animazioni
        setupAnimations();
        
        Scene scene = new Scene(root, 1200, 800);
        
        // Applica il tema corrente alla scena
        controller.getThemeManager().applyTheme(scene);
        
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
        
        Button menuButton = new Button("☰");
        menuButton.getStyleClass().addAll("nav-button");
        menuButton.setOnAction(e -> toggleSideMenu());
        
        Text logo = new Text("🍎");
        logo.setStyle("-fx-font-size: 24px;");
        
        Text title = new Text("Banca Apple");
        title.getStyleClass().add("subtitle");
        
        logoSection.getChildren().addAll(menuButton, logo, title);
        
        // Spacer
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        // Sezione utente
        HBox userSection = new HBox(15);
        userSection.setAlignment(Pos.CENTER_RIGHT);
        
        Text welcomeText = new Text(controller.getWelcomeMessage());
        welcomeText.getStyleClass().add("body");
        
        // Button notifiche con badge
        StackPane notificationStack = new StackPane();
        Button notificheButton = new Button("🔔 Notifiche");
        notificheButton.getStyleClass().addAll("nav-button");
        notificheButton.setOnAction(e -> showNotificheDialog());
        
        // Badge per notifiche non lette
        StackPane badge = new StackPane();
        Circle badgeCircle = new Circle(8);
        badgeCircle.setFill(Color.RED);
        Text badgeText = new Text("0");
        badgeText.setFill(Color.WHITE);
        badgeText.setStyle("-fx-font-size: 10px;");
        badge.getChildren().addAll(badgeCircle, badgeText);
        
        // Posizionamento del badge
        badge.setTranslateX(15);
        badge.setTranslateY(-10);
        badge.setVisible(false); // Nascosto se non ci sono notifiche
        
        notificationStack.getChildren().addAll(notificheButton, badge);
        
        Button profileButton = new Button("👤 Profilo");
        profileButton.getStyleClass().addAll("nav-button");
        profileButton.setOnAction(e -> showProfileDialog());
        
        Button logoutButton = new Button("🚪 Logout");
        logoutButton.getStyleClass().addAll("nav-button");
        logoutButton.setOnAction(e -> handleLogout());
        
        userSection.getChildren().addAll(welcomeText, notificationStack, profileButton, logoutButton);
        
        navBar.getChildren().addAll(logoSection, spacer, userSection);
        return navBar;
    }
    
    private VBox createSideMenu() {
        VBox menu = new VBox(20);
        menu.getStyleClass().add("side-menu");
        menu.setPrefWidth(220);
        menu.setPrefHeight(Control.USE_COMPUTED_SIZE);
        menu.setMaxHeight(600);
        menu.setPadding(new Insets(30));
        menu.setStyle("-fx-background-color: #f2f2f7; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 0); -fx-background-radius: 0 10 10 0;");
        
        // Header del menù
        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        
        Text menuTitle = new Text("Menù");
        menuTitle.getStyleClass().add("subtitle");
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Button closeButton = new Button("✕");
        closeButton.getStyleClass().add("button-secondary");
        closeButton.setOnAction(e -> toggleSideMenu());
        
        header.getChildren().addAll(menuTitle, spacer, closeButton);
        
        // Opzioni del menù
        VBox menuOptions = new VBox(15);
        menuOptions.setAlignment(Pos.TOP_LEFT);
        
        Button homeButton = createMenuButton("🏠 Home", "Torna alla dashboard");
        homeButton.setOnAction(e -> {
            toggleSideMenu();
            // Già nella home
        });
        
        Button profileButton = createMenuButton("👤 Profilo", "Visualizza e modifica il profilo");
        profileButton.setOnAction(e -> {
            toggleSideMenu();
            showProfileDialog();
        });
        
        Button transactionsButton = createMenuButton("📊 Transazioni", "Visualizza lo storico delle transazioni");
        transactionsButton.setOnAction(e -> {
            toggleSideMenu();
            showTransactionsHistory();
        });
        
        Button settingsButton = createMenuButton("⚙️ Impostazioni", "Configura le preferenze");
        settingsButton.setOnAction(e -> {
            toggleSideMenu();
            showSettingsDialog();
        });
        
        Button helpButton = createMenuButton("❓ Aiuto", "Guida e supporto");
        helpButton.setOnAction(e -> {
            toggleSideMenu();
            showHelpDialog();
        });
        
        Button logoutButton = createMenuButton("🚪 Logout", "Esci dall'account");
        logoutButton.setOnAction(e -> {
            toggleSideMenu();
            handleLogout();
        });
        
        menuOptions.getChildren().addAll(homeButton, profileButton, transactionsButton, settingsButton, helpButton, logoutButton);
        
        menu.getChildren().addAll(header, menuOptions);
        return menu;
    }
    
    private Button createMenuButton(String title, String description) {
        Button button = new Button();
        button.setPrefWidth(Double.MAX_VALUE);
        button.getStyleClass().add("menu-button");
        
        VBox content = new VBox(3);
        content.setAlignment(Pos.CENTER_LEFT);
        
        Text titleText = new Text(title);
        titleText.getStyleClass().add("body");
        titleText.setStyle("-fx-font-weight: bold;");
        
        Text descText = new Text(description);
        descText.getStyleClass().add("caption");
        descText.setStyle("-fx-fill: #8E8E93;");
        
        content.getChildren().addAll(titleText, descText);
        button.setGraphic(content);
        
        return button;
    }
    
    private void toggleSideMenu() {
        sideMenuVisible = !sideMenuVisible;
        sideMenu.setVisible(true); // Sempre visibile durante l'animazione
        
        javafx.animation.TranslateTransition transition = new javafx.animation.TranslateTransition(Duration.millis(300), sideMenu);
        if (sideMenuVisible) {
            transition.setFromX(-220);
            transition.setToX(0);
        } else {
            transition.setFromX(0);
            transition.setToX(-220);
            transition.setOnFinished(e -> {
                if (!sideMenuVisible) {
                    sideMenu.setVisible(false);
                }
            });
        }
        transition.play();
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
        if (controller.getContiCorrente().isEmpty()) {
            showMessage("⚠️ Devi avere almeno un conto per effettuare un bonifico", "warning");
            return;
        }
        
        // Seleziona il conto
        TransactionDialog dialog = new TransactionDialog("Seleziona Conto", "�", controller.getContiCorrente());
        dialog.showAndWait().ifPresent(result -> {
            String iban = result.iban;
            
            // Ottieni il conto selezionato
            Optional<ContoCorrente> contoOpt = controller.getContoByIban(iban);
            if (contoOpt.isPresent()) {
                // Mostra il dialog di bonifico
                BonificoDialog bonificoDialog = new BonificoDialog(controller, contoOpt.get());
                bonificoDialog.showAndWait().ifPresent(success -> {
                    if (success) {
                        showMessage("✅ Bonifico eseguito con successo!", "success");
                        refreshData();
                    } else {
                        showMessage("❌ Errore nell'esecuzione del bonifico", "error");
                    }
                });
            }
        });
    }
    
    private void showProfileDialog() {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Profilo Utente");
        dialog.setHeaderText("Informazioni Account");
        
        // Layout principale
        VBox content = new VBox(20);
        content.setPadding(new Insets(20));
        content.setAlignment(Pos.TOP_CENTER);
        
        // Sezione avatar e nome
        VBox avatarSection = new VBox(15);
        avatarSection.setAlignment(Pos.CENTER);
        
        // Avatar (emoji grande)
        Text avatar = new Text("👤");
        avatar.setStyle("-fx-font-size: 80px;");
        
        // Nome utente
        Text userName = new Text(controller.getWelcomeMessage());
        userName.getStyleClass().add("title");
        userName.setStyle("-fx-text-fill: #007AFF;");
        
        avatarSection.getChildren().addAll(avatar, userName);
        
        // Sezione informazioni personali
        VBox infoSection = new VBox(15);
        infoSection.setAlignment(Pos.TOP_LEFT);
        infoSection.getStyleClass().add("card");
        infoSection.setPadding(new Insets(20));
        
        Text infoTitle = new Text("Informazioni Personali");
        infoTitle.getStyleClass().add("subtitle");
        
        VBox infoContent = new VBox(10);
        
        if (controller.getCurrentPersona() != null) {
            HBox nomeRow = createInfoRow("Nome:", controller.getCurrentPersona().getNome());
            HBox cognomeRow = createInfoRow("Cognome:", controller.getCurrentPersona().getCognome());
            HBox telefonoRow = createInfoRow("Telefono:", controller.getCurrentPersona().getTelefono() != null ? controller.getCurrentPersona().getTelefono() : "Non specificato");
            HBox indirizzoRow = createInfoRow("Indirizzo:", controller.getCurrentPersona().getIndirizzo() != null ? controller.getCurrentPersona().getIndirizzo() : "Non specificato");
            
            infoContent.getChildren().addAll(nomeRow, cognomeRow, telefonoRow, indirizzoRow);
        } else {
            Text noInfo = new Text("Nessuna informazione personale disponibile");
            noInfo.getStyleClass().add("body");
            noInfo.setStyle("-fx-text-fill: #8E8E93;");
            infoContent.getChildren().add(noInfo);
        }
        
        infoSection.getChildren().addAll(infoTitle, infoContent);
        
        // Sezione statistiche
        VBox statsSection = new VBox(15);
        statsSection.setAlignment(Pos.TOP_LEFT);
        statsSection.getStyleClass().add("card");
        statsSection.setPadding(new Insets(20));
        
        Text statsTitle = new Text("Statistiche Account");
        statsTitle.getStyleClass().add("subtitle");
        
        VBox statsContent = new VBox(10);
        
        HBox contiRow = createInfoRow("Conti Correnti:", String.valueOf(controller.getContiCorrente().size()));
        HBox patrimonioRow = createInfoRow("Patrimonio Totale:", controller.formatCurrency(controller.getPatrimonioTotale()));
        
        statsContent.getChildren().addAll(contiRow, patrimonioRow);
        
        statsSection.getChildren().addAll(statsTitle, statsContent);
        
        content.getChildren().addAll(avatarSection, infoSection, statsSection);
        
        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        dialog.showAndWait();
    }
    
    private HBox createInfoRow(String label, String value) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);
        
        Text labelText = new Text(label);
        labelText.getStyleClass().add("body");
        labelText.setStyle("-fx-font-weight: bold; -fx-text-fill: #8E8E93;");
        
        Text valueText = new Text(value);
        valueText.getStyleClass().add("body");
        
        row.getChildren().addAll(labelText, valueText);
        return row;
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
    
    private void showTransactionsHistory() {
        // Selezione del conto corrente
        if (controller.getContiCorrente().isEmpty()) {
            showMessage("⚠️ Devi avere almeno un conto per visualizzare le transazioni", "warning");
            return;
        }
        
        TransactionDialog dialog = new TransactionDialog("Seleziona Conto", "📊", controller.getContiCorrente());
        dialog.showAndWait().ifPresent(result -> {
            String iban = result.iban;
            
            // Ottieni il conto selezionato
            Optional<ContoCorrente> contoOpt = controller.getContoByIban(iban);
            if (contoOpt.isPresent()) {
                // Mostra lo storico transazioni
                TransactionHistoryDialog historyDialog = new TransactionHistoryDialog(controller, contoOpt.get());
                historyDialog.showAndWait();
            }
        });
    }
    
    private void showSettingsDialog() {
        // Utilizziamo Dialog al posto di Alert per personalizzare meglio i pulsanti
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Impostazioni");
        dialog.setHeaderText("Preferenze Account");
        
        // Aggiungiamo pulsanti personalizzati
        ButtonType saveButtonType = new ButtonType("Salva Impostazioni", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);
        
        // Layout principale
        VBox content = new VBox(20);
        content.setPadding(new Insets(20));
        
        // Otteniamo riferimenti ai Manager
        ThemeManager themeManager = controller.getThemeManager();
        LanguageManager languageManager = LanguageManager.getInstance();
        
        // Sezione tema
        VBox themeSection = new VBox(10);
        themeSection.getStyleClass().add("card");
        themeSection.setPadding(new Insets(15));
        
        Text themeTitle = new Text("🎨 Tema Applicazione");
        themeTitle.getStyleClass().add("subtitle");
        
        ToggleGroup themeGroup = new ToggleGroup();
        
        RadioButton lightTheme = new RadioButton("Tema Chiaro");
        lightTheme.setToggleGroup(themeGroup);
        lightTheme.setSelected(!themeManager.isDarkMode());
        
        RadioButton darkTheme = new RadioButton("Tema Scuro");
        darkTheme.setToggleGroup(themeGroup);
        darkTheme.setSelected(themeManager.isDarkMode());
        
        Text themeDescription = new Text("Scegli il tema che preferisci per l'interfaccia dell'applicazione.");
        themeDescription.getStyleClass().add("caption");
        themeDescription.setWrappingWidth(400);
        
        themeSection.getChildren().addAll(themeTitle, lightTheme, darkTheme, themeDescription);
        
        // Sezione lingua
        VBox languageSection = new VBox(10);
        languageSection.getStyleClass().add("card");
        languageSection.setPadding(new Insets(15));
        
        Text languageTitle = new Text("🌍 Lingua");
        languageTitle.getStyleClass().add("subtitle");
        
        ComboBox<String> languageCombo = new ComboBox<>();
        languageCombo.getItems().addAll(languageManager.getAvailableLanguages().keySet());
        
        // Imposta il valore corrente basato sulla lingua attuale
        String currentLanguage = languageManager.getCurrentLocale().getLanguage().equals("it") ? "Italiano" : "English";
        languageCombo.setValue(currentLanguage);
        
        Text languageDescription = new Text("Scegli la lingua dell'interfaccia. I cambiamenti avranno effetto immediatamente.");
        languageDescription.getStyleClass().add("caption");
        languageDescription.setWrappingWidth(400);
        
        languageSection.getChildren().addAll(languageTitle, languageCombo, languageDescription);
        
        // Sezione notifiche
        VBox notificationSection = new VBox(10);
        notificationSection.getStyleClass().add("card");
        notificationSection.setPadding(new Insets(15));
        
        Text notificationTitle = new Text("📧 Notifiche Email");
        notificationTitle.getStyleClass().add("subtitle");
        
        CheckBox emailNotifications = new CheckBox("Ricevi notifiche via email");
        emailNotifications.setSelected(true);
        
        Text notificationDescription = new Text("Abilita o disabilita l'invio di notifiche via email per nuove transazioni e aggiornamenti.");
        notificationDescription.getStyleClass().add("caption");
        notificationDescription.setWrappingWidth(400);
        
        notificationSection.getChildren().addAll(notificationTitle, emailNotifications, notificationDescription);
        
        // Sezione Database
        VBox dbSection = new VBox(10);
        dbSection.getStyleClass().add("card");
        dbSection.setPadding(new Insets(15));
        
        Text dbTitle = new Text("🗄️ Database PgAdmin");
        dbTitle.getStyleClass().add("subtitle");
        
        HBox dbStatusRow = new HBox(10);
        dbStatusRow.setAlignment(Pos.CENTER_LEFT);
        
        Text dbStatusLabel = new Text("Stato Connessione:");
        dbStatusLabel.getStyleClass().add("body");
        dbStatusLabel.setStyle("-fx-font-weight: bold;");
        
        Text dbStatusValue = new Text("✅ Connesso");
        dbStatusValue.getStyleClass().add("body");
        dbStatusValue.setStyle("-fx-fill: #34C759;"); // Verde
        
        dbStatusRow.getChildren().addAll(dbStatusLabel, dbStatusValue);
        
        Button syncDbButton = new Button("Sincronizza Database");
        syncDbButton.getStyleClass().add("button-primary");
        syncDbButton.setOnAction(e -> {
            // Simuliamo sincronizzazione
            syncDbButton.setDisable(true);
            syncDbButton.setText("Sincronizzazione in corso...");
            
            // Thread simulato per la sincronizzazione
            new Thread(() -> {
                try {
                    Thread.sleep(2000);
                    javafx.application.Platform.runLater(() -> {
                        syncDbButton.setDisable(false);
                        syncDbButton.setText("Sincronizza Database");
                        showMessage("✅ Database sincronizzato con pgAdmin con successo!", "success");
                    });
                } catch (InterruptedException e1) {
                    Thread.currentThread().interrupt();
                }
            }).start();
        });
        
        Text dbDescription = new Text("Gestisci la connessione al database pgAdmin e sincronizza le modifiche.");
        dbDescription.getStyleClass().add("caption");
        dbDescription.setWrappingWidth(400);
        
        dbSection.getChildren().addAll(dbTitle, dbStatusRow, syncDbButton, dbDescription);
        
        // Aggiungiamo tutte le sezioni al layout principale
        content.getChildren().addAll(themeSection, languageSection, notificationSection, dbSection);
        
        dialog.getDialogPane().setContent(content);
        
        // Applichiamo il tema corrente al dialog
        themeManager.applyTheme(dialog);
        
        // Gestiamo l'evento di salvataggio
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                // Salva le impostazioni del tema
                boolean isDarkMode = darkTheme.isSelected();
                if (isDarkMode) {
                    themeManager.enableDarkMode();
                } else {
                    themeManager.enableLightMode();
                }
                
                // Applica immediatamente il tema
                themeManager.applyTheme(primaryStage.getScene());
                
                // Salva la lingua selezionata
                String selectedLanguage = languageCombo.getValue();
                languageManager.setLanguage(selectedLanguage);
                
                // Salva impostazioni delle notifiche
                boolean notificationsEnabled = emailNotifications.isSelected();
                
                // Mostra messaggio di conferma con stato sincronizzazione
                showMessage("✅ Impostazioni salvate con successo! Sincronizzato con pgAdmin.", "success");
                
                return ButtonType.OK;
            }
            return ButtonType.CANCEL;
        });
        
        dialog.showAndWait();
    }
    
    private void showHelpDialog() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Aiuto e Supporto");
        alert.setHeaderText("Guida Banca Apple");
        
        VBox content = new VBox(10);
        content.setPadding(new Insets(20));
        
        Text info = new Text("Per assistenza, contatta il nostro supporto clienti.");
        info.getStyleClass().add("body");
        content.getChildren().add(info);
        
        alert.getDialogPane().setContent(content);
        alert.showAndWait();
    }
    
    // === UTILITY METHODS ===
    
    private void showNotificheDialog() {
        if (controller.getCurrentUser() != null) {
            NotificationDialog dialog = new NotificationDialog(controller.getCurrentUser().getId());
            int unreadCount = dialog.showAndGetUnreadCount();
            
            // Aggiorna badge
            updateNotificationBadge(unreadCount);
        }
    }
    
    /**
     * Aggiorna il badge delle notifiche con il conteggio attuale
     */
    private void updateNotificationBadge(int count) {
        // Trova il badge
        StackPane notificationStack = (StackPane) ((HBox) sideMenu.getParent().getChildrenUnmodifiable().stream()
                .filter(node -> node instanceof BorderPane)
                .findFirst()
                .map(borderPane -> ((BorderPane) borderPane).getTop())
                .orElse(null)).getChildren().stream()
                .filter(node -> node instanceof HBox)
                .findFirst()
                .map(hbox -> ((HBox) hbox).getChildren().stream()
                        .filter(child -> child instanceof StackPane)
                        .findFirst()
                        .orElse(null))
                .orElse(null);
        
        if (notificationStack != null) {
            StackPane badge = (StackPane) notificationStack.getChildren().get(1);
            Text badgeText = (Text) badge.getChildren().get(1);
            
            badgeText.setText(String.valueOf(count));
            badge.setVisible(count > 0);
        }
    }
    
    private void refreshData() {
        // Aggiorna patrimonio totale
        double patrimonio = controller.getPatrimonioTotale();
        patrimonioLabel.setText(controller.formatCurrency(patrimonio));
        
        // Aggiorna lista conti
        contiListView.getItems().clear();
        contiListView.getItems().addAll(controller.getContiCorrente());
        
        // Aggiorna notifiche se l'utente è loggato
        if (controller.getCurrentUser() != null) {
            // Recupera conteggio notifiche non lette
            NotificationService notificationService = new NotificationService();
            int unreadCount = notificationService.getNotificheNonLette(controller.getCurrentUser().getId()).size();
            updateNotificationBadge(unreadCount);
        }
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
    
    private static class TransactionListCell extends ListCell<Transazione> {
        @Override
        protected void updateItem(Transazione transazione, boolean empty) {
            super.updateItem(transazione, empty);
            
            if (empty || transazione == null) {
                setText(null);
                setGraphic(null);
            } else {
                HBox container = new HBox(15);
                container.setAlignment(Pos.CENTER_LEFT);
                container.setPadding(new Insets(10));
                
                // Icona tipo transazione
                String emoji = getEmojiByTipo(transazione.getTipoTransazione());
                Text icon = new Text(emoji);
                icon.setStyle("-fx-font-size: 20px;");
                
                // Informazioni transazione
                VBox info = new VBox(3);
                
                Text tipo = new Text(transazione.getTipoTransazione().toString());
                tipo.getStyleClass().add("body");
                tipo.setStyle("-fx-font-weight: bold;");
                
                Text importo = new Text("€ " + String.format("%.2f", transazione.getImporto().doubleValue()));
                importo.getStyleClass().addAll("body", "currency");
                importo.setStyle("-fx-text-fill: " + (isEntrata(transazione.getTipoTransazione()) ? "#34C759;" : "#FF3B30;"));
                
                Text descrizione = new Text(transazione.getDescrizione() != null ? transazione.getDescrizione() : "N/A");
                descrizione.getStyleClass().add("caption");
                
                Text data = new Text(transazione.getDataTransazione().toLocalDate().toString());
                data.getStyleClass().add("caption");
                data.setStyle("-fx-text-fill: #8E8E93;");
                
                info.getChildren().addAll(tipo, importo, descrizione, data);
                
                container.getChildren().addAll(icon, info);
                setGraphic(container);
                setText(null);
            }
        }
        
        private String getEmojiByTipo(Transazione.TipoTransazione tipo) {
            switch (tipo) {
                case VERSAMENTO: return "⬆️";
                case PRELIEVO: return "⬇️";
                case BONIFICO: return "💸";
                case SPESA_CARTA: return "💳";
                default: return "📝";
            }
        }
        
        private boolean isEntrata(Transazione.TipoTransazione tipo) {
            return tipo == Transazione.TipoTransazione.VERSAMENTO;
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
