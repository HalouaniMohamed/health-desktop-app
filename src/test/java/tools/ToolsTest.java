package tools;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.itextpdf.text.pdf.PdfReader;
import com.itextpdf.text.pdf.parser.PdfTextExtractor;
import java.io.File;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ToolsTest {

    @TempDir
    Path folder;

    @AfterEach
    void cleanProperties() {
        System.clearProperty("UPLOAD_DIR");
        System.clearProperty("TEST_VALUE");
    }

    @Test
    void emails() {
        assertTrue(Validation.isEmail("first.last+tag@mail.example.com"));
        assertTrue(Validation.isEmail("me@example.photography"));
        assertFalse(Validation.isEmail("me@example"));
        assertFalse(Validation.isEmail("me example@example.com"));
        assertFalse(Validation.isEmail(null));
    }

    @Test
    void prices() {
        assertEquals(new BigDecimal("12.50"), Validation.parsePrice(" 12,50 "));
        assertNull(Validation.parsePrice("0"));
        assertNull(Validation.parsePrice("-3"));
        assertNull(Validation.parsePrice("1.999"));
        assertNull(Validation.parsePrice("NaN"));
        assertNull(Validation.parsePrice(null));
    }

    @Test
    void wholeNumbers() {
        assertEquals(0, Validation.parseInt("0", 0));
        assertNull(Validation.parseInt("0", 1));
        assertNull(Validation.parseInt("2.5", 1));
        assertNull(Validation.parseInt("99999999999", 1));
    }

    @Test
    void aMissingVariableHasAClearMessage() {
        assertEquals("default", Config.get("TEST_VALUE", "default"));
        Exception error = assertThrows(IllegalStateException.class, () -> Config.require("TEST_VALUE"));
        assertTrue(error.getMessage().contains("TEST_VALUE"));

        System.setProperty("TEST_VALUE", "x");
        assertEquals("x", Config.require("TEST_VALUE"));
        assertFalse(Config.isSet("TEST_VALUE", "OTHER_TEST_VALUE"));
    }

    @Test
    void aPictureIsSavedWithANewName() throws Exception {
        System.setProperty("UPLOAD_DIR", folder.resolve("upload").toString());
        Path picture = Files.write(folder.resolve("my photo.PNG"), new byte[]{1, 2, 3});

        String name = ImageStore.save(picture.toFile());

        assertTrue(name.endsWith(".png"));
        assertFalse(name.contains("photo"));
        assertTrue(Files.exists(folder.resolve("upload").resolve(name)));
        assertThrows(BusinessException.class, () -> ImageStore.save(new File("program.exe")));
    }

    @Test
    void thePdfContainsTheTable() throws Exception {
        File file = folder.resolve("report.pdf").toFile();

        PdfReport.write(file, "Commande", "Merci", List.of("Produit", "Prix"),
                List.of(List.of("Carnet", "24.90"), List.of("Balle", "9.90")), "Total : 34.80");

        PdfReader reader = new PdfReader(file.getPath());
        String text = PdfTextExtractor.getTextFromPage(reader, 1);
        reader.close();
        assertTrue(text.contains("Commande"));
        assertTrue(text.contains("Carnet 24.90"));
        assertTrue(text.contains("Total : 34.80"));
    }
}
