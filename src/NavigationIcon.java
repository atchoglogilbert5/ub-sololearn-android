package com.ub.sololearn;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;

final class NavigationIcon extends View {
    private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path outline = new Path();

    NavigationIcon(Context context, int icon, int color) {
        super(context);
        stroke.setColor(color);
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeWidth(1.7f);
        stroke.setStrokeCap(Paint.Cap.ROUND);
        stroke.setStrokeJoin(Paint.Join.ROUND);
        switch (icon) {
            case 0:
                outline.moveTo(4, 10);
                outline.lineTo(10.6f, 4.4f);
                outline.quadTo(12, 3.2f, 13.4f, 4.4f);
                outline.lineTo(20, 10);
                outline.lineTo(20, 18);
                outline.quadTo(20, 20, 18, 20);
                outline.lineTo(6, 20);
                outline.quadTo(4, 20, 4, 18);
                outline.close();
                line(10, 16, 14, 16);
                break;
            case 1:
                outline.addRoundRect(3, 7, 21, 20, 3, 3, Path.Direction.CW);
                outline.moveTo(8.5f, 7);
                outline.lineTo(8.5f, 5.5f);
                outline.quadTo(8.5f, 4, 10, 4);
                outline.lineTo(14, 4);
                outline.quadTo(15.5f, 4, 15.5f, 5.5f);
                outline.lineTo(15.5f, 7);
                line(3, 13, 21, 13);
                line(12, 12, 12, 15);
                break;
            case 2:
                outline.moveTo(12, 6);
                outline.quadTo(8.5f, 3, 3.5f, 5);
                outline.lineTo(3.5f, 18);
                outline.quadTo(8.5f, 16.5f, 12, 20);
                outline.quadTo(15.5f, 16.5f, 20.5f, 18);
                outline.lineTo(20.5f, 5);
                outline.quadTo(15.5f, 3, 12, 6);
                outline.lineTo(12, 20);
                break;
            case 3:
                line(7.5f, 7.5f, 3, 12, 7.5f, 16.5f);
                line(16.5f, 7.5f, 21, 12, 16.5f, 16.5f);
                line(13.5f, 6, 10.5f, 18);
                break;
            case 4:
                outline.addCircle(12, 8, 3.5f, Path.Direction.CW);
                outline.moveTo(5, 20);
                outline.cubicTo(5, 13, 19, 13, 19, 20);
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
        outline.moveTo(points[0], points[1]);
        for (int i = 2; i < points.length; i += 2) outline.lineTo(points[i], points[i + 1]);
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int save = canvas.save();
        canvas.scale(getWidth() / 24f, getHeight() / 24f);
        canvas.drawPath(outline, stroke);
        canvas.restoreToCount(save);
    }
}
