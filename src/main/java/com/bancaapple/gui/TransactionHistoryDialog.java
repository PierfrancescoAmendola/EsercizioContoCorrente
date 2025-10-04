package com.bancaapple.gui;

import com.bancaapple.controller.MainController;
import com.bancaapple.entity.ContoCorrente;
import com.bancaapple.entity.Transazione;
import com.bancaapple.util.PdfExporter;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.Callback;



import java.io.File;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

/**
 * Dialog per la visualizzazione dello storico delle transazioni
 */
public class TransactionHistoryDialog extends Dialog<Void> {
    
    private final MainController controller;
    private final ContoCorrente conto;
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    
    private ListView<Transazione> transactionListView;
    private ComboBox<String> filterTypeComboBox;
    private DatePicker startDatePicker;
    private DatePicker endDatePicker;
    private Button exportPdfButton;
    
    public TransactionHistoryDialog(MainController controller, ContoCorrente conto) {
        this.controller = controller;
        this.conto = conto;
        
        setupDialog();
        setupContent();
        loadTransactions();
    }
    
    private void setupDialog() {
        setTitle("Storico Transazioni");
        setHeaderText("Storico Transazioni - " + conto.getIban());
        
        // Personalizza i bottoni
        ButtonType closeButtonType = new ButtonType("Chiudi", ButtonBar.ButtonData.CANCEL_CLOSE);
        getDialogPane().getButtonTypes().addAll(closeButtonType);
        
        // Imposta dimensioni minime
        getDialogPane().setPrefSize(700, 500);
        
        // Imposta stile 
        Stage stage = (Stage) getDialogPane().getScene().getWindow();
        stage.setMinWidth(700);
        stage.setMinHeight(500);
    }
    
    private void setupContent() {
        VBox content = new VBox(10);
        content.setPadding(new Insets(20));
        
        // Sezione filtri
        HBox filterBox = new HBox(10);
        filterBox.setAlignment(Pos.CENTER_LEFT);
        
        // Filtro per tipo di transazione
        Label typeLabel = new Label("Tipo:");
        typeLabel.setFont(Font.font("System", FontWeight.BOLD, 12));
        
        filterTypeComboBox = new ComboBox<>();
        filterTypeComboBox.getItems().addAll(
                "Tutte", 
                "Versamenti", 
                "Prelievi", 
                "Bonifici", 
                "Spese Carta"
        );
        filterTypeComboBox.setValue("Tutte");
        filterTypeComboBox.setOnAction(e -> applyFilters());
        
        // Filtro per data
        Label dateLabel = new Label("Periodo:");
        dateLabel.setFont(Font.font("System", FontWeight.BOLD, 12));
        
        startDatePicker = new DatePicker(LocalDate.now().minusMonths(1));
        endDatePicker = new DatePicker(LocalDate.now());
        
        Button applyButton = new Button("Applica");
        applyButton.setOnAction(e -> applyFilters());
        
        exportPdfButton = new Button("🖨️ Esporta PDF");
        exportPdfButton.getStyleClass().add("button-primary");
        exportPdfButton.setOnAction(e -> exportTransactionsToPdf());
        
        filterBox.getChildren().addAll(typeLabel, filterTypeComboBox, dateLabel, 
                startDatePicker, new Label("-"), endDatePicker, applyButton);
        
        // Creiamo un box separato per il pulsante di esportazione
        HBox exportBox = new HBox(10);
        exportBox.setAlignment(Pos.CENTER_RIGHT);
        exportBox.getChildren().add(exportPdfButton);
        
        // Lista transazioni
        transactionListView = new ListView<>();
        transactionListView.setPrefHeight(350);
        transactionListView.setCellFactory(new TransactionCellFactory());
        
        content.getChildren().addAll(
                createHeaderLabel("Filtri"),
                filterBox,
                createHeaderLabel("Transazioni"),
                exportBox,
                transactionListView
        );
        
        getDialogPane().setContent(content);
    }
    
    private Label createHeaderLabel(String text) {
        Label label = new Label(text);
        label.setFont(Font.font("System", FontWeight.BOLD, 16));
        label.setPadding(new Insets(10, 0, 5, 0));
        return label;
    }
    
    private void loadTransactions() {
        List<Transazione> transactions = controller.getStoricoTransazioni(conto.getIban());
        ObservableList<Transazione> transactionList = FXCollections.observableArrayList(transactions);
        transactionListView.setItems(transactionList);
    }
    
    /**
     * Esporta le transazioni visualizzate in formato PDF
     */
        private void exportTransactionsToPdf() {
        List<Transazione> transactions = transactionListView.getItems();
        
        if (transactions.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Nessuna transazione", 
                    "Non ci sono transazioni da esportare.");
            return;
        }
        
        // Configurare il file chooser
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Salva Estratto Conto");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("PDF", "*.pdf"));
        
        // Nome file suggerito
        String fileName = "EstrattoConto_" + conto.getIban().replaceAll("\\s", "") + ".pdf";
        fileChooser.setInitialFileName(fileName);
        
        // Mostra il dialog di salvataggio
        File file = fileChooser.showSaveDialog(getDialogPane().getScene().getWindow());
        
        if (file != null) {
            // Per ora mostriamo solo un messaggio che l'esportazione è disabilitata
            showAlert(Alert.AlertType.INFORMATION, "Funzionalità non disponibile", 
                    "L'esportazione PDF è temporaneamente disabilitata.");
            
            // In futuro qui andrà l'implementazione dell'esportazione PDF
        }
    }
    
    /**
     * Mostra una finestra di dialogo
     */
    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
    
    private void applyFilters() {
        String filterType = filterTypeComboBox.getValue();
        LocalDate startDate = startDatePicker.getValue();
        LocalDate endDate = endDatePicker.getValue();
        
        List<Transazione> filteredTransactions;
        
        if ("Tutte".equals(filterType)) {
            if (startDate != null && endDate != null) {
                // Filtra solo per periodo
                LocalDateTime startDateTime = startDate.atStartOfDay();
                LocalDateTime endDateTime = endDate.plusDays(1).atStartOfDay();
                filteredTransactions = controller.getTransazioniByPeriodo(
                        conto.getIban(), startDateTime, endDateTime);
            } else {
                // Nessun filtro
                filteredTransactions = controller.getStoricoTransazioni(conto.getIban());
            }
        } else {
            // Filtra per tipo
            Transazione.TipoTransazione tipoTransazione = getTipoTransazioneFromFilter(filterType);
            filteredTransactions = controller.getTransazioniByTipo(conto.getIban(), tipoTransazione);
            
            // Se ci sono anche filtri di data, filtriamo manualmente
            if (startDate != null && endDate != null) {
                LocalDateTime startDateTime = startDate.atStartOfDay();
                LocalDateTime endDateTime = endDate.plusDays(1).atStartOfDay();
                
                filteredTransactions = filteredTransactions.stream()
                        .filter(t -> !t.getDataTransazione().isBefore(startDateTime) && 
                                     t.getDataTransazione().isBefore(endDateTime))
                        .toList();
            }
        }
        
        transactionListView.setItems(FXCollections.observableArrayList(filteredTransactions));
    }
    
    private Transazione.TipoTransazione getTipoTransazioneFromFilter(String filter) {
        return switch (filter) {
            case "Versamenti" -> Transazione.TipoTransazione.VERSAMENTO;
            case "Prelievi" -> Transazione.TipoTransazione.PRELIEVO;
            case "Bonifici" -> Transazione.TipoTransazione.BONIFICO;
            case "Spese Carta" -> Transazione.TipoTransazione.SPESA_CARTA;
            default -> null;
        };
    }
    
    /**
     * Factory per le celle personalizzate delle transazioni
     */
    private class TransactionCellFactory implements Callback<ListView<Transazione>, ListCell<Transazione>> {
        @Override
        public ListCell<Transazione> call(ListView<Transazione> param) {
            return new ListCell<>() {
                @Override
                protected void updateItem(Transazione transaction, boolean empty) {
                    super.updateItem(transaction, empty);
                    
                    if (empty || transaction == null) {
                        setText(null);
                        setGraphic(null);
                    } else {
                        // Crea il layout della cella
                        HBox container = new HBox(10);
                        container.setPadding(new Insets(5));
                        container.setAlignment(Pos.CENTER_LEFT);
                        
                        // Emoji a sinistra
                        String emoji = switch (transaction.getTipoTransazione()) {
                            case VERSAMENTO -> "⬆️";
                            case PRELIEVO -> "⬇️";
                            case BONIFICO -> "💸";
                            case SPESA_CARTA -> "💳";
                            default -> "📝";
                        };
                        Label emojiLabel = new Label(emoji);
                        emojiLabel.setFont(Font.font("System", 24));
                        
                        // Colonna centrale con dettagli
                        VBox detailsBox = new VBox(2);
                        
                        // Prima riga: tipo e data
                        HBox topRow = new HBox(10);
                        Label typeLabel = new Label(getTransactionTypeText(transaction));
                        typeLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
                        
                        Label dateLabel = new Label(dateFormatter.format(transaction.getDataTransazione()));
                        dateLabel.setFont(Font.font("System", 12));
                        dateLabel.setTextFill(Color.GRAY);
                        
                        topRow.getChildren().addAll(typeLabel, dateLabel);
                        
                        // Seconda riga: descrizione
                        Label descriptionLabel = new Label(transaction.getDescrizione() != null ? 
                                transaction.getDescrizione() : "");
                        
                        // Terza riga per bonifici: destinatario
                        Label destinationLabel = new Label();
                        if (transaction.getTipoTransazione() == Transazione.TipoTransazione.BONIFICO 
                                && transaction.getContoDestinatario() != null) {
                            destinationLabel.setText("A: " + transaction.getContoDestinatario());
                            destinationLabel.setTextFill(Color.DARKBLUE);
                        } else {
                            destinationLabel.setVisible(false);
                            destinationLabel.setManaged(false);
                        }
                        
                        detailsBox.getChildren().addAll(topRow, descriptionLabel, destinationLabel);
                        
                        // Importo a destra
                        Label amountLabel = new Label(formatAmount(transaction));
                        amountLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
                        amountLabel.setTextFill(getAmountColor(transaction));
                        
                        // Status
                        Label statusLabel = new Label(transaction.getStato().toString());
                        statusLabel.setFont(Font.font("System", FontWeight.NORMAL, 11));
                        statusLabel.setTextFill(getStatusColor(transaction));
                        
                        VBox amountBox = new VBox(2);
                        amountBox.setAlignment(Pos.CENTER_RIGHT);
                        amountBox.getChildren().addAll(amountLabel, statusLabel);
                        
                        // Aggiungi spazio elastico tra dettagli e importo
                        Region spacer = new Region();
                        HBox.setHgrow(spacer, Priority.ALWAYS);
                        
                        container.getChildren().addAll(emojiLabel, detailsBox, spacer, amountBox);
                        
                        setGraphic(container);
                    }
                }
            };
        }
    }
    
    private String getTransactionTypeText(Transazione transaction) {
        return switch (transaction.getTipoTransazione()) {
            case VERSAMENTO -> "Versamento";
            case PRELIEVO -> "Prelievo";
            case BONIFICO -> "Bonifico";
            case SPESA_CARTA -> "Spesa con carta";
            default -> transaction.getTipoTransazione().toString();
        };
    }
    
    private String formatAmount(Transazione transaction) {
        BigDecimal importo = transaction.getImporto();
        String sign = "";
        
        if (transaction.getTipoTransazione() == Transazione.TipoTransazione.PRELIEVO ||
            transaction.getTipoTransazione() == Transazione.TipoTransazione.BONIFICO ||
            transaction.getTipoTransazione() == Transazione.TipoTransazione.SPESA_CARTA) {
            sign = "-";
        } else if (transaction.getTipoTransazione() == Transazione.TipoTransazione.VERSAMENTO) {
            sign = "+";
        }
        
        return String.format("%s€ %.2f", sign, importo);
    }
    
    private Color getAmountColor(Transazione transaction) {
        if (transaction.getTipoTransazione() == Transazione.TipoTransazione.VERSAMENTO) {
            return Color.GREEN;
        } else {
            return Color.RED;
        }
    }
    
    private Color getStatusColor(Transazione transaction) {
        return switch (transaction.getStato()) {
            case COMPLETATA -> Color.GREEN;
            case FALLITA -> Color.RED;
            case IN_ATTESA -> Color.ORANGE;
            default -> Color.GRAY;
        };
    }
}