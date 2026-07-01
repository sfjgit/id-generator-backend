package com.sfj.visiting_card_generator.service;

import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Service
public class ZipService {

    public String generateZip() {

        try {

            File generatedFolder =
                    new File("generated");

            File zipFile =
                    new File(
                            generatedFolder,
                            "visiting_cards.zip"
                    );

            if (zipFile.exists()) {
                zipFile.delete();
            }

            FileOutputStream fos =
                    new FileOutputStream(zipFile);

            ZipOutputStream zos =
                    new ZipOutputStream(fos);

            File[] files =
                    generatedFolder.listFiles();

            if (files != null) {

                for (File file : files) {

                    String fileName =
                            file.getName();

                    // Skip existing ZIP
                    if (fileName.equalsIgnoreCase(
                            "visiting_cards.zip")) {
                        continue;
                    }

                    // Only add PDFs
                    if (!fileName.toLowerCase()
                            .endsWith(".pdf")) {
                        continue;
                    }

                    FileInputStream fis =
                            new FileInputStream(file);

                    ZipEntry zipEntry =
                            new ZipEntry(fileName);

                    zos.putNextEntry(zipEntry);

                    byte[] buffer =
                            new byte[1024];

                    int length;

                    while ((length =
                            fis.read(buffer)) > 0) {

                        zos.write(
                                buffer,
                                0,
                                length
                        );
                    }

                    zos.closeEntry();

                    fis.close();
                }
            }

            zos.close();
            fos.close();

            System.out.println(
                    "ZIP Generated : "
                            + zipFile.getAbsolutePath()
            );

            return zipFile.getName();

        } catch (Exception e) {

            e.printStackTrace();

            return null;
        }
    }
}