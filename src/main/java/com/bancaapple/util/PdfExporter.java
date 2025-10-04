package com.bancaapple.util;

import java.io.FileOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import com.bancaapple.entity.ContoCorrente;
import com.bancaapple.entity.Transazione;
import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

/**
 * Classe di utilità per l'esportazione dei dati in formato PDF
 */
public class PdfExporter {
    
    private static final Font HEADER_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, BaseColor.WHITE);
    private static final Font TITLE_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, BaseColor.BLACK);
    private static final Font SUBTITLE_FONT = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, BaseColor.DARK_GRAY);
    private static final Font NORMAL_FONT = FontFactory.getFont(FontFactory.HELVETICA, 10, BaseColor.BLACK);
    private static final Font SMALL_FONT = FontFactory.getFont(FontFactory.HELVETICA, 8, BaseColor.GRAY);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    private static final DateTimeFormatter FILE_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm");
    
    /**
     * Esporta le transazioni di un conto corrente in un file PDF
     * @param filePath Il percorso completo del file da creare
     * @param conto Il conto corrente
     * @param transazioni La lista delle transazioni
     * @return true se l'esportazione è avvenuta con successo
     */
    public static boolean exportTransactions(String filePath, ContoCorrente conto, List<Transazione> transazioni) {
        Document document = new Document(PageSize.A4);
        
        try {
            PdfWriter.getInstance(document, new FileOutputStream(filePath));
            document.open();
            
            addDocumentHeader(document, conto);
            addTransactionsTable(document, transazioni);
            addDocumentFooter(document);
            
            document.close();
            return true;
            
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Esporta le transazioni di un conto corrente in un file PDF
     * @param conto Il conto corrente
     * @param transazioni La lista delle transazioni
     * @param destinationPath Il percorso dove salvare il file
     * @return Il percorso del file creato
     */
    public static String exportTransactionsToPdf(ContoCorrente conto, List<Transazione> transazioni, String destinationPath) {
        Document document = new Document(PageSize.A4);
        String fileName = "Estratto_Conto_" + conto.getIban().replace(" ", "").substring(0, 10) + 
                "_" + LocalDateTime.now().format(FILE_DATE_FORMATTER) + ".pdf";
        String filePath = destinationPath + "/" + fileName;
        
        try {
            PdfWriter.getInstance(document, new FileOutputStream(filePath));
            document.open();
            
            addDocumentHeader(document, conto);
            addTransactionsTable(document, transazioni);
            addDocumentFooter(document);
            
            document.close();
            return filePath;
            
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    
    private static void addDocumentHeader(Document document, ContoCorrente conto) throws DocumentException {
        // Titolo
        Paragraph title = new Paragraph("Estratto Conto", TITLE_FONT);
        title.setAlignment(Element.ALIGN_CENTER);
        title.setSpacingAfter(10);
        document.add(title);
        
        // Data generazione
        Paragraph dateGenerated = new Paragraph(
                "Generato il " + LocalDateTime.now().format(DATE_FORMATTER), SMALL_FONT);
        dateGenerated.setAlignment(Element.ALIGN_CENTER);
        dateGenerated.setSpacingAfter(20);
        document.add(dateGenerated);
        
        // Informazioni conto
        PdfPTable infoTable = new PdfPTable(2);
        infoTable.setWidthPercentage(100);
        
        addInfoRow(infoTable, "IBAN:", conto.getIban());
        addInfoRow(infoTable, "Tipologia conto:", conto.getTipoConto().toString());
        addInfoRow(infoTable, "Saldo attuale:", String.format("€ %.2f", conto.getSaldo()));
        addInfoRow(infoTable, "Stato:", conto.isActive() ? "Attivo" : "Non attivo");
        addInfoRow(infoTable, "Data apertura:", conto.getCreatedAt().format(DATE_FORMATTER));
        
        document.add(infoTable);
        
        // Separatore
        Paragraph separator = new Paragraph(" ");
        separator.setSpacingAfter(20);
        document.add(separator);
    }
    
    private static void addInfoRow(PdfPTable table, String label, String value) {
        PdfPCell labelCell = new PdfPCell(new Phrase(label, SUBTITLE_FONT));
        labelCell.setBorder(PdfPCell.NO_BORDER);
        labelCell.setPadding(5);
        labelCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        
        PdfPCell valueCell = new PdfPCell(new Phrase(value, NORMAL_FONT));
        valueCell.setBorder(PdfPCell.NO_BORDER);
        valueCell.setPadding(5);
        
        table.addCell(labelCell);
        table.addCell(valueCell);
    }
    
    private static void addTransactionsTable(Document document, List<Transazione> transactions) throws DocumentException {
        // Titolo sezione
        Paragraph transTitle = new Paragraph("Movimenti", SUBTITLE_FONT);
        transTitle.setSpacingBefore(10);
        transTitle.setSpacingAfter(10);
        document.add(transTitle);
        
        if (transactions.isEmpty()) {
            Paragraph noTrans = new Paragraph("Nessun movimento disponibile", NORMAL_FONT);
            noTrans.setSpacingAfter(10);
            document.add(noTrans);
            return;
        }
        
        // Tabella transazioni
        PdfPTable table = new PdfPTable(new float[] {2, 4, 3, 3, 2});
        table.setWidthPercentage(100);
        
        // Intestazioni
        addTableHeader(table, new String[] {
                "Data", "Descrizione", "Tipo", "Destinatario", "Importo"
        });
        
        // Righe dati
        for (Transazione trans : transactions) {
            addTableRow(table, trans);
        }
        
        document.add(table);
    }
    
    private static void addTableHeader(PdfPTable table, String[] headers) {
        for (String header : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(header, HEADER_FONT));
            cell.setBackgroundColor(new BaseColor(44, 62, 80));
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            cell.setPadding(5);
            table.addCell(cell);
        }
    }
    
    private static void addTableRow(PdfPTable table, Transazione trans) {
        // Data
        PdfPCell dateCell = new PdfPCell(new Phrase(
                trans.getDataTransazione().format(DATE_FORMATTER), NORMAL_FONT));
        dateCell.setHorizontalAlignment(Element.ALIGN_CENTER);
        
        // Descrizione
        PdfPCell descCell = new PdfPCell(new Phrase(
                trans.getDescrizione() != null ? trans.getDescrizione() : "", NORMAL_FONT));
        
        // Tipo
        PdfPCell typeCell = new PdfPCell(new Phrase(
                getTransactionTypeText(trans), NORMAL_FONT));
        typeCell.setHorizontalAlignment(Element.ALIGN_CENTER);
        
        // Destinatario (solo per bonifici)
        String destinatario = trans.getTipoTransazione() == Transazione.TipoTransazione.BONIFICO ? 
                trans.getContoDestinatario() : "-";
        PdfPCell destCell = new PdfPCell(new Phrase(destinatario, NORMAL_FONT));
        destCell.setHorizontalAlignment(Element.ALIGN_CENTER);
        
        // Importo
        String amountText = formatTransactionAmount(trans);
        Font amountFont;
        
        if (trans.getTipoTransazione() == Transazione.TipoTransazione.VERSAMENTO) {
            amountFont = FontFactory.getFont(FontFactory.HELVETICA, 10, BaseColor.GREEN);
        } else {
            amountFont = FontFactory.getFont(FontFactory.HELVETICA, 10, BaseColor.RED);
        }
        
        PdfPCell amountCell = new PdfPCell(new Phrase(amountText, amountFont));
        amountCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        
        table.addCell(dateCell);
        table.addCell(descCell);
        table.addCell(typeCell);
        table.addCell(destCell);
        table.addCell(amountCell);
    }
    
    private static String getTransactionTypeText(Transazione trans) {
        return switch (trans.getTipoTransazione()) {
            case VERSAMENTO -> "Versamento";
            case PRELIEVO -> "Prelievo";
            case BONIFICO -> "Bonifico";
            case SPESA_CARTA -> "Spesa carta";
            default -> trans.getTipoTransazione().toString();
        };
    }
    
    private static String formatTransactionAmount(Transazione trans) {
        String sign = "";
        
        if (trans.getTipoTransazione() == Transazione.TipoTransazione.PRELIEVO || 
            trans.getTipoTransazione() == Transazione.TipoTransazione.SPESA_CARTA || 
            trans.getTipoTransazione() == Transazione.TipoTransazione.BONIFICO) {
            sign = "-";
        } else if (trans.getTipoTransazione() == Transazione.TipoTransazione.VERSAMENTO) {
            sign = "+";
        }
        
        return String.format("%s€ %.2f", sign, trans.getImporto());
    }
    
    private static void addDocumentFooter(Document document) throws DocumentException {
        Paragraph footer = new Paragraph("Documento generato automaticamente da Banca Apple", SMALL_FONT);
        footer.setAlignment(Element.ALIGN_CENTER);
        footer.setSpacingBefore(20);
        document.add(footer);
    }
}