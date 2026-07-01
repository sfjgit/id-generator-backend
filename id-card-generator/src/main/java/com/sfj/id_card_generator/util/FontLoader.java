package com.sfj.id_card_generator.util;

import java.awt.Font;
import java.io.InputStream;

public class FontLoader {

    public static Font loadFont(String path, float size) {

        try {

            InputStream inputStream = FontLoader.class
                    .getClassLoader()
                    .getResourceAsStream(path);

            Font font = Font.createFont(
                    Font.TRUETYPE_FONT,
                    inputStream);

            return font.deriveFont(size);

        } catch (Exception e) {

            throw new RuntimeException(
                    "Unable to load font: " + path,
                    e);
        }
    }
}