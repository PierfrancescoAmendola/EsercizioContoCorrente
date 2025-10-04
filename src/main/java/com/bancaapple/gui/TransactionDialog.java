package com.bancaapple.gui;

import com.bancaapple.entity.ContoCorrente;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;

import java.util.List;

/**
 * Dialog per operazioni bancarie (versamento, prelievo, spesa carta)
 */
public class TransactionDialog extends Dialog<DashboardView.TransactionResult> {
    
    private final String operationType;
    private final String icon;
    private final List<ContoCorrente> conti;
    
    private ComboBox<ContoCorrente> contoComboBox;
    private TextField importoField;
    private TextArea descrizioneField;
    
    public TransactionDialog(String operationType, String icon, List<ContoCorrente> conti) {
        this.operationType = operationType;
        this.icon = icon;
        this.conti = conti;
        
        initializeDialog();
    }
    
    private void initializeDialog() {
        setTitle(operationType);
        setHeaderText(icon + " " + operationType);
        
        // Bottoni
        ButtonType confermaButtonType = new ButtonType("Conferma", ButtonBar.ButtonData.OK_DONE);
        ButtonType annullaButtonType = new ButtonType("Annulla", ButtonBar.ButtonData.CANCEL_CLOSE);
        getDialogPane().getButtonTypes().addAll(confermaButtonType, annullaButtonType);
        
        // Content
        VBox content = createContent();
        getDialogPane().setContent(content);
        
        // Validation
        Button confermaButton = (Button) getDialogPane().lookupButton(confermaButtonType);
        confermaButton.setDisable(true);
        
        // Listener per validazione
        importoField.textProperty().addListener((observable, oldValue, newValue) -> {
            confermaButton.setDisable(!isValidInput());
        });
        
        contoComboBox.valueProperty().addListener((observable, oldValue, newValue) -> {
            confermaButton.setDisable(!isValidInput());
        });
        
        // Result converter
        setResultConverter(buttonType -> {
            if (buttonType == confermaButtonType && isValidInput()) {
                return new DashboardView.TransactionResult(
                    contoComboBox.getValue().getIban(),
                    Double.parseDouble(importoField.getText().replace(",", "."))
                );
            }
            return null;
        });
    }
    
    private VBox createContent() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(20));
        content.setPrefWidth(400);
        
        // Descrizione operazione
        Text description = getOperationDescription();
        description.getStyleClass().add("body");
        description.setWrappingWidth(360);
        
        // Form
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(15);
        
        // Selezione conto
        Label contoLabel = new Label("Conto Corrente:");
        contoLabel.getStyleClass().add("body");
        contoLabel.setStyle("-fx-font-weight: bold;");
        
        contoComboBox = new ComboBox<>();
        contoComboBox.getItems().addAll(conti);
        contoComboBox.setCellFactory(listView -> new ContoListCell());
        contoComboBox.setButtonCell(new ContoListCell());
        contoComboBox.setPrefWidth(300);
        contoComboBox.setPromptText("Seleziona un conto...");
        
        // Campo importo
        Label importoLabel = new Label("Importo (€):");
        importoLabel.getStyleClass().add("body");
        importoLabel.setStyle("-fx-font-weight: bold;");
        
        importoField = new TextField();
        importoField.setPromptText("0,00");
        importoField.getStyleClass().add("text-field");
        importoField.setPrefWidth(150);
        
        // Validazione input numerico
        importoField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("\\d*([,.]\\d{0,2})?")) {
                importoField.setText(oldValue);
            }
        });
        
        // Campo descrizione (opzionale)
        Label descrizioneLabel = new Label("Descrizione (opzionale):");
        descrizioneLabel.getStyleClass().add("body");
        
        descrizioneField = new TextArea();
        descrizioneField.setPromptText("Inserisci una descrizione...");
        descrizioneField.setPrefRowCount(3);
        descrizioneField.setPrefWidth(300);
        descrizioneField.setWrapText(true);
        
        // Layout form
        form.add(contoLabel, 0, 0);
        form.add(contoComboBox, 0, 1);
        form.add(importoLabel, 0, 2);
        form.add(importoField, 0, 3);
        form.add(descrizioneLabel, 0, 4);
        form.add(descrizioneField, 0, 5);
        
        // Limiti operazione
        VBox limitsInfo = createLimitsInfo();
        
        content.getChildren().addAll(description, form, limitsInfo);
        return content;
    }
    
    private Text getOperationDescription() {
        return switch (operationType) {
            case "Versamento" -> new Text("Aggiungi denaro al tuo conto corrente. L'importo sarà immediatamente disponibile.");
            case "Prelievo" -> new Text("Preleva denaro dal tuo conto corrente. Verifica di avere saldo sufficiente.");
            case "Spesa con Carta" -> new Text("Registra una spesa effettuata con la carta. L'importo sarà detratto dal limite mensile.");
            default -> new Text("Seleziona un conto e inserisci l'importo per procedere.");
        };
    }
    
    private VBox createLimitsInfo() {
        VBox limits = new VBox(5);
        limits.getStyleClass().add("card-footer");
        limits.setPadding(new Insets(15));
        limits.setStyle("-fx-background-color: #F2F2F7; -fx-background-radius: 8px;");
        
        Text title = new Text("📋 Limiti Operazione");
        title.getStyleClass().add("body");
        title.setStyle("-fx-font-weight: bold;");
        
        Text limitsText = switch (operationType) {
            case "Versamento" -> new Text("• Importo minimo: € 0,01\n• Importo massimo: € 1.000,00");
            case "Prelievo" -> new Text("• Importo minimo: € 0,01\n• Importo massimo: € 250,00\n• Necessario saldo sufficiente");
            case "Spesa con Carta" -> new Text("• Importo minimo: € 0,01\n• Limite mensile carta disponibile\n• Solo per conti con carta");
            default -> new Text("Verifica i limiti dell'operazione selezionata.");
        };
        limitsText.getStyleClass().add("caption");
        
        limits.getChildren().addAll(title, limitsText);
        return limits;
    }
    
    private boolean isValidInput() {
        if (contoComboBox.getValue() == null) {
            return false;
        }
        
        String importoText = importoField.getText().trim();
        if (importoText.isEmpty()) {
            return false;
        }
        
        try {
            double importo = Double.parseDouble(importoText.replace(",", "."));
            
            // Validazione limiti in base al tipo operazione
            return switch (operationType) {
                case "Versamento" -> importo > 0 && importo <= 1000;
                case "Prelievo" -> importo > 0 && importo <= 250 && 
                    importo <= contoComboBox.getValue().getSaldo().doubleValue();
                case "Spesa con Carta" -> importo > 0; // Altri controlli nel controller
                default -> importo > 0;
            };
            
        } catch (NumberFormatException e) {
            return false;
        }
    }
    
    private static class ContoListCell extends ListCell<ContoCorrente> {
        @Override
        protected void updateItem(ContoCorrente conto, boolean empty) {
            super.updateItem(conto, empty);
            
            if (empty || conto == null) {
                setText(null);
            } else {
                String icon = conto.getTipoConto() == ContoCorrente.TipoConto.CON_CARTA ? "💳" : "📊";
                String text = String.format("%s %s - Saldo: € %.2f", 
                    icon, 
                    conto.getIban(), 
                    conto.getSaldo().doubleValue());
                setText(text);
            }
        }
    }
}
