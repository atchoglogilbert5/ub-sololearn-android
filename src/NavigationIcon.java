package com.ub.sololearn;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;

final class NavigationIcon extends View {
    private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint accent = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path outline = new Path();
    private final Path signal = new Path();

    NavigationIcon(Context context, int icon, int color) {
        super(context);
        stroke.setColor(color);
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeWidth(icon < 5 ? 1.35f : 1.7f);
        stroke.setStrokeCap(Paint.Cap.ROUND);
        stroke.setStrokeJoin(Paint.Join.ROUND);
        accent.set(stroke);
        accent.setColor(0xff6dddf7);
        accent.setStrokeWidth(1.55f);
        switch (icon) {
            case 0:
                line(3, 10, 12, 2.5f, 21, 10, 21, 17.5f, 18, 20.5f, 15.5f, 20.5f);
                line(8.5f, 20.5f, 6, 20.5f, 3, 17.5f, 3, 13);
                line(8.5f, 20.5f, 8.5f, 14.5f, 10.5f, 12.5f, 13.5f, 12.5f, 15.5f, 14.5f, 15.5f, 20.5f);
                trace(signal, 9.5f, 8.5f, 12, 6.5f, 14.5f, 8.5f);
                trace(signal, 11, 20.5f, 13, 20.5f);
                break;
            case 1:
                line(3, 9, 6, 6, 18, 6, 21, 9, 21, 18, 18, 21, 6, 21, 3, 18, 3, 9);
                line(8, 6, 8, 4, 10, 2.5f, 14, 2.5f, 16, 4, 16, 6);
                line(3, 12, 8, 12, 10, 14, 14, 14, 16, 12, 21, 12);
                trace(signal, 6.5f, 17.5f, 9, 17.5f);
                trace(signal, 15, 17.5f, 17.5f, 17.5f);
                break;
            case 2:
                line(12, 6, 8, 3, 4.5f, 3, 2, 5.5f, 2, 18, 8, 18, 12, 21, 16, 18, 22, 18,
                    22, 5.5f, 19.5f, 3, 16, 3, 12, 6, 12, 21);
                trace(signal, 5, 8, 8, 8, 9.5f, 9);
                line(5, 12, 8, 12, 9.5f, 13);
                trace(signal, 19, 8, 16, 8, 14.5f, 9);
                line(19, 12, 16, 12, 14.5f, 13);
                break;
            case 3:
                line(6, 5, 2.5f, 9, 2.5f, 10.5f);
                line(2.5f, 13.5f, 2.5f, 15, 6, 19);
                line(18, 5, 21.5f, 9, 21.5f, 10.5f);
                line(21.5f, 13.5f, 21.5f, 15, 18, 19);
                line(8.5f, 8.5f, 5, 12, 8.5f, 15.5f);
                line(15.5f, 8.5f, 19, 12, 15.5f, 15.5f);
                trace(signal, 13.5f, 7.5f, 10.5f, 16.5f);
                break;
            case 4:
                line(8, 5, 10, 3, 14, 3, 16, 5, 16, 9, 14, 12, 10, 12, 8, 9, 8, 5);
                line(4, 21, 4, 18, 8, 15, 16, 15, 20, 18, 20, 21);
                trace(signal, 10.5f, 7, 13.5f, 7);
                trace(signal, 10, 21, 14, 21);
                break;
            case 5:
                line(3, 19, 3, 7, 7, 7, 9, 4, 15, 4, 17, 7, 21, 7, 21, 19, 3, 19);
                outline.addCircle(12, 12, 3.5f, Path.Direction.CW);
                break;
            case 6:
                line(11, 5, 4, 12, 11, 19);
                line(4, 12, 21, 12);
                break;
        }
    }

    private void line(float... points) {
        trace(outline, points);
    }

    private void trace(Path path, float... points) {
        path.moveTo(points[0], points[1]);
        for (int i = 2; i < points.length; i += 2) path.lineTo(points[i], points[i + 1]);
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int save = canvas.save();
        canvas.scale(getWidth() / 24f, getHeight() / 24f);
        canvas.drawPath(outline, stroke);
        canvas.drawPath(signal, accent);
        canvas.restoreToCount(save);
    }
}
