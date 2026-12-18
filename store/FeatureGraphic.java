// Generates the Google Play feature graphics (1024x500), English and French.
// Run from the project root:
//   java store/FeatureGraphic.java shared/src/commonMain/composeResources/drawable/logo_made_in_burundi.png store
// Edit the texts in main() to change the tagline. Needs the "Liberation Sans" font (or change the font name).
import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.File;

public class FeatureGraphic {
    static final Color GREEN = new Color(0x0E7A25), GREEN_DARK = new Color(0x0A5C1C), RED = new Color(0xCE1126);

    public static void main(String[] a) throws Exception {
        BufferedImage logo = trim(ImageIO.read(new File(a[0])));
        String out = a[1];
        render(logo, out + "/feature-graphic-en.png",
            new String[]{"Buy local.", "Pay on delivery."},
            "Products from Burundian manufacturers");
        render(logo, out + "/feature-graphic-fr.png",
            new String[]{"Achetez local.", "Payez à la livraison."},
            "Produits des fabricants burundais");
    }

    static BufferedImage trim(BufferedImage s) {
        int x0 = s.getWidth(), y0 = s.getHeight(), x1 = 0, y1 = 0;
        for (int y = 0; y < s.getHeight(); y++) for (int x = 0; x < s.getWidth(); x++) {
            int p = s.getRGB(x, y), al = p >>> 24, r = (p >> 16) & 255, g = (p >> 8) & 255, b = p & 255;
            if (al > 24 && !(r > 235 && g > 235 && b > 235)) { x0 = Math.min(x0, x); y0 = Math.min(y0, y); x1 = Math.max(x1, x); y1 = Math.max(y1, y); }
        }
        return s.getSubimage(x0, y0, x1 - x0 + 1, y1 - y0 + 1);
    }

    static void render(BufferedImage logo, String path, String[] headline, String sub) throws Exception {
        int W = 1024, H = 500;
        BufferedImage img = new BufferedImage(W, H, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);

        g.setColor(Color.WHITE);
        g.fillRect(0, 0, W, H);

        // Green panel on the right with a slanted edge, red accent stripe along the edge.
        int top = 540, bottom = 460;
        Path2D panel = new Path2D.Double();
        panel.moveTo(top, 0); panel.lineTo(W, 0); panel.lineTo(W, H); panel.lineTo(bottom, H); panel.closePath();
        g.setPaint(new GradientPaint(top, 0, GREEN, W, H, GREEN_DARK));
        g.fill(panel);
        Path2D stripe = new Path2D.Double();
        stripe.moveTo(top - 14, 0); stripe.lineTo(top, 0); stripe.lineTo(bottom, H); stripe.lineTo(bottom - 14, H); stripe.closePath();
        g.setColor(RED);
        g.fill(stripe);

        // Logo at no more than its real size, centred in the white area.
        double area = 350, scale = Math.min(1.0, Math.min(area / logo.getWidth(), 300.0 / logo.getHeight()));
        int lw = (int) Math.round(logo.getWidth() * scale), lh = (int) Math.round(logo.getHeight() * scale);
        int lx = (int) ((bottom - 14) / 2.0 - lw / 2.0) + 12, ly = (H - lh) / 2;
        g.drawImage(logo, lx, ly, lw, lh, null);

        // Text on the green panel.
        int tx = 592, maxW = W - tx - 56;
        float size = 40f;
        Font head;
        while (true) {
            head = new Font("Liberation Sans", Font.BOLD, Math.round(size));
            FontMetrics fm = g.getFontMetrics(head);
            int w = 0; for (String l : headline) w = Math.max(w, fm.stringWidth(l));
            if (w <= maxW || size < 30) break;
            size -= 2;
        }
        int subSize = 24;
        Font subF = new Font("Liberation Sans", Font.PLAIN, subSize);
        while (g.getFontMetrics(subF).stringWidth(sub) > maxW && subSize > 16) subF = new Font("Liberation Sans", Font.PLAIN, --subSize);
        FontMetrics hm = g.getFontMetrics(head), sm = g.getFontMetrics(subF);
        int lineH = (int) (hm.getHeight() * 1.02);
        int blockH = lineH * headline.length + 22 + 6 + 22 + sm.getHeight();
        int y = (H - blockH) / 2 + hm.getAscent();
        g.setColor(Color.WHITE);
        g.setFont(head);
        for (String l : headline) { g.drawString(l, tx, y); y += lineH; }
        y += 22 - lineH + hm.getDescent();
        g.setColor(RED);
        g.fillRoundRect(tx, y, 64, 6, 6, 6);
        y += 6 + 22 + sm.getAscent();
        g.setColor(new Color(255, 255, 255, 225));
        g.setFont(subF);
        g.drawString(sub, tx, y);

        String dbg = " sub " + subF.getSize() + " subW " + g.getFontMetrics(subF).stringWidth(sub) + "/" + maxW;
        g.dispose();
        ImageIO.write(img, "png", new File(path));
        System.out.println(path + " " + W + "x" + H + " logo " + lw + "x" + lh + " scale " + String.format("%.2f", scale) + " headline " + size + dbg);
    }
}
