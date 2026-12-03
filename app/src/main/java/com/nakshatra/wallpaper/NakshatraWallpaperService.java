package com.nakshatra.wallpaper;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Looper;
import android.service.wallpaper.WallpaperService;
import android.view.SurfaceHolder;
import java.util.TimeZone;

public class NakshatraWallpaperService extends WallpaperService {
    @Override public Engine onCreateEngine() { return new SkyEngine(); }

    private class SkyEngine extends Engine {
        private final Handler handler = new Handler(Looper.getMainLooper());
        private final Runnable tick = new Runnable() { @Override public void run() { render(); } };
        private boolean visible;

        @Override public void onVisibilityChanged(boolean v) {
            visible = v;
            if (v) render(); else handler.removeCallbacks(tick);
        }
        @Override public void onSurfaceChanged(SurfaceHolder h, int format, int width, int height) {
            super.onSurfaceChanged(h, format, width, height);
            render();
        }
        @Override public void onSurfaceDestroyed(SurfaceHolder h) {
            visible = false;
            handler.removeCallbacks(tick);
            super.onSurfaceDestroyed(h);
        }
        @Override public void onDestroy() {
            handler.removeCallbacks(tick);
            super.onDestroy();
        }

        private void render() {
            handler.removeCallbacks(tick);
            SurfaceHolder holder = getSurfaceHolder();
            Canvas c = null;
            try {
                c = holder.lockCanvas();
                if (c != null) WheelRenderer.draw(new AndroidPainter(c), c.getWidth(), c.getHeight(),
                                                  System.currentTimeMillis(), TimeZone.getTimeZone("Asia/Kolkata"));
            } finally {
                if (c != null) holder.unlockCanvasAndPost(c);
            }
            // Redraw at the start of each minute, only while the wallpaper is on screen.
            if (visible) handler.postDelayed(tick, 60000 - System.currentTimeMillis() % 60000);
        }
    }

    private static final class AndroidPainter implements Painter {
        private final Canvas c;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        AndroidPainter(Canvas c) { this.c = c; }

        private Paint solid(int color) { paint.setStyle(Paint.Style.FILL); paint.setColor(color); return paint; }
        private Paint stroke(int color, float width) {
            paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(width); paint.setColor(color); return paint;
        }
        @Override public void fill(int color) { c.drawColor(color); }
        @Override public void circle(float x, float y, float r, int color) { c.drawCircle(x, y, r, solid(color)); }
        @Override public void ring(float x, float y, float r, float w, int color) { c.drawCircle(x, y, r, stroke(color, w)); }
        @Override public void arc(float x, float y, float r, float start, float sweep, float w, int color) {
            c.drawArc(new RectF(x - r, y - r, x + r, y + r), start, sweep, false, stroke(color, w));
        }
        @Override public void line(float x1, float y1, float x2, float y2, float w, int color) {
            c.drawLine(x1, y1, x2, y2, stroke(color, w));
        }
        @Override public void polygon(float[] xy, int color) {
            Path path = new Path();
            path.moveTo(xy[0], xy[1]);
            for (int i = 2; i < xy.length; i += 2) path.lineTo(xy[i], xy[i + 1]);
            path.close();
            c.drawPath(path, solid(color));
        }
        @Override public void text(String s, float x, float y, float size, int color, int align, float rotate, boolean bold) {
            Paint t = solid(color);
            t.setTextSize(size);
            t.setTypeface(bold ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
            t.setTextAlign(align < 0 ? Paint.Align.LEFT : align > 0 ? Paint.Align.RIGHT : Paint.Align.CENTER);
            c.save();
            c.rotate(rotate, x, y);
            c.drawText(s, x, y - (t.ascent() + t.descent()) / 2, t);
            c.restore();
        }
    }
}
