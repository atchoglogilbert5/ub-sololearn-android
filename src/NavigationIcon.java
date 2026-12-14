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
                line(3, 11, 12, 3, 21, 11, 21, 21, 15, 21, 15, 15, 9, 15, 9, 21, 3, 21, 3, 11);
                break;
            case 1:
                outline.addRoundRect(3, 6, 21, 21, 2, 2, Path.Direction.CW);
                line(8, 6, 8, 3, 16, 3, 16, 6);
                line(3, 12, 21, 12);
                line(10, 12, 10, 15, 14, 15, 14, 12);
                break;
            case 2:
                outline.moveTo(12, 5);
                outline.cubicTo(9, 3, 6, 3, 2, 4);
                outline.lineTo(2, 20);
                outline.cubicTo(6, 19, 9, 19, 12, 21);
                outline.cubicTo(15, 19, 18, 19, 22, 20);
                outline.lineTo(22, 4);
                outline.cubicTo(18, 3, 15, 3, 12, 5);
                outline.lineTo(12, 21);
                break;
            case 3:
                line(8, 6, 2, 12, 8, 18);
                line(16, 6, 22, 12, 16, 18);
                line(14, 3, 10, 21);
                break;
            case 4:
                outline.addCircle(12, 7, 4, Path.Direction.CW);
                outline.moveTo(4, 21);
                outline.cubicTo(4, 12, 20, 12, 20, 21);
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
