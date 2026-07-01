package com.sfj.visiting_card_generator.service;

import com.itextpdf.text.Document;
import com.itextpdf.text.Image;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileOutputStream;

@Service
public class PdfService {

    public String generateEmployeePdf(String employeeName) {

        try {

            File generatedFolder =
                    new File("generated");

            File frontFile =
                    new File(
                            generatedFolder,
                            employeeName + "_front.png"
                    );

            File backFile =
                    new File(
                            generatedFolder,
                            employeeName + "_back.png"
                    );

            File pdfFile =
                    new File(
                            generatedFolder,
                            employeeName + ".pdf"
                    );

            Image frontImage =
                    Image.getInstance(
                            frontFile.getAbsolutePath()
                    );

            Rectangle frontSize =
                    new Rectangle(
                            frontImage.getWidth(),
                            frontImage.getHeight()
                    );

            Document document =
                    new Document(
                            frontSize,
                            0,
                            0,
                            0,
                            0
                    );

            PdfWriter.getInstance(
                    document,
                    new FileOutputStream(pdfFile)
            );

            document.open();

            frontImage.setAbsolutePosition(0, 0);

            frontImage.scaleAbsolute(
                    frontSize.getWidth(),
                    frontSize.getHeight()
            );

            document.add(frontImage);

            if (backFile.exists()) {

                Image backImage =
                        Image.getInstance(
                                backFile.getAbsolutePath()
                        );

                Rectangle backSize =
                        new Rectangle(
                                backImage.getWidth(),
                                backImage.getHeight()
                        );

                document.setPageSize(backSize);

                document.newPage();

                backImage.setAbsolutePosition(0, 0);

                backImage.scaleAbsolute(
                        backSize.getWidth(),
                        backSize.getHeight()
                );

                document.add(backImage);
            }

            document.close();

            System.out.println(
                    "PDF Generated : "
                            + pdfFile.getAbsolutePath()
            );

            return pdfFile.getName();

        } catch (Exception e) {

            e.printStackTrace();

            return null;
        }
    }
}