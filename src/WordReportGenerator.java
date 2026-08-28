import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.AccessDeniedException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public class WordReportGenerator {
    private static final String COLOR_BLACK     = "000000"; // Pure Black
    private static final String COLOR_MUTED     = "4B5563"; // Slate Gray
    private static final String BG_HEADER       = "000000"; // Black Table Header BG
    private static final String BG_ALT          = "F9FAFB"; // Subtle Alternating Row BG
    private static final String BG_SUBTOTAL     = "F3F4F6"; // Light Gray Subtotal BG
    private static final String BORDER_COLOR    = "000000"; // Black Border

    public static void generateReport(String outputPath, List<Delivery> deliveries,
                                      Map<String, Member> membersMap, double[][] weeklyVolume) throws Exception {
        File outFile = new File(outputPath);
        if (outFile.getParentFile() != null) {
            outFile.getParentFile().mkdirs();
        }

        StringBuilder body = new StringBuilder();

        // 1. Executive Title & Season Overview
        buildExecutiveSection(body, deliveries, membersMap);

        // 2. Per-Member Statements (Each starting on a fresh page with signature line)
        buildMemberStatementsSection(body, membersMap);

        // 3. Season Reconciliation & Matrices (On a fresh page)
        buildSeasonReconciliationSection(body, deliveries, membersMap, weeklyVolume);

        byte[] docXmlBytes = buildDocumentXml(body.toString()).getBytes(StandardCharsets.UTF_8);

        // Try-with-resources with specific exception handling
        try (FileOutputStream fos = new FileOutputStream(outFile);
             ZipOutputStream zos = new ZipOutputStream(fos)) {
            addZipEntry(zos, "[Content_Types].xml", getContentTypesXml());
            addZipEntry(zos, "_rels/.rels", getRootRelsXml());
            addZipEntry(zos, "word/_rels/document.xml.rels", getDocRelsXml());
            addZipEntry(zos, "word/document.xml", docXmlBytes);
        } catch (FileNotFoundException e) {
            logRunEvent("FAILURE: Cannot write to " + outputPath + " (File is open/locked by Microsoft Word or inaccessible).");
            throw new FileNotFoundException("Cannot write to " + outputPath + " because the file is currently open in Microsoft Word. Please close Word and try again.");
        } catch (AccessDeniedException e) {
            logRunEvent("FAILURE: Access denied writing to " + outputPath + ".");
            throw new AccessDeniedException("Access denied writing to " + outputPath + ". Please check directory write permissions.");
        } catch (IOException e) {
            logRunEvent("FAILURE: I/O error writing to " + outputPath + ": " + e.getMessage());
            throw new IOException("I/O error while creating the season report: " + e.getMessage(), e);
        }

        // Log success
        double grandNet = 0.0;
        double grandKg = 0.0;
        for (Delivery d : deliveries) {
            grandNet += d.getNetPayable();
            grandKg += d.getMass();
        }
        String successMsg = String.format("SUCCESS: Generated %s (%d members, %d deliveries, %.1f kg, Total Net: %,.2f MUR)",
                outputPath, membersMap.size(), deliveries.size(), grandKg, grandNet);
        logRunEvent(successMsg);
    }

    public static void logRunEvent(String message) {
        File logFile = new File("output/run-log.txt");
        if (logFile.getParentFile() != null) {
            logFile.getParentFile().mkdirs();
        }
        String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        try (FileWriter fw = new FileWriter(logFile, true);
             PrintWriter pw = new PrintWriter(fw)) {
            pw.println("[" + timestamp + "] " + message);
        } catch (IOException ignored) {
        }
    }

    // --- Section Builders ---

    private static void buildExecutiveSection(StringBuilder sb, List<Delivery> deliveries, Map<String, Member> membersMap) {
        double totalKg = 0.0;
        double totalNet = 0.0;
        double totalGross = 0.0;
        double totalCommission = 0.0;
        double totalTransport = 0.0;

        for (Delivery d : deliveries) {
            totalKg += d.getMass();
            totalGross += d.getGrossValue();
            totalCommission += d.getCommission();
            totalTransport += d.getTransportLevy();
            totalNet += d.getNetPayable();
        }

        String dateStr = new SimpleDateFormat("dd MMMM yyyy, HH:mm").format(new Date());

        sb.append(pHeading("REKOLT PLANTERS' COOPERATIVE", COLOR_BLACK, 36, true));
        sb.append(pHeading("Season 2026 Produce Delivery & Financial Settlement Report", COLOR_BLACK, 24, false));
        sb.append(pText("Audit Generated: " + dateStr + " | Location: Central Uplands, Mauritius | Status: Official Audit"));
        sb.append(pDivider());

        sb.append(pHeading("1. Executive Season Overview", COLOR_BLACK, 26, true));
        sb.append(pText("This document provides the official audit record of all agricultural produce deliveries and member financial disbursements processed during the 20-week harvest season."));

        sb.append(startTable());
        sb.append(tableHeaderRow(Arrays.asList("Season Performance Metric", "Audited Total Value")));
        sb.append(tableRow(Arrays.asList("Total Registered Delivering Farmers", String.valueOf(membersMap.size())), false, false, -1));
        sb.append(tableRow(Arrays.asList("Total Delivery Slips Processed", String.valueOf(deliveries.size())), true, false, -1));
        sb.append(tableRow(Arrays.asList("Total Crop Biomass Delivered", String.format("%,.1f kg", totalKg)), false, false, -1));
        sb.append(tableRow(Arrays.asList("Total Gross Produce Value", String.format("%,.2f MUR", totalGross)), true, false, -1));
        sb.append(tableRow(Arrays.asList("Total Cooperative Commission (5%)", String.format("%,.2f MUR", totalCommission)), false, false, -1));
        sb.append(tableRow(Arrays.asList("Total Transport Levies (2.00 MUR/kg)", String.format("%,.2f MUR", totalTransport)), true, false, -1));
        sb.append(tableRow(Arrays.asList("Total Farmer Net Disbursements", String.format("%,.2f MUR", totalNet)), false, true, 1));
        sb.append(endTable());
    }

    private static void buildMemberStatementsSection(StringBuilder sb, Map<String, Member> membersMap) {
        for (Member member : membersMap.values()) {
            sb.append(pageBreak());
            sb.append(pHeading("Member Delivery Statement: " + member.getMemberId() + " — " + member.getMemberName(), COLOR_BLACK, 28, true));
            sb.append(pText("Official delivery slips recorded for member " + member.getMemberId() + " (" + member.getMemberName() + ") during the 2026 season:"));

            List<Delivery> slips = member.getDeliveries();
            if (slips == null || slips.isEmpty()) {
                sb.append(pText("No delivery slips recorded for this member."));
                continue;
            }

            sb.append(startTable());
            sb.append(tableHeaderRow(Arrays.asList(
                    "Slip ID", "Crop", "Produce Name", "Mass (kg)", "Quality", "Grade",
                    "Gross (MUR)", "Comm. (MUR)", "Levy (MUR)", "Net Payable (MUR)"
            )));

            double memberTotalKg = 0.0;
            double memberTotalGross = 0.0;
            double memberTotalComm = 0.0;
            double memberTotalLevy = 0.0;
            double memberTotalNet = 0.0;
            boolean alt = false;

            for (Delivery d : slips) {
                String grade = d.getGradeLetter();
                String produceName = (d.getProduce() != null) ? d.getProduce().getName() : d.getProduceCode();
                sb.append(tableRow(Arrays.asList(
                        d.getDeliveryId(),
                        d.getProduceCode(),
                        produceName,
                        String.format("%.1f", d.getMass()),
                        String.valueOf(d.getQualityScore()),
                        grade,
                        String.format("%,.2f", d.getGrossValue()),
                        String.format("%,.2f", d.getCommission()),
                        String.format("%,.2f", d.getTransportLevy()),
                        String.format("%,.2f", d.getNetPayable())
                ), alt, false, 9)); // Bold column 9 (Net Payable)

                memberTotalKg += d.getMass();
                memberTotalGross += d.getGrossValue();
                memberTotalComm += d.getCommission();
                memberTotalLevy += d.getTransportLevy();
                memberTotalNet += d.getNetPayable();
                alt = !alt;
            }

            // Member Subtotal Row
            sb.append(tableRow(Arrays.asList(
                    "MEMBER SUBTOTAL",
                    "",
                    "",
                    String.format("%.1f kg", memberTotalKg),
                    "",
                    "",
                    String.format("%,.2f", memberTotalGross),
                    String.format("%,.2f", memberTotalComm),
                    String.format("%,.2f", memberTotalLevy),
                    String.format("%,.2f MUR", memberTotalNet)
            ), false, true, 9)); // Subtotal row with bold Net Payable

            sb.append(endTable());

            // Settlement & Signature Block
            sb.append(pText(String.format("Final Net Settlement: %,.2f MUR payable to %s (%s).", memberTotalNet, member.getMemberName(), member.getMemberId())));
            sb.append(pSpacing(200));
            sb.append(pText("Farmer Signature      : ____________________________________     Date: _______________"));
            sb.append(pSpacing(100));
            sb.append(pText("Cooperative Officer   : ____________________________________     Date: _______________"));
        }
    }

    private static void buildSeasonReconciliationSection(StringBuilder sb, List<Delivery> deliveries,
                                                         Map<String, Member> membersMap, double[][] weeklyVolume) {
        sb.append(pageBreak());
        sb.append(pHeading("3. Season Financial Reconciliation & Analytics", COLOR_BLACK, 30, true));
        sb.append(pText("Consolidated seasonal figures cross-reconciled against all individual member delivery accounts:"));

        double totalKg = 0.0;
        double totalGross = 0.0;
        double totalCommission = 0.0;
        double totalTransport = 0.0;
        double totalNet = 0.0;

        for (Delivery d : deliveries) {
            totalKg += d.getMass();
            totalGross += d.getGrossValue();
            totalCommission += d.getCommission();
            totalTransport += d.getTransportLevy();
            totalNet += d.getNetPayable();
        }

        // Reconciliation Table
        sb.append(pHeading("Grand Season Financial Reconciliation", COLOR_BLACK, 22, true));
        sb.append(startTable());
        sb.append(tableHeaderRow(Arrays.asList("Reconciliation Account Item", "Audited Grand Total")));
        sb.append(tableRow(Arrays.asList("Total Deliveries Recorded Across All Members", String.valueOf(deliveries.size())), false, false, -1));
        sb.append(tableRow(Arrays.asList("Total Crop Biomass Delivered Across All Crops", String.format("%,.1f kg", totalKg)), true, false, -1));
        sb.append(tableRow(Arrays.asList("Total Gross Produce Valuation", String.format("%,.2f MUR", totalGross)), false, false, -1));
        sb.append(tableRow(Arrays.asList("Total Cooperative Commission Retained (5%)", String.format("%,.2f MUR", totalCommission)), true, false, -1));
        sb.append(tableRow(Arrays.asList("Total Road Transport Levies Deducted (2.00 MUR/kg)", String.format("%,.2f MUR", totalTransport)), false, false, -1));
        sb.append(tableRow(Arrays.asList("TOTAL NET DISBURSEMENTS TO ALL MEMBERS", String.format("%,.2f MUR", totalNet)), false, true, 1));
        sb.append(endTable());

        // Top 5 Deliveries Table
        sb.append(pHeading("Top Five Deliveries by Net Value", COLOR_BLACK, 22, true));
        List<Delivery> sorted = new ArrayList<>(deliveries);
        sorted.sort((d1, d2) -> Double.compare(d2.getNetPayable(), d1.getNetPayable()));

        sb.append(startTable());
        sb.append(tableHeaderRow(Arrays.asList("Rank", "Slip ID", "Member ID", "Crop", "Mass (kg)", "Grade", "Net Payable (MUR)")));
        int limit = Math.min(5, sorted.size());
        for (int i = 0; i < limit; i++) {
            Delivery d = sorted.get(i);
            sb.append(tableRow(Arrays.asList(
                    String.valueOf(i + 1),
                    d.getDeliveryId(),
                    d.getMemberId(),
                    d.getProduceCode(),
                    String.format("%.1f", d.getMass()),
                    d.getGradeLetter(),
                    String.format("%,.2f", d.getNetPayable())
            ), i % 2 == 1, false, 6));
        }
        sb.append(endTable());

        // Weekly Volume Matrix Table
        sb.append(pHeading("Weekly Produce Volume Matrix (kg)", COLOR_BLACK, 22, true));
        sb.append(startTable());
        sb.append(tableHeaderRow(Arrays.asList("Week", "Maize (MZE)", "Beans (BNS)", "Potatoes (POT)", "Tea (TEA)", "Week Total (kg)")));
        for (int w = 0; w < weeklyVolume.length; w++) {
            double wTotal = weeklyVolume[w][0] + weeklyVolume[w][1] + weeklyVolume[w][2] + weeklyVolume[w][3];
            sb.append(tableRow(Arrays.asList(
                    String.format("Week %02d", w + 1),
                    String.format("%.1f", weeklyVolume[w][0]),
                    String.format("%.1f", weeklyVolume[w][1]),
                    String.format("%.1f", weeklyVolume[w][2]),
                    String.format("%.1f", weeklyVolume[w][3]),
                    String.format("%,.1f", wTotal)
            ), w % 2 == 1, false, -1));
        }
        sb.append(endTable());
    }

    // --- OpenXML Formatting Helpers ---

    private static String pHeading(String text, String colorHex, int sizeHalfPt, boolean bold) {
        return "<w:p>" +
                "<w:pPr><w:spacing w:before=\"240\" w:after=\"120\"/></w:pPr>" +
                "<w:r><w:rPr>" +
                (bold ? "<w:b/>" : "") +
                "<w:color w:val=\"" + colorHex + "\"/>" +
                "<w:sz w:val=\"" + sizeHalfPt + "\"/>" +
                "<w:rFonts w:ascii=\"Calibri\" w:hAnsi=\"Calibri\"/>" +
                "</w:rPr><w:t>" + escapeXml(text) + "</w:t></w:r>" +
                "</w:p>";
    }

    private static String pText(String text) {
        return "<w:p>" +
                "<w:pPr><w:spacing w:after=\"120\"/></w:pPr>" +
                "<w:r><w:rPr><w:color w:val=\"" + COLOR_BLACK + "\"/><w:sz w:val=\"22\"/><w:rFonts w:ascii=\"Calibri\" w:hAnsi=\"Calibri\"/></w:rPr>" +
                "<w:t>" + escapeXml(text) + "</w:t></w:r>" +
                "</w:p>";
    }

    private static String pSpacing(int spaceDxa) {
        return "<w:p><w:pPr><w:spacing w:before=\"" + spaceDxa + "\"/></w:pPr></w:p>";
    }

    private static String pDivider() {
        return "<w:p><w:pPr><w:pBdr><w:bottom w:val=\"single\" w:sz=\"12\" w:space=\"4\" w:color=\"" + COLOR_BLACK + "\"/></w:pBdr>" +
                "<w:spacing w:after=\"200\"/></w:pPr></w:p>";
    }

    private static String pageBreak() {
        return "<w:p><w:r><w:br w:type=\"page\"/></w:r></w:p>";
    }

    private static String startTable() {
        return "<w:tbl>" +
                "<w:tblPr>" +
                "<w:tblW w:w=\"9300\" w:type=\"dxa\"/>" +
                "<w:tblBorders>" +
                "<w:top w:val=\"single\" w:sz=\"4\" w:space=\"0\" w:color=\"" + BORDER_COLOR + "\"/>" +
                "<w:left w:val=\"single\" w:sz=\"4\" w:space=\"0\" w:color=\"" + BORDER_COLOR + "\"/>" +
                "<w:bottom w:val=\"single\" w:sz=\"4\" w:space=\"0\" w:color=\"" + BORDER_COLOR + "\"/>" +
                "<w:right w:val=\"single\" w:sz=\"4\" w:space=\"0\" w:color=\"" + BORDER_COLOR + "\"/>" +
                "<w:insideH w:val=\"single\" w:sz=\"4\" w:space=\"0\" w:color=\"" + BORDER_COLOR + "\"/>" +
                "<w:insideV w:val=\"none\"/>" +
                "</w:tblBorders>" +
                "</w:tblPr>";
    }

    private static String endTable() {
        return "</w:tbl><w:p><w:pPr><w:spacing w:after=\"160\"/></w:pPr></w:p>";
    }

    private static String tableHeaderRow(List<String> headers) {
        StringBuilder sb = new StringBuilder("<w:tr><w:trPr><w:tblHeader/></w:trPr>");
        for (String h : headers) {
            sb.append("<w:tc>")
                    .append("<w:tcPr>")
                    .append("<w:shd w:val=\"clear\" w:color=\"auto\" w:fill=\"").append(BG_HEADER).append("\"/>")
                    .append("<w:tcMar><w:top w:w=\"120\" w:type=\"dxa\"/><w:bottom w:w=\"120\" w:type=\"dxa\"/><w:left w:w=\"100\" w:type=\"dxa\"/><w:right w:w=\"100\" w:type=\"dxa\"/></w:tcMar>")
                    .append("</w:tcPr>")
                    .append("<w:p><w:pPr><w:jc w:val=\"center\"/></w:pPr>")
                    .append("<w:r><w:rPr><w:b/><w:color w:val=\"FFFFFF\"/><w:sz w:val=\"19\"/><w:rFonts w:ascii=\"Calibri\" w:hAnsi=\"Calibri\"/></w:rPr>")
                    .append("<w:t>").append(escapeXml(h)).append("</w:t></w:r></w:p>")
                    .append("</w:tc>");
        }
        sb.append("</w:tr>");
        return sb.toString();
    }

    private static String tableRow(List<String> cells, boolean isAlt, boolean isSubtotal, int boldColIndex) {
        StringBuilder sb = new StringBuilder("<w:tr>");
        String bg = isSubtotal ? BG_SUBTOTAL : (isAlt ? BG_ALT : "FFFFFF");

        for (int i = 0; i < cells.size(); i++) {
            String cell = cells.get(i);
            boolean isBold = isSubtotal || (i == boldColIndex);
            sb.append("<w:tc>")
                    .append("<w:tcPr>")
                    .append("<w:shd w:val=\"clear\" w:color=\"auto\" w:fill=\"").append(bg).append("\"/>")
                    .append("<w:tcMar><w:top w:w=\"100\" w:type=\"dxa\"/><w:bottom w:w=\"100\" w:type=\"dxa\"/><w:left w:w=\"100\" w:type=\"dxa\"/><w:right w:w=\"100\" w:type=\"dxa\"/></w:tcMar>")
                    .append("</w:tcPr>")
                    .append("<w:p>")
                    .append("<w:r><w:rPr>")
                    .append(isBold ? "<w:b/>" : "")
                    .append("<w:color w:val=\"000000\"/><w:sz w:val=\"19\"/><w:rFonts w:ascii=\"Calibri\" w:hAnsi=\"Calibri\"/>")
                    .append("</w:rPr><w:t>").append(escapeXml(cell)).append("</w:t></w:r></w:p>")
                    .append("</w:tc>");
        }
        sb.append("</w:tr>");
        return sb.toString();
    }

    private static String escapeXml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }

    // --- Core Zip Package Metadata ---

    private static void addZipEntry(ZipOutputStream zos, String name, byte[] data) throws IOException {
        ZipEntry entry = new ZipEntry(name);
        zos.putNextEntry(entry);
        zos.write(data);
        zos.closeEntry();
    }

    private static byte[] getContentTypesXml() {
        return ("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n" +
                "<Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\">\n" +
                "  <Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/>\n" +
                "  <Default Extension=\"xml\" ContentType=\"application/xml\"/>\n" +
                "  <Override PartName=\"/word/document.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml\"/>\n" +
                "</Types>").getBytes(StandardCharsets.UTF_8);
    }

    private static byte[] getRootRelsXml() {
        return ("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n" +
                "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">\n" +
                "  <Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument\" Target=\"word/document.xml\"/>\n" +
                "</Relationships>").getBytes(StandardCharsets.UTF_8);
    }

    private static byte[] getDocRelsXml() {
        return ("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n" +
                "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\"/>").getBytes(StandardCharsets.UTF_8);
    }

    private static String buildDocumentXml(String bodyContent) {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n" +
                "<w:document xmlns:w=\"http://schemas.openxmlformats.org/wordprocessingml/2006/main\">\n" +
                "  <w:body>\n" + bodyContent + "\n" +
                "    <w:sectPr>\n" +
                "      <w:pgSz w:w=\"11906\" w:h=\"16838\"/>\n" + // A4 page size
                "      <w:pgMar w:top=\"1440\" w:right=\"1440\" w:bottom=\"1440\" w:left=\"1440\"/>\n" + // 1-inch margins
                "    </w:sectPr>\n" +
                "  </w:body>\n" +
                "</w:document>";
    }
}