package com.internconnect.resume;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.Map;

@Service
public class ResumePdfService {
    private static final List<String[]> SECTION_ORDER = List.of(
            new String[]{"summary", "SUMMARY"},
            new String[]{"education", "EDUCATION"},
            new String[]{"skills", "SKILLS"},
            new String[]{"workExperience", "WORK EXPERIENCE"},
            new String[]{"internships", "INTERNSHIPS"},
            new String[]{"projects", "PROJECTS"},
            new String[]{"certifications", "CERTIFICATIONS"},
            new String[]{"achievements", "ACHIEVEMENTS"},
            new String[]{"languages", "LANGUAGES"}
    );

    public byte[] generatePdf(Resume resume, Map<String, String> sections) throws IOException {
        try (PDDocument doc = new PDDocument(); ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            PDPage page = new PDPage(PDRectangle.A4);
            doc.addPage(page);

            PDType1Font bold = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);
            PDType1Font regular = new PDType1Font(Standard14Fonts.FontName.HELVETICA);

            try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                float y = 790;
                float margin = 48;

                cs.beginText();
                cs.setFont(bold, 18);
                cs.newLineAtOffset(margin, y);
                cs.showText(sanitize(sections.getOrDefault("fullName", resume.getTitle())));
                cs.endText();
                y -= 18;

                String contact = String.join(" | ",
                        List.of(sections.getOrDefault("email", ""), sections.getOrDefault("phone", ""), sections.getOrDefault("links", ""))
                                .stream().filter(s -> s != null && !s.isBlank()).toList());
                if (!contact.isBlank()) {
                    cs.beginText();
                    cs.setFont(regular, 9.5f);
                    cs.newLineAtOffset(margin, y);
                    cs.showText(sanitize(contact));
                    cs.endText();
                    y -= 20;
                }

                for (String[] pair : SECTION_ORDER) {
                    String val = sections.get(pair[0]);
                    if (val == null || val.isBlank()) continue;
                    if (y < 70) break;

                    cs.beginText();
                    cs.setFont(bold, 11);
                    cs.newLineAtOffset(margin, y);
                    cs.showText(pair[1]);
                    cs.endText();
                    y -= 14;

                    for (String line : sanitize(val).split("\\r?\\n")) {
                        if (y < 60) break;
                        String truncated = line.length() > 95 ? line.substring(0, 95) : line;
                        cs.beginText();
                        cs.setFont(regular, 9.5f);
                        cs.newLineAtOffset(margin, y);
                        cs.showText(truncated);
                        cs.endText();
                        y -= 12.5f;
                    }
                    y -= 8;
                }
            }
            doc.save(baos);
            return baos.toByteArray();
        }
    }

    private String sanitize(String s) {
        if (s == null) return "";
        return s.replaceAll("[^\\x20-\\x7E\\r\\n]", " ");
    }
}
