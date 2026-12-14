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
                line(4, 20, 12, 4, 20, 20);
                break;
            case 1:
                outline.moveTo(20, 5.5f);
                outline.cubicTo(8, -0.5f, 4, 7.5f, 6.5f, 16);
                outline.cubicTo(8.5f, 21, 15, 21.5f, 20, 18.5f);
                line(4, 10, 16, 10);
                line(4, 14, 14.5f, 14);
                break;
            case 2:
                line(4, 4, 12, 20, 20, 4);
                break;
            case 3:
                line(4, 20, 20, 4);
                break;
            case 4:
                outline.addCircle(12, 12, 8, Path.Direction.CW);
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
