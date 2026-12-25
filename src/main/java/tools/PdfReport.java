package tools;

import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.FontFactory;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.List;

/**
 * Writes a PDF: a title, a sentence, a table and a last line. The invoice and
 * the lists of users, appointments and moods all use it.
 *
 * @author ALPHA
 */
public final class PdfReport {

    private PdfReport() {
    }

    public static void write(File file, String title, String introduction,
            List<String> headers, List<List<String>> rows, String conclusion) throws IOException {
        Document document = new Document();
        try (OutputStream out = new FileOutputStream(file)) {
            PdfWriter.getInstance(document, out);
            document.open();

            Paragraph heading = new Paragraph(title, FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18));
            heading.setAlignment(Element.ALIGN_CENTER);
            heading.setSpacingAfter(12);
            document.add(heading);

            Paragraph text = new Paragraph(introduction, FontFactory.getFont(FontFactory.TIMES, 12));
            text.setSpacingAfter(12);
            document.add(text);

            if (!headers.isEmpty()) {
                document.add(table(headers, rows));
            }
            document.add(new Paragraph(conclusion, FontFactory.getFont(FontFactory.TIMES, 12)));
            document.close();
        } catch (DocumentException ex) {
            throw new IOException(ex);
        }
    }

    private static PdfPTable table(List<String> headers, List<List<String>> rows) {
        PdfPTable table = new PdfPTable(headers.size());
        table.setWidthPercentage(100);
        table.setHeaderRows(1);
        Font white = FontFactory.getFont(FontFactory.TIMES, 12, BaseColor.WHITE);
        for (String header : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(header, white));
            cell.setBackgroundColor(BaseColor.BLACK);
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            table.addCell(cell);
        }
        for (List<String> row : rows) {
            for (String value : row) {
                table.addCell(value == null ? "" : value);
            }
        }
        return table;
    }
}
