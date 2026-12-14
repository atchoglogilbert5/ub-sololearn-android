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
                line(4, 20, 4, 11, 12, 4, 20, 11, 20, 20);
                break;
            case 1:
                outline.moveTo(20, 5.5f);
                outline.cubicTo(8, -0.5f, 4, 7.5f, 6.5f, 16);
                outline.cubicTo(8.5f, 21, 15, 21.5f, 20, 18.5f);
                line(4, 10, 16, 10);
                line(4, 14, 14.5f, 14);
                break;
            case 2:
                brain();
                break;
            case 3:
                line(4, 20, 20, 4);
                break;
            case 4:
                // Eight teeth around a small central opening, matching the other 16-unit icons.
                gear();
                outline.addCircle(12, 12, 3.1f, Path.Direction.CW);
                break;
            case 5:
                line(3, 19, 3, 7, 7, 7, 9, 4, 15, 4, 17, 7, 21, 7, 21, 19, 3, 19);
                outline.addCircle(12, 12, 3.5f, Path.Direction.CW);
                break;
            case 7:
                outline.addRoundRect(3, 5, 21, 21, 2, 2, Path.Direction.CW);
                line(3, 10, 21, 10);
                line(7, 3, 7, 7);
                line(17, 3, 17, 7);
                line(8, 15, 11, 18, 16, 13);
                break;
            case 6:
                line(11, 5, 4, 12, 11, 19);
                line(4, 12, 21, 12);
                break;
        }
    }

    private void brain() {
        // Mirrored hemispheres, a center seam and short cortical folds.
        for (int side : new int[]{-1, 1}) {
            outline.moveTo(12, 6);
            outline.cubicTo(12 + side * 2, 1.8f, 12 + side * 6, 3.2f, 12 + side * 6, 7);
            outline.cubicTo(12 + side * 10, 7.5f, 12 + side * 10, 12.5f, 12 + side * 7.5f, 14);
            outline.cubicTo(12 + side * 9, 18, 12 + side * 5, 21, 12 + side * 2.5f, 19.5f);
            outline.quadTo(12, 20, 12, 17);
            outline.moveTo(12 + side * 3, 8);
            outline.quadTo(12 + side * 5.5f, 9.5f, 12 + side * 3.5f, 12);
            outline.moveTo(12 + side * 7.5f, 14);
            outline.quadTo(12 + side * 5, 13, 12 + side * 4.5f, 16);
        }
        line(12, 6, 12, 17);
    }

    private void gear() {
        for (int tooth = 0; tooth < 8; tooth++) {
            for (int corner = 0; corner < 4; corner++) {
                double angle = Math.toRadians(-90 + tooth * 45 + new double[]{-22.5, -12, 12, 22.5}[corner]);
                float radius = (corner == 1 || corner == 2) ? 8.3f : 6.3f;
                float x = 12 + radius * (float) Math.cos(angle);
                float y = 12 + radius * (float) Math.sin(angle);
                if (tooth == 0 && corner == 0) outline.moveTo(x, y);
                else outline.lineTo(x, y);
            }
        }
        outline.close();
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
