package com.bancaapple.gui;

import com.bancaapple.boundary.NotificationService;
import com.bancaapple.entity.Notifica;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Dialog per la gestione delle notifiche dell'utente
 */
public class NotificationDialog extends Dialog<Void> {
    
    private final NotificationService notificationService;
    private final Long userId;
    private final ListView<Notifica> notificheListView;
    private final Button segnaLettaButton;
    private final Button segnaTutteLetteButton;
    private final Button elimenaNotificaButton;
    
    public NotificationDialog(Long userId) {
        this.userId = userId;
        this.notificationService = new NotificationService();
        
        // Configurazione base del dialog
        setTitle("Notifiche");
        setHeaderText("Gestisci le tue notifiche");
        
        // Inizializzazione dei controlli
        notificheListView = new ListView<>();
        segnaLettaButton = new Button("Segna come letta");
        segnaTutteLetteButton = new Button("Segna tutte come lette");
        elimenaNotificaButton = new Button("Elimina notifica");
        
        // Setup del contenuto
        DialogPane dialogPane = getDialogPane();
        dialogPane.setPrefWidth(600);
        dialogPane.setPrefHeight(500);
        
        // Configurazione della ListView
        setupListView();
        
        // Caricamento delle notifiche
        caricaNotifiche();
        
        // Setup dei pulsanti
        setupButtons();
        
        // Layout
        VBox root = new VBox(10);
        root.setPadding(new Insets(10));
        root.getChildren().addAll(createHeader(), notificheListView, createButtonBar());
        
        dialogPane.setContent(root);
        
        // Aggiunta dei pulsanti di chiusura
        ButtonType chiudiButtonType = new ButtonType("Chiudi", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialogPane.getButtonTypes().add(chiudiButtonType);
        
        // Imposta la modalità
        initModality(Modality.APPLICATION_MODAL);
    }
    
    private void setupListView() {
        notificheListView.setCellFactory(param -> new NotificaListCell());
        notificheListView.setPrefHeight(350);
        
        // Gestione della selezione
        notificheListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            boolean isSelected = newVal != null;
            segnaLettaButton.setDisable(!isSelected);
            elimenaNotificaButton.setDisable(!isSelected);
            
            if (isSelected) {
                segnaLettaButton.setDisable(newVal.isLetta());
            }
        });
    }
    
    private void caricaNotifiche() {
        List<Notifica> notifiche = notificationService.getNotificheUtente(userId);
        notificheListView.setItems(FXCollections.observableArrayList(notifiche));
        
        // Abilitiamo il pulsante "Segna tutte come lette" solo se ci sono notifiche non lette
        boolean hasUnread = notifiche.stream().anyMatch(n -> !n.isLetta());
        segnaTutteLetteButton.setDisable(!hasUnread);
    }
    
    private void setupButtons() {
        segnaLettaButton.setDisable(true);
        elimenaNotificaButton.setDisable(true);
        
        segnaLettaButton.setOnAction(e -> {
            Notifica selectedNotifica = notificheListView.getSelectionModel().getSelectedItem();
            if (selectedNotifica != null && !selectedNotifica.isLetta()) {
                notificationService.segnaComeLetta(selectedNotifica.getId());
                selectedNotifica.setLetta(true);
                notificheListView.refresh();
                segnaLettaButton.setDisable(true);
                
                // Aggiorniamo lo stato del pulsante "Segna tutte come lette"
                boolean hasUnread = notificheListView.getItems().stream().anyMatch(n -> !n.isLetta());
                segnaTutteLetteButton.setDisable(!hasUnread);
            }
        });
        
        segnaTutteLetteButton.setOnAction(e -> {
            notificationService.segnaTutteLette(userId);
            for (Notifica notifica : notificheListView.getItems()) {
                notifica.setLetta(true);
            }
            notificheListView.refresh();
            segnaLettaButton.setDisable(true);
            segnaTutteLetteButton.setDisable(true);
        });
        
        elimenaNotificaButton.setOnAction(e -> {
            Notifica selectedNotifica = notificheListView.getSelectionModel().getSelectedItem();
            if (selectedNotifica != null) {
                notificationService.eliminaNotifica(selectedNotifica.getId());
                notificheListView.getItems().remove(selectedNotifica);
                
                // Aggiorniamo lo stato del pulsante "Segna tutte come lette"
                boolean hasUnread = notificheListView.getItems().stream().anyMatch(n -> !n.isLetta());
                segnaTutteLetteButton.setDisable(!hasUnread);
            }
        });
    }
    
    private HBox createHeader() {
        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);
        
        Label titleLabel = new Label("Le tue notifiche");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 16));
        
        int unreadCount = (int) notificheListView.getItems().stream()
                .filter(n -> !n.isLetta())
                .count();
        
        Label countLabel = new Label(unreadCount + " non lette");
        countLabel.setStyle("-fx-text-fill: #1976D2;");
        
        header.getChildren().addAll(titleLabel, countLabel);
        return header;
    }
    
    private HBox createButtonBar() {
        HBox buttonBar = new HBox(10);
        buttonBar.setAlignment(Pos.CENTER_LEFT);
        buttonBar.getChildren().addAll(segnaLettaButton, segnaTutteLetteButton, elimenaNotificaButton);
        return buttonBar;
    }
    
    /**
     * Cella personalizzata per le notifiche
     */
    private class NotificaListCell extends ListCell<Notifica> {
        private final HBox container;
        private final VBox contentBox;
        private final Label titleLabel;
        private final Label messageLabel;
        private final Label dateLabel;
        private final Circle statusIndicator;
        
        public NotificaListCell() {
            container = new HBox(10);
            container.setPadding(new Insets(8, 5, 8, 5));
            container.setAlignment(Pos.CENTER_LEFT);
            
            statusIndicator = new Circle(5);
            
            contentBox = new VBox(3);
            titleLabel = new Label();
            titleLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
            
            messageLabel = new Label();
            messageLabel.setWrapText(true);
            
            dateLabel = new Label();
            dateLabel.setStyle("-fx-text-fill: #757575; -fx-font-size: 11px;");
            
            contentBox.getChildren().addAll(titleLabel, messageLabel, dateLabel);
            container.getChildren().addAll(statusIndicator, contentBox);
            
            // Utilizziamo una regione trasparente per avere l'intera larghezza disponibile
            HBox.setHgrow(contentBox, Priority.ALWAYS);
        }
        
        @Override
        protected void updateItem(Notifica notifica, boolean empty) {
            super.updateItem(notifica, empty);
            
            if (empty || notifica == null) {
                setGraphic(null);
                setText(null);
            } else {
                titleLabel.setText(notifica.getTitolo());
                messageLabel.setText(notifica.getMessaggio());
                
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
                dateLabel.setText(notifica.getDataCreazione().format(formatter));
                
                // Stile basato sullo stato di lettura
                if (notifica.isLetta()) {
                    statusIndicator.setFill(Color.TRANSPARENT);
                    container.setStyle("-fx-background-color: transparent;");
                } else {
                    statusIndicator.setFill(Color.BLUE);
                    container.setStyle("-fx-background-color: #E3F2FD;");
                }
                
                // Stile basato sul tipo di notifica
                switch (notifica.getTipo()) {
                    case INFO:
                        titleLabel.setStyle("-fx-text-fill: #1976D2;");
                        break;
                    case SUCCESS:
                        titleLabel.setStyle("-fx-text-fill: #388E3C;");
                        break;
                    case WARNING:
                        titleLabel.setStyle("-fx-text-fill: #FFA000;");
                        break;
                    case ERROR:
                        titleLabel.setStyle("-fx-text-fill: #D32F2F;");
                        break;
                }
                
                setGraphic(container);
            }
        }
    }
    
    /**
     * Mostra il dialog e ritorna il conteggio delle notifiche non lette
     */
    public int showAndGetUnreadCount() {
        showAndWait();
        return (int) notificheListView.getItems().stream()
                .filter(n -> !n.isLetta())
                .count();
    }
}