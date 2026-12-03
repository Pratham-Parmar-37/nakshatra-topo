package com.nakshatra.wallpaper;

/** Tiny drawing surface, so the same layout runs on Android and in the desktop preview.
 *  Angles are degrees, clockwise from 3 o'clock. Colours are ARGB. */
public interface Painter {
    void fill(int color);
    void circle(float x, float y, float r, int color);
    void ring(float x, float y, float r, float width, int color);
    void arc(float x, float y, float r, float start, float sweep, float width, int color);
    void line(float x1, float y1, float x2, float y2, float width, int color);
    void polygon(float[] xy, int color);
    /** align: -1 left, 0 centre, 1 right. y is the vertical centre of the text. */
    void text(String s, float x, float y, float size, int color, int align, float rotate, boolean bold);
}
