package com.umahhewika.util;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Generator PDF 1.4 mandiri (tanpa library eksternal) untuk mengekspor Laporan Keuangan
 * ke file .pdf langsung pada direktori yang dipilih Owner.
 */
public final class PdfLaporanExporter {

    private static final float PAGE_WIDTH = 595.0f;
    private static final float PAGE_HEIGHT = 842.0f;
    private static final float MARGIN_X = 40.0f;
    private static final float CONTENT_WIDTH = PAGE_WIDTH - (MARGIN_X * 2);
    private static final float BOTTOM_LIMIT_Y = 785.0f;

    public record KartuRingkasanPdf(String judul, String nilai, String keterangan) {}

    public record RingkasanBulananPdf(String bulan, BigDecimal pendapatan, BigDecimal pengeluaran, BigDecimal labaBersih) {}

    public record BarisTransaksiPdf(String tanggal, String keterangan, String kategori,
                                    BigDecimal nominal, boolean pemasukan, String status) {}

    private PdfLaporanExporter() {
    }

    public static void simpanLaporanKeuangan(
            File fileTujuan,
            String namaOwner,
            String namaPeriode,
            String infoTipeTerlaris,
            List<KartuRingkasanPdf> ringkasanKpi,
            List<RingkasanBulananPdf> ringkasanBulanan,
            List<BarisTransaksiPdf> daftarTransaksi
    ) throws IOException {
        if (fileTujuan == null) {
            throw new IllegalArgumentException("File tujuan PDF tidak valid.");
        }
        if (fileTujuan.getParentFile() != null && !fileTujuan.getParentFile().exists()) {
            fileTujuan.getParentFile().mkdirs();
        }

        NumberFormat rupiah = NumberFormat.getCurrencyInstance(Locale.of("id", "ID"));
        rupiah.setMaximumFractionDigits(0);
        DateTimeFormatter fmtCetak = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", Locale.of("id", "ID"));

        List<StringBuilder> halamanStreams = new ArrayList<>();
        StringBuilder stream = new StringBuilder();
        halamanStreams.add(stream);

        float y = 36.0f;

        // 1. Header Dokumen
        fillRect(stream, MARGIN_X, y, CONTENT_WIDTH, 66.0f, 0.357f, 0.227f, 0.157f); // #5B3A28
        drawText(stream, "F2", 18.0f, MARGIN_X + 18.0f, y + 26.0f, 1.0f, 1.0f, 1.0f, "UMAH HEWIKA HOMESTAY");
        drawText(stream, "F1", 11.5f, MARGIN_X + 18.0f, y + 44.0f, 0.969f, 0.953f, 0.914f,
                "Laporan Keuangan | Periode: " + aman(namaPeriode, "-"));
        String metaKanan = "Dicetak: " + LocalDateTime.now().format(fmtCetak);
        drawText(stream, "F1", 9.0f, MARGIN_X + CONTENT_WIDTH - 155.0f, y + 25.0f, 0.969f, 0.953f, 0.914f, metaKanan);
        drawText(stream, "F1", 9.0f, MARGIN_X + CONTENT_WIDTH - 155.0f, y + 41.0f, 0.969f, 0.953f, 0.914f,
                "Oleh: " + potong(aman(namaOwner, "Owner"), 26));
        y += 84.0f;

        // 2. Kartu Ringkasan KPI (2 kolom x 2 baris atau 4 kolom sejajar)
        if (ringkasanKpi != null && !ringkasanKpi.isEmpty()) {
            drawText(stream, "F2", 11.5f, MARGIN_X, y, 0.239f, 0.200f, 0.169f, "Ringkasan Kinerja Keuangan");
            y += 10.0f;

            int cols = Math.min(4, ringkasanKpi.size());
            float gap = 8.0f;
            float cardW = (CONTENT_WIDTH - (gap * (cols - 1))) / cols;
            float cardH = 58.0f;

            for (int i = 0; i < ringkasanKpi.size(); i++) {
                int col = i % cols;
                int row = i / cols;
                float cx = MARGIN_X + col * (cardW + gap);
                float cy = y + row * (cardH + gap);

                fillRect(stream, cx, cy, cardW, cardH, 0.980f, 0.965f, 0.941f); // #FAF6F0
                strokeRect(stream, cx, cy, cardW, cardH, 0.902f, 0.843f, 0.765f, 0.7f);
                KartuRingkasanPdf kpi = ringkasanKpi.get(i);
                drawText(stream, "F1", 8.5f, cx + 8.0f, cy + 16.0f, 0.478f, 0.447f, 0.412f, potong(kpi.judul(), 22));
                drawText(stream, "F2", 12.5f, cx + 8.0f, cy + 34.0f, 0.239f, 0.200f, 0.169f, potong(kpi.nilai(), 18));
                drawText(stream, "F1", 7.8f, cx + 8.0f, cy + 49.0f, 0.275f, 0.412f, 0.282f, potong(kpi.keterangan(), 24));
            }
            int totalBarisKpi = (ringkasanKpi.size() + cols - 1) / cols;
            y += totalBarisKpi * (cardH + gap) + 10.0f;
        }

        if (infoTipeTerlaris != null && !infoTipeTerlaris.isBlank()) {
            drawText(stream, "F2", 9.5f, MARGIN_X, y, 0.275f, 0.412f, 0.282f,
                    aman(infoTipeTerlaris.replaceFirst("^[•\\-\\s]+", ""), "-"));
            y += 18.0f;
        }

        // 3. Ringkasan Bulanan (dari grafik pendapatan vs estimasi perawatan)
        if (ringkasanBulanan != null && !ringkasanBulanan.isEmpty()) {
            drawText(stream, "F2", 11.5f, MARGIN_X, y, 0.239f, 0.200f, 0.169f, "Ringkasan Bulanan");
            y += 8.0f;

            float[] lebarBulan = {105.0f, 136.0f, 136.0f, 138.0f};
            String[] headerBulan = {"Bulan", "Pendapatan", "Est. Perawatan", "Selisih Bersih"};
            y = gambarHeaderTabel(stream, y, lebarBulan, headerBulan);

            for (int i = 0; i < ringkasanBulanan.size(); i++) {
                if (y + 20.0f > BOTTOM_LIMIT_Y) {
                    stream = buatHalamanBaru(halamanStreams);
                    y = 42.0f;
                    y = gambarHeaderTabel(stream, y, lebarBulan, headerBulan);
                }
                RingkasanBulananPdf b = ringkasanBulanan.get(i);
                if (i % 2 == 1) {
                    fillRect(stream, MARGIN_X, y, CONTENT_WIDTH, 19.0f, 0.985f, 0.976f, 0.962f);
                }
                drawText(stream, "F1", 9.0f, MARGIN_X + 8.0f, y + 13.0f, 0.239f, 0.200f, 0.169f, potong(b.bulan(), 16));
                drawText(stream, "F1", 9.0f, MARGIN_X + lebarBulan[0] + 8.0f, y + 13.0f, 0.180f, 0.490f, 0.196f,
                        formatUangPdf(rupiah, b.pendapatan()));
                drawText(stream, "F1", 9.0f, MARGIN_X + lebarBulan[0] + lebarBulan[1] + 8.0f, y + 13.0f, 0.549f, 0.310f, 0.196f,
                        formatUangPdf(rupiah, b.pengeluaran()));
                drawText(stream, "F2", 9.0f, MARGIN_X + lebarBulan[0] + lebarBulan[1] + lebarBulan[2] + 8.0f, y + 13.0f,
                        0.239f, 0.200f, 0.169f, formatUangPdf(rupiah, b.labaBersih()));
                drawLine(stream, MARGIN_X, y + 19.0f, MARGIN_X + CONTENT_WIDTH, y + 19.0f, 0.93f, 0.90f, 0.86f, 0.5f);
                y += 19.0f;
            }
            y += 20.0f;
        }

        // 4. Daftar Transaksi Detail
        if (y + 60.0f > BOTTOM_LIMIT_Y) {
            stream = buatHalamanBaru(halamanStreams);
            y = 42.0f;
        }
        drawText(stream, "F2", 11.5f, MARGIN_X, y, 0.239f, 0.200f, 0.169f,
                "Daftar Transaksi (" + (daftarTransaksi != null ? daftarTransaksi.size() : 0) + " entri)");
        y += 8.0f;

        float[] lebarTx = {70.0f, 185.0f, 85.0f, 110.0f, 65.0f};
        String[] headerTx = {"Tanggal", "Keterangan", "Kategori", "Nominal", "Status"};
        y = gambarHeaderTabel(stream, y, lebarTx, headerTx);

        if (daftarTransaksi == null || daftarTransaksi.isEmpty()) {
            drawText(stream, "F1", 9.5f, MARGIN_X + 8.0f, y + 16.0f, 0.55f, 0.51f, 0.47f,
                    "Tidak ada data transaksi pada periode yang dipilih.");
        } else {
            for (int i = 0; i < daftarTransaksi.size(); i++) {
                if (y + 20.0f > BOTTOM_LIMIT_Y) {
                    stream = buatHalamanBaru(halamanStreams);
                    y = 42.0f;
                    drawText(stream, "F2", 10.0f, MARGIN_X, y, 0.239f, 0.200f, 0.169f,
                            "Daftar Transaksi (Lanjutan)");
                    y += 8.0f;
                    y = gambarHeaderTabel(stream, y, lebarTx, headerTx);
                }

                BarisTransaksiPdf tx = daftarTransaksi.get(i);
                if (i % 2 == 1) {
                    fillRect(stream, MARGIN_X, y, CONTENT_WIDTH, 19.0f, 0.985f, 0.976f, 0.962f);
                }
                float x0 = MARGIN_X;
                drawText(stream, "F1", 8.8f, x0 + 6.0f, y + 13.0f, 0.239f, 0.200f, 0.169f, potong(tx.tanggal(), 12));
                x0 += lebarTx[0];
                drawText(stream, "F1", 8.8f, x0 + 6.0f, y + 13.0f, 0.239f, 0.200f, 0.169f, potong(tx.keterangan(), 34));
                x0 += lebarTx[1];
                drawText(stream, "F1", 8.8f, x0 + 6.0f, y + 13.0f, 0.361f, 0.333f, 0.302f, potong(tx.kategori(), 15));
                x0 += lebarTx[2];
                String tanda = tx.pemasukan() ? "+ " : "- ";
                float rNom = tx.pemasukan() ? 0.180f : 0.639f;
                float gNom = tx.pemasukan() ? 0.490f : 0.251f;
                float bNom = tx.pemasukan() ? 0.196f : 0.184f;
                drawText(stream, "F2", 8.8f, x0 + 6.0f, y + 13.0f, rNom, gNom, bNom,
                        potong(tanda + formatUangPdf(rupiah, tx.nominal()), 21));
                x0 += lebarTx[3];
                drawText(stream, "F1", 8.8f, x0 + 6.0f, y + 13.0f, 0.239f, 0.200f, 0.169f, potong(tx.status(), 12));

                drawLine(stream, MARGIN_X, y + 19.0f, MARGIN_X + CONTENT_WIDTH, y + 19.0f, 0.93f, 0.90f, 0.86f, 0.5f);
                y += 19.0f;
            }
        }

        // Tambahkan footer nomor halaman ke semua halaman
        int totalHalaman = halamanStreams.size();
        for (int p = 0; p < totalHalaman; p++) {
            StringBuilder s = halamanStreams.get(p);
            drawLine(s, MARGIN_X, 804.0f, MARGIN_X + CONTENT_WIDTH, 804.0f, 0.88f, 0.84f, 0.79f, 0.6f);
            drawText(s, "F1", 8.0f, MARGIN_X, 817.0f, 0.52f, 0.48f, 0.44f,
                    "Umah Hewika Homestay - Dokumen Laporan Keuangan");
            drawText(s, "F1", 8.0f, PAGE_WIDTH - MARGIN_X - 75.0f, 817.0f, 0.52f, 0.48f, 0.44f,
                    "Halaman " + (p + 1) + " dari " + totalHalaman);
        }

        tulisBytePdf(fileTujuan, halamanStreams);
    }

    private static StringBuilder buatHalamanBaru(List<StringBuilder> halamanStreams) {
        StringBuilder baru = new StringBuilder();
        halamanStreams.add(baru);
        return baru;
    }

    private static float gambarHeaderTabel(StringBuilder stream, float yTop, float[] lebarKolom, String[] judul) {
        fillRect(stream, MARGIN_X, yTop, CONTENT_WIDTH, 22.0f, 0.965f, 0.937f, 0.902f); // #F6EFE6
        float x = MARGIN_X;
        for (int i = 0; i < judul.length; i++) {
            drawText(stream, "F2", 9.0f, x + 6.0f, yTop + 14.5f, 0.239f, 0.200f, 0.169f, judul[i]);
            x += lebarKolom[i];
        }
        drawLine(stream, MARGIN_X, yTop + 22.0f, MARGIN_X + CONTENT_WIDTH, yTop + 22.0f, 0.85f, 0.79f, 0.72f, 0.8f);
        return yTop + 22.0f;
    }

    private static void fillRect(StringBuilder s, float x, float yTop, float w, float h, float r, float g, float b) {
        float yPdf = PAGE_HEIGHT - yTop - h;
        s.append(String.format(Locale.US, "%.3f %.3f %.3f rg %.2f %.2f %.2f %.2f re f\n", r, g, b, x, yPdf, w, h));
    }

    private static void strokeRect(StringBuilder s, float x, float yTop, float w, float h,
                                   float r, float g, float b, float lineW) {
        float yPdf = PAGE_HEIGHT - yTop - h;
        s.append(String.format(Locale.US, "%.2f w %.3f %.3f %.3f RG %.2f %.2f %.2f %.2f re S\n",
                lineW, r, g, b, x, yPdf, w, h));
    }

    private static void drawLine(StringBuilder s, float x1, float yTop1, float x2, float yTop2,
                                 float r, float g, float b, float lineW) {
        float y1 = PAGE_HEIGHT - yTop1;
        float y2 = PAGE_HEIGHT - yTop2;
        s.append(String.format(Locale.US, "%.2f w %.3f %.3f %.3f RG %.2f %.2f m %.2f %.2f l S\n",
                lineW, r, g, b, x1, y1, x2, y2));
    }

    private static void drawText(StringBuilder s, String font, float size, float x, float yTopBaseline,
                                 float r, float g, float b, String text) {
        float yPdf = PAGE_HEIGHT - yTopBaseline;
        s.append(String.format(Locale.US, "BT /%s %.1f Tf %.3f %.3f %.3f rg %.2f %.2f Td (%s) Tj ET\n",
                font, size, r, g, b, x, yPdf, escapePdfText(text)));
    }

    private static String escapePdfText(String text) {
        String bersih = normalisasiWinAnsi(text);
        StringBuilder out = new StringBuilder(bersih.length() + 8);
        for (int i = 0; i < bersih.length(); i++) {
            char c = bersih.charAt(i);
            if (c == '\\' || c == '(' || c == ')') {
                out.append('\\').append(c);
            } else if (c >= 32 && c <= 255) {
                out.append(c);
            } else {
                out.append(' ');
            }
        }
        return out.toString();
    }

    private static String normalisasiWinAnsi(String text) {
        if (text == null) {
            return "";
        }
        return text
                .replace('\u00A0', ' ')
                .replace("·", "|")
                .replace("•", "-")
                .replace("−", "-")
                .replace("–", "-")
                .replace("—", "-")
                .replace("↑", "+")
                .replace("↓", "-");
    }

    private static String aman(String text, String fallback) {
        return text != null && !text.isBlank() ? text.trim() : fallback;
    }

    private static String potong(String text, int maxLen) {
        String t = normalisasiWinAnsi(aman(text, "-"));
        if (t.length() <= maxLen) {
            return t;
        }
        return t.substring(0, Math.max(0, maxLen - 3)) + "...";
    }

    private static String formatUangPdf(NumberFormat rupiah, BigDecimal nominal) {
        if (nominal == null) {
            return "Rp 0";
        }
        return normalisasiWinAnsi(rupiah.format(nominal));
    }

    private static void tulisBytePdf(File fileTujuan, List<StringBuilder> halamanStreams) throws IOException {
        ByteArrayOutputStream pdf = new ByteArrayOutputStream();
        List<Integer> offsets = new ArrayList<>();

        writeAscii(pdf, "%PDF-1.4\n");

        // Objek 1: Catalog
        offsets.add(pdf.size());
        writeAscii(pdf, "1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n");

        // Objek 2: Pages (diisi daftar kids)
        int objFontRegular = 3;
        int objFontBold = 4;
        int firstPageObj = 5;
        StringBuilder kids = new StringBuilder();
        for (int i = 0; i < halamanStreams.size(); i++) {
            int pageObjNum = firstPageObj + (i * 2);
            if (i > 0) {
                kids.append(' ');
            }
            kids.append(pageObjNum).append(" 0 R");
        }
        offsets.add(pdf.size());
        writeAscii(pdf, "2 0 obj\n<< /Type /Pages /Kids [" + kids + "] /Count " + halamanStreams.size() + " >>\nendobj\n");

        // Objek 3 & 4: Font Helvetica Regular & Bold (WinAnsiEncoding)
        offsets.add(pdf.size());
        writeAscii(pdf, objFontRegular + " 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding /WinAnsiEncoding >>\nendobj\n");
        offsets.add(pdf.size());
        writeAscii(pdf, objFontBold + " 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold /Encoding /WinAnsiEncoding >>\nendobj\n");

        // Objek Halaman + Konten
        for (int i = 0; i < halamanStreams.size(); i++) {
            int pageObjNum = firstPageObj + (i * 2);
            int contentObjNum = pageObjNum + 1;
            byte[] streamBytes = halamanStreams.get(i).toString().getBytes(StandardCharsets.ISO_8859_1);

            offsets.add(pdf.size());
            writeAscii(pdf, pageObjNum + " 0 obj\n<< /Type /Page /Parent 2 0 R "
                    + "/MediaBox [0 0 595 842] "
                    + "/Resources << /Font << /F1 " + objFontRegular + " 0 R /F2 " + objFontBold + " 0 R >> >> "
                    + "/Contents " + contentObjNum + " 0 R >>\nendobj\n");

            offsets.add(pdf.size());
            writeAscii(pdf, contentObjNum + " 0 obj\n<< /Length " + streamBytes.length + " >>\nstream\n");
            pdf.write(streamBytes);
            writeAscii(pdf, "endstream\nendobj\n");
        }

        int xrefStart = pdf.size();
        int totalObjects = offsets.size() + 1;
        writeAscii(pdf, "xref\n0 " + totalObjects + "\n");
        writeAscii(pdf, "0000000000 65535 f \n");
        for (int offset : offsets) {
            writeAscii(pdf, String.format(Locale.US, "%010d 00000 n \n", offset));
        }
        writeAscii(pdf, "trailer\n<< /Size " + totalObjects + " /Root 1 0 R >>\n");
        writeAscii(pdf, "startxref\n" + xrefStart + "\n%%EOF\n");

        try (FileOutputStream fos = new FileOutputStream(fileTujuan)) {
            pdf.writeTo(fos);
        }
    }

    private static void writeAscii(ByteArrayOutputStream out, String text) throws IOException {
        out.write(text.getBytes(StandardCharsets.ISO_8859_1));
    }
}
