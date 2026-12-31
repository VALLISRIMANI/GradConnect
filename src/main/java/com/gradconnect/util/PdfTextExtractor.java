package com.gradconnect.util;

import com.gradconnect.exception.ApiException;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class PdfTextExtractor {

    public record PdfContent(String text, int pageCount) { }

    /** Real PDFs start with the bytes "%PDF-". We don't trust the file name or content type alone. */
    public static boolean looksLikePdf(byte[] b) {
        return b != null && b.length > 5
                && b[0] == '%' && b[1] == 'P' && b[2] == 'D' && b[3] == 'F' && b[4] == '-';
    }

    public PdfContent extract(byte[] bytes, int maxPages, int maxChars) {
        try (PDDocument document = Loader.loadPDF(bytes)) {
            int pages = document.getNumberOfPages();
            if (pages > maxPages) {
                throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY,
                        "The PDF has " + pages + " pages. Resumes can have at most " + maxPages + " pages.");
            }

            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setSortByPosition(true);          // helps with two-column layouts
            String text = normalize(stripper.getText(document));

            if (text.isBlank()) {
                throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY,
                        "No selectable text was found. Scanned or image-only PDFs are not supported. "
                        + "Export your resume as a text-based PDF from Word or Google Docs.");
            }
            if (text.length() > maxChars) {
                text = text.substring(0, maxChars);
            }
            return new PdfContent(text, pages);
        } catch (IOException e) {
            throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY,
                    "Could not read this PDF. It may be corrupted or password-protected.");
        }
    }

    private static String normalize(String text) {
        return text.replace("\u0000", "")
                .replace("\r\n", "\n")
                .replaceAll("[ \\t]+", " ")
                .replaceAll("\\n{3,}", "\n\n")
                .trim();
    }
}