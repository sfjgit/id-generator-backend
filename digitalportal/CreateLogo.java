import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import javax.imageio.ImageIO;
public class CreateLogo {
    public static void main(String[] args) throws Exception {
        int w = 200;
        int h = 200;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(Color.WHITE);
        g.fillOval(0, 0, w, h);
        g.setColor(Color.BLACK);
        Font font = new Font("Arial", Font.BOLD, 64);
        g.setFont(font);
        FontMetrics m = g.getFontMetrics();
        String text = "SFJ";
        int x = (w - m.stringWidth(text)) / 2;
        int y = (h - m.getHeight()) / 2 + m.getAscent();
        g.drawString(text, x, y);
        g.dispose();
        File out = new File('src/main/resources/static/images/SFJ -(White).png');
        out.getParentFile().mkdirs();
        ImageIO.write(img, "png", out);
    }
}
