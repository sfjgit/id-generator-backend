package com.sfj.visiting_card_generator.service;

import com.sfj.visiting_card_generator.model.EmployeeData;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;

@Service
public class ImageGeneratorService {

    public String generateCard(EmployeeData employee) {

        try {

            System.out.println("Starting generation for: "
                    + employee.getName());

            // FRONT TEMPLATE
            File frontTemplate = new File(
                    "src/main/resources/cards/front.png");

            BufferedImage frontImage =
                    ImageIO.read(frontTemplate);

            System.out.println("Front Template Loaded");

            Graphics2D g =
                    frontImage.createGraphics();

            g.setRenderingHint(
                    RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            g.setColor(Color.BLACK);

            int rightBoundary = 950;

            // ==========================
            // NAME
            // ==========================
            Font nameFont =
                    new Font(
                            "Times New Roman",
                            Font.BOLD,
                            26);

            g.setFont(nameFont);

            FontMetrics fm =
                    g.getFontMetrics();

            int nameX =
                    rightBoundary -
                            fm.stringWidth(
                                    employee.getName());

            g.drawString(
                    employee.getName(),
                    nameX,
                    281);

            // ==========================
            // DESIGNATION
            // ==========================
            Font designationFont =
                    new Font(
                            "Times New Roman",
                            Font.PLAIN,
                            26);

            g.setFont(designationFont);

            fm = g.getFontMetrics();

            int designationX =
                    rightBoundary -
                            fm.stringWidth(
                                    employee.getDesignation());

            g.drawString(
                    employee.getDesignation(),
                    designationX,
                    315);

            // ==========================
            // MOBILE
            // ==========================
            Font mobileFont =
                    new Font(
                            "Times New Roman",
                            Font.BOLD,
                            26);

            g.setFont(mobileFont);

            String mobile =
                    "+91 " + employee.getMobile();

            fm = g.getFontMetrics();

            int mobileX =
                    rightBoundary -
                            fm.stringWidth(
                                    mobile);

            g.drawString(
                    mobile,
                    mobileX,
                    349);

            // ==========================
            // EMAIL
            // ==========================
            Font emailFont =
                    new Font(
                            "Times New Roman",
                            Font.PLAIN,
                            26);

            g.setFont(emailFont);

            fm = g.getFontMetrics();

            int emailX =
                    rightBoundary -
                            fm.stringWidth(
                                    employee.getEmail());

            g.drawString(
                    employee.getEmail(),
                    emailX,
                    385);

            g.dispose();

            // ==========================
            // OUTPUT FOLDER
            // ==========================
            File outputDir =
                    new File("generated");

            if (!outputDir.exists()) {
                outputDir.mkdirs();
            }

            String employeeName =
                    employee.getName()
                            .replace(" ", "_");

            // ==========================
            // SAVE FRONT
            // ==========================
            File frontOutput =
                    new File(
                            outputDir,
                            employeeName + "_front.png");

            ImageIO.write(
                    frontImage,
                    "png",
                    frontOutput);

            System.out.println(
                    "Front Saved : "
                            + frontOutput.getAbsolutePath());

            // ==========================
            // GENERATE BACK
            // ==========================
            File backTemplate =
                    new File(
                            "src/main/resources/cards/back.png");

            BufferedImage backImage =
                    ImageIO.read(backTemplate);

            File backOutput =
                    new File(
                            outputDir,
                            employeeName + "_back.png");

            ImageIO.write(
                    backImage,
                    "png",
                    backOutput);

            System.out.println(
                    "Back Saved : "
                            + backOutput.getAbsolutePath());

            return frontOutput.getAbsolutePath();

        } catch (Exception e) {

            e.printStackTrace();

            return null;
        }
    }
}