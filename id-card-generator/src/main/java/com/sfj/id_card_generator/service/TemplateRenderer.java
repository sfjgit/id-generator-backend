package com.sfj.id_card_generator.service;

import com.sfj.id_card_generator.dto.GenerateCardRequest;
import com.sfj.id_card_generator.util.FontLoader;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.geom.RoundRectangle2D;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.InputStream;
import java.util.Base64;

@Service
public class TemplateRenderer {

        public void generateEmployeeCard(
                        GenerateCardRequest request) {

                try {

                        generateFrontCard(request);

                        generateBackCard(request);

                } catch (Exception e) {

                        throw new RuntimeException(e);
                }
        }

        private void generateFrontCard(
                        GenerateCardRequest request)
                        throws Exception {

                InputStream templateStream = getClass()
                                .getClassLoader()
                                .getResourceAsStream(
                                                "card-templates/front-template.png");

                BufferedImage card = ImageIO.read(templateStream);

                Graphics2D g = card.createGraphics();

                g.setRenderingHint(
                                RenderingHints.KEY_ANTIALIASING,
                                RenderingHints.VALUE_ANTIALIAS_ON);

                String base64 = request.getCroppedImage()
                                .split(",")[1];

                byte[] imageBytes = Base64.getDecoder()
                                .decode(base64);

                BufferedImage photo = ImageIO.read(
                                new ByteArrayInputStream(
                                                imageBytes));

                Shape oldClip = g.getClip();

                RoundRectangle2D roundedRectangle = new RoundRectangle2D.Double(
                                156,
                                248,
                                580,
                                674,
                                80,
                                80);

                g.setClip(
                                roundedRectangle);

                g.drawImage(
                                photo,
                                156,
                                248,
                                580,
                                674,
                                null);

                g.setClip(oldClip);

                Font nameFont = FontLoader.loadFont(
                                "fonts/NeueMontreal-Bold.otf",
                                70f);

                Font designationFont = FontLoader.loadFont(
                                "fonts/NeueMontreal-Bold.otf",
                                40f);

                Font idFont = FontLoader.loadFont(
                                "fonts/Poppins-Medium.ttf",
                                26f);

                drawCenteredText(
                                g,
                                request.getEmployeeName(),
                                nameFont,
                                Color.BLACK,
                                990,
                                card.getWidth());

                drawCenteredText(
                                g,
                                request.getDesignation(),
                                designationFont,
                                new Color(
                                                14,
                                                83,
                                                173),
                                1040,
                                card.getWidth());

                drawCenteredText(
                                g,
                                "ID No: "
                                                + request.getEmployeeId(),
                                idFont,
                                Color.BLACK,
                                1088,
                                card.getWidth());

                g.dispose();

                File outputFolder = new File(
                                "generated-cards");

                if (!outputFolder.exists()) {

                        outputFolder.mkdirs();
                }

                ImageIO.write(
                                card,
                                "png",
                                new File(
                                                outputFolder,
                                                "front-card.png"));
        }

        private void generateBackCard(
                        GenerateCardRequest request)
                        throws Exception {

                String templateName;

                if ("BSKILLING".equalsIgnoreCase(
                                request.getCompany())) {

                        templateName = "card-templates/back-bskilling.png";

                } else {

                        templateName = "card-templates/back-sfj.png";
                }

                InputStream templateStream = getClass()
                                .getClassLoader()
                                .getResourceAsStream(
                                                templateName);

                BufferedImage card = ImageIO.read(
                                templateStream);

                Graphics2D g = card.createGraphics();

                Font regularFont = FontLoader.loadFont(
                                "fonts/Poppins-Regular.ttf",
                                32f);

                Font bloodFont = FontLoader.loadFont(
                                "fonts/Poppins-Bold.ttf",
                                50f);

                g.setColor(
                                Color.BLACK);

                g.setFont(
                                regularFont);

                g.drawString(
                                request.getEmergencyName(),
                                220,
                                666);

                g.drawString(
                                request.getEmergencyRelation(),
                                220,
                                712);

                g.drawString(
                                request.getEmergencyContact(),
                                220,
                                758);

                g.setFont(
                                bloodFont);

                g.drawString(
                                request.getBloodGroup(),
                                705,
                                750);

                File outputFolder = new File(
                                "generated-cards");

                if (!outputFolder.exists()) {

                        outputFolder.mkdirs();
                }

                ImageIO.write(
                                card,
                                "png",
                                new File(
                                                outputFolder,
                                                "back-card.png"));
        }

        private void drawCenteredText(
                        Graphics2D g,
                        String text,
                        Font font,
                        Color color,
                        int y,
                        int cardWidth) {

                g.setFont(font);

                g.setColor(color);

                FontMetrics metrics = g.getFontMetrics(font);

                int x = (cardWidth
                                - metrics.stringWidth(text))
                                / 2;

                g.drawString(
                                text,
                                x,
                                y);
        }
}