package com.bancaapple.gui;

import com.bancaapple.controller.MainController;
import com.bancaapple.entity.ContoCorrente;
import com.bancaapple.entity.Transazione;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.StringConverter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

/**
 * Dialog per effettuare bonifici tra conti
 */
public class BonificoDialog extends Dialog<Boolean> {

    private final MainController controller;
    private final ContoCorrente contoMittente;
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    
    private TextField ibanDestinatarioField;
    private TextField importoField;
    private TextArea descrizioneArea;
    private Label errorLabel;

    public BonificoDialog(MainController controller, ContoCorrente contoMittente) {
        this.controller = controller;
        this.contoMittente = contoMittente;
        
        setupDialog();
        setupContent();
        setupResultConverter();
    }
    
    private void setupDialog() {
        setTitle("Bonifico Bancario");
        setHeaderText("Effettua un bonifico dal conto " + contoMittente.getIban());
        
        ButtonType bonificoButton = new ButtonType("Esegui Bonifico", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelButton = new ButtonType("Annulla", ButtonBar.ButtonData.CANCEL_CLOSE);
        
        getDialogPane().getButtonTypes().addAll(bonificoButton, cancelButton);
        getDialogPane().setPrefSize(500, 400);
        
        // Disabilita il bottone Esegui finché non sono inseriti tutti i dati obbligatori
        Button executeButton = (Button) getDialogPane().lookupButton(bonificoButton);
        executeButton.setDisable(true);
    }
    
    private void setupContent() {
        VBox content = new VBox(15);
        content.setPadding(new Insets(20));
        
        // IBAN Destinatario
        Label ibanLabel = new Label("IBAN Destinatario:");
        ibanLabel.setFont(Font.font("System", FontWeight.BOLD, 12));
        
        ibanDestinatarioField = new TextField();
        ibanDestinatarioField.setPromptText("Inserisci l'IBAN del destinatario");
        ibanDestinatarioField.textProperty().addListener((obs, old, newVal) -> validateFields());
        
        // Importo
        Label importoLabel = new Label("Importo (€):");
        importoLabel.setFont(Font.font("System", FontWeight.BOLD, 12));
        
        importoField = new TextField();
        importoField.setPromptText("0.00");
        importoField.textProperty().addListener((obs, old, newVal) -> {
            if (!newVal.matches("\\d*(\\.\\d{0,2})?")) {
                importoField.setText(old);
            }
            validateFields();
        });
        
        // Descrizione
        Label descrizioneLabel = new Label("Descrizione:");
        descrizioneLabel.setFont(Font.font("System", FontWeight.BOLD, 12));
        
        descrizioneArea = new TextArea();
        descrizioneArea.setPromptText("Inserisci una descrizione per il bonifico");
        descrizioneArea.setPrefRowCount(4);
        descrizioneArea.setWrapText(true);
        
        // Riepilogo
        TitledPane summaryPane = createSummaryPane();
        
        // Messaggio di errore
        errorLabel = new Label();
        errorLabel.setTextFill(Color.RED);
        errorLabel.setVisible(false);
        
        content.getChildren().addAll(
                ibanLabel, ibanDestinatarioField,
                importoLabel, importoField,
                descrizioneLabel, descrizioneArea,
                summaryPane,
                errorLabel
        );
        
        getDialogPane().setContent(content);
    }
    
    private TitledPane createSummaryPane() {
        TitledPane summaryPane = new TitledPane();
        summaryPane.setText("Riepilogo");
        
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(5);
        grid.setPadding(new Insets(10, 10, 10, 10));
        
        grid.add(new Label("Conto mittente:"), 0, 0);
        grid.add(new Label(contoMittente.getIban()), 1, 0);
        
        grid.add(new Label("Saldo disponibile:"), 0, 1);
        grid.add(new Label(String.format("€ %.2f", contoMittente.getSaldo())), 1, 1);
        
        grid.add(new Label("Data operazione:"), 0, 2);
        grid.add(new Label(dateFormatter.format(LocalDateTime.now())), 1, 2);
        
        summaryPane.setContent(grid);
        return summaryPane;
    }
    
    private void validateFields() {
        Button executeButton = (Button) getDialogPane().lookupButton(
                getDialogPane().getButtonTypes().stream()
                        .filter(bt -> bt.getButtonData() == ButtonBar.ButtonData.OK_DONE)
                        .findFirst().orElse(null));
        
        if (executeButton == null) return;
        
        String iban = ibanDestinatarioField.getText();
        String importoText = importoField.getText();
        
        boolean ibanValid = controller.isValidIban(iban);
        boolean importoValid = false;
        double importo = 0;
        
        try {
            if (!importoText.isEmpty()) {
                importo = Double.parseDouble(importoText);
                importoValid = importo > 0;
            }
        } catch (NumberFormatException e) {
            importoValid = false;
        }
        
        boolean sameConto = iban.equals(contoMittente.getIban());
        boolean sufficientFunds = importo <= contoMittente.getSaldo().doubleValue();
        
        // Mostra messaggi di errore se necessario
        if (!ibanValid && !iban.isEmpty()) {
            errorLabel.setText("IBAN non valido");
            errorLabel.setVisible(true);
        } else if (sameConto) {
            errorLabel.setText("Non puoi effettuare un bonifico verso lo stesso conto");
            errorLabel.setVisible(true);
        } else if (importoValid && !sufficientFunds) {
            errorLabel.setText("Saldo insufficiente per effettuare il bonifico");
            errorLabel.setVisible(true);
        } else {
            errorLabel.setVisible(false);
        }
        
        // Abilita/disabilita il pulsante
        executeButton.setDisable(!ibanValid || !importoValid || sameConto || !sufficientFunds);
    }
    
    private void setupResultConverter() {
        setResultConverter(buttonType -> {
            if (buttonType.getButtonData() == ButtonBar.ButtonData.OK_DONE) {
                String ibanDestinatario = ibanDestinatarioField.getText();
                double importo = Double.parseDouble(importoField.getText());
                String descrizione = descrizioneArea.getText();
                
                if (descrizione == null || descrizione.isBlank()) {
                    descrizione = "Bonifico a " + ibanDestinatario;
                }
                
                return controller.bonifico(contoMittente.getIban(), ibanDestinatario, importo, descrizione);
            }
            return false;
        });
    }
}