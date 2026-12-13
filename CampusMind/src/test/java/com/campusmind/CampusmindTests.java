package com.campusmind;

import static org.junit.jupiter.api.Assertions.*;

import com.campusmind.service.MarkdownService;
import com.campusmind.service.PaperService;
import java.io.ByteArrayOutputStream;
import org.apache.pdfbox.pdmodel.*;
import org.apache.pdfbox.pdmodel.font.*;
import org.junit.jupiter.api.Test;

/** Unit tests: no MySQL or API key needed. */
class CampusmindTests {

    @Test
    void markdownIsFormattedAndScriptsRemoved() {
        String html = new MarkdownService().toHtml("## Title\n\n<script>alert(1)</script>\n\n[x](javascript:alert(1))");
        assertTrue(html.contains("<h2>Title</h2>"));
        assertFalse(html.contains("<script"));
        assertFalse(html.contains("javascript:"));
    }

    @Test
    void rejectsFilesThatAreNotPdfs() {
        assertThrows(IllegalArgumentException.class, () -> PaperService.extract("a.txt", "%PDF-1.7".getBytes()));
        assertThrows(IllegalArgumentException.class, () -> PaperService.extract("a.pdf", "hello".getBytes()));
        assertThrows(IllegalArgumentException.class, () -> PaperService.extract("a.pdf", "%PDF-broken".getBytes()));
    }

    @Test
    void readsTextPdfAndRejectsImageOnlyPdf() throws Exception {
        assertEquals(1, PaperService.extract("ok.pdf", pdf("Research methods and findings. ".repeat(12))).pages());
        var error = assertThrows(IllegalArgumentException.class, () -> PaperService.extract("scan.pdf", pdf("")));
        assertTrue(error.getMessage().contains("OCR"));
    }

    private byte[] pdf(String text) throws Exception {
        try (PDDocument doc = new PDDocument(); var out = new ByteArrayOutputStream()) {
            PDPage page = new PDPage();
            doc.addPage(page);
            try (PDPageContentStream content = new PDPageContentStream(doc, page)) {
                content.beginText();
                content.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 4);
                content.newLineAtOffset(20, 700);
                content.showText(text);
                content.endText();
            }
            doc.save(out);
            return out.toByteArray();
        }
    }
}
