import com.nakshatra.wallpaper.*;
import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.time.*;
import java.util.TimeZone;
import javax.imageio.ImageIO;

/** Desktop preview of the wallpaper: java Preview out.png [ISO instant] */
public class Preview implements Painter {
    final Graphics2D g; final int w, h;
    Preview(Graphics2D g, int w, int h) { this.g = g; this.w = w; this.h = h; }
    void set(int c) { g.setColor(new Color(c, true)); }
    void width(float v) { g.setStroke(new BasicStroke(v, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND)); }
    public void fill(int c) { set(c); g.fillRect(0, 0, w, h); }
    public void circle(float x, float y, float r, int c) { set(c); g.fill(new Ellipse2D.Float(x-r, y-r, 2*r, 2*r)); }
    public void ring(float x, float y, float r, float v, int c) { set(c); width(v); g.draw(new Ellipse2D.Float(x-r, y-r, 2*r, 2*r)); }
    public void arc(float x, float y, float r, float s, float sw, float v, int c) {
        set(c); width(v); g.draw(new Arc2D.Float(x-r, y-r, 2*r, 2*r, -s, -sw, Arc2D.OPEN)); }
    public void line(float a, float b, float c2, float d, float v, int c) { set(c); width(v); g.draw(new Line2D.Float(a,b,c2,d)); }
    public void polygon(float[] p, int c) { Path2D.Float s = new Path2D.Float(); s.moveTo(p[0], p[1]);
        for (int i = 2; i < p.length; i += 2) s.lineTo(p[i], p[i+1]); s.closePath(); set(c); g.fill(s); }
    public void text(String s, float x, float y, float size, int c, int al, float rot, boolean bold) {
        set(c); g.setFont(new Font(Font.SANS_SERIF, bold ? Font.BOLD : Font.PLAIN, 1).deriveFont(size));
        FontMetrics m = g.getFontMetrics(); AffineTransform old = g.getTransform();
        g.rotate(Math.toRadians(rot), x, y);
        float tw = (float) m.getStringBounds(s, g).getWidth();
        g.drawString(s, x - (al < 0 ? 0 : al > 0 ? tw : tw/2), y + (m.getAscent() - m.getDescent())/2f);
        g.setTransform(old); }
    public static void main(String[] a) throws Exception {
        int w = 1080, h = 2400;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        long t = a.length > 1 ? Instant.parse(a[1]).toEpochMilli() : System.currentTimeMillis();
        WheelRenderer.draw(new Preview(g, w, h), w, h, t, TimeZone.getTimeZone("Asia/Kolkata"));
        ImageIO.write(img, "png", new java.io.File(a[0]));
    }
}
