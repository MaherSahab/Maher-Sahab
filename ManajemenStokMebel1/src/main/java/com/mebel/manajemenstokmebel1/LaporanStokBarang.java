package com.mebel.manajemenstokmebel1;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.view.JasperViewer;

public class LaporanStokBarang {

    public static void main(String[] args) {
        try {
            Connection conn = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/db_meubel", "root", "");

            InputStream file = LaporanStokBarang.class
                    .getResourceAsStream("/reports/LaporanStokBarang.jrxml");

            if (file == null) {
                throw new Exception("File LaporanStokBarang.jrxml tidak ditemukan!");
            }

            JasperReport report = JasperCompileManager.compileReport(file);
            JasperPrint print = JasperFillManager.fillReport(report, null, conn);

            JasperViewer viewer = new JasperViewer(print, false);
            viewer.setTitle("Laporan Stok Barang");
            viewer.setVisible(true);

            file.close();
            conn.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
