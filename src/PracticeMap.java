package com.ub.sololearn;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.content.res.ColorStateList;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.graphics.Typeface;
import java.util.function.IntConsumer;

final class PracticeMap extends FrameLayout {
    private final View[] markers;
    private final Paint shoulder;
    private final Paint edge;
    private final Paint asphalt;
    private final Paint lane;
    private final Path path = new Path();

    PracticeMap(Context context, String[] names, boolean[] completed, int green, int text, int muted, int background, boolean darkMode,
            IntConsumer onSelect) {
        super(context);
        markers = new View[completed.length];
        boolean finished = completed.length > 0;
        for (boolean value : completed) finished &= value;
        shoulder = roadPaint(29, darkMode ? (finished ? 0xff122415 : 0xff101f36) : 0x00000000);
        edge = roadPaint(22, darkMode ? (finished ? 0xff3d7333 : 0xff315987) : (finished ? 0xff8bc879 : 0xffafc9e6));
        asphalt = roadPaint(18, darkMode ? (finished ? 0xff162f20 : 0xff14253e) : background);
        lane = roadPaint(3, finished ? green : (darkMode ? 0xff81bcff : 0xff4b82b7));
        lane.setPathEffect(new DashPathEffect(new float[] {dp(9), dp(10)}, 0));
        LinearLayout rows = new LinearLayout(context);
        rows.setOrientation(LinearLayout.VERTICAL);
        addView(rows, new FrameLayout.LayoutParams(-1, -2));

        boolean foundNext = false;
        for (int i = 0; i < completed.length; i++) {
            final int step = i;
            boolean right = i % 2 == 1;
            boolean next = !completed[i] && !foundNext;
            foundNext |= next;
            String subtitle = completed[i] ? "Completed" : "Feature " + (i + 1);
            LinearLayout row = new LinearLayout(context) {
                @Override protected void onMeasure(int widthSpec, int heightSpec) {
                    int inset = Math.round(View.MeasureSpec.getSize(widthSpec) * .12f);
                    setPadding(right ? 0 : inset, 0, right ? inset : 0, 0);
                    super.onMeasure(widthSpec, heightSpec);
                }
            };
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setOnClickListener(view -> onSelect.accept(step));
            row.setFocusable(true);
            row.setContentDescription(names[i] + ", " + subtitle);
            row.setBackground(new RippleDrawable(ColorStateList.valueOf(0x22428aff),
                null, shape(0xffffffff, 16)));
            rows.addView(row, new LinearLayout.LayoutParams(-1, dp(112)));

            FrameLayout markerFrame = new FrameLayout(context);
            View shadow = new View(context);
            shadow.setBackground(shape(completed[i] ? 0xff39851d : next ? 0xff17599c : 0xff0b1423, 30));
            FrameLayout.LayoutParams shadowParams = new FrameLayout.LayoutParams(dp(60), dp(60));
            shadowParams.topMargin = dp(5);
            markerFrame.addView(shadow, shadowParams);
            TextView marker = label(completed[i] ? "✓" : String.valueOf(i + 1), 21,
                completed[i] ? (darkMode ? 0xff051300 : 0xffffffff) : next ? 0xff021429 : 0xffc6d9f3, true);
            marker.setGravity(Gravity.CENTER);
            int fill = completed[i] ? green : next ? 0xff419eff : 0xff142238;
            GradientDrawable markerBackground = shape(fill, 30);
            markerBackground.setStroke(dp(2), completed[i] || next ? fill : 0xff3e5a80);
            marker.setBackground(markerBackground);
            markerFrame.addView(marker, new FrameLayout.LayoutParams(dp(60), dp(60)));
            markers[i] = markerFrame;

            LinearLayout labels = new LinearLayout(context);
            labels.setOrientation(LinearLayout.VERTICAL);
            labels.setGravity(right ? Gravity.RIGHT : Gravity.LEFT);
            labels.setPadding(0, dp(3), 0, dp(3));
            labels.setBackgroundColor(background);
            TextView title = label(names[i], 15, text, true);
            TextView status = label(subtitle, 12, muted, false);
            title.setMaxWidth(dp(160));
            status.setMaxWidth(dp(160));
            labels.addView(title);
            labels.addView(status);

            LinearLayout.LayoutParams markerParams = new LinearLayout.LayoutParams(dp(60), dp(65));
            LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(-2, -2);
            if (right) {
                row.setGravity(Gravity.CENTER_VERTICAL | Gravity.RIGHT);
                labelParams.rightMargin = dp(12);
                row.addView(labels, labelParams);
                row.addView(markerFrame, markerParams);
            } else {
                labelParams.leftMargin = dp(12);
                row.addView(markerFrame, markerParams);
                row.addView(labels, labelParams);
            }
        }
    }

    @Override protected void onMeasure(int widthSpec, int heightSpec) {
        int width = Math.min(View.MeasureSpec.getSize(widthSpec), dp(440));
        super.onMeasure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY), heightSpec);
    }

    @Override protected void dispatchDraw(Canvas canvas) {
        if (markers.length < 2) { super.dispatchDraw(canvas); return; }
        path.reset();
        for (int i=0; i<markers.length-1; i++) {
            View first=markers[i], last=markers[i+1];
            View firstRow=(View)first.getParent(), lastRow=(View)last.getParent();
            float startX=first.getX()+first.getWidth()/2f, endX=last.getX()+last.getWidth()/2f;
            float startY=firstRow.getY()+firstRow.getHeight()/2f, endY=lastRow.getY()+lastRow.getHeight()/2f;
            float rise=(endY-startY)*.49f;
            if (i==0) path.moveTo(startX,startY);
            path.cubicTo(startX,startY+rise,endX,endY-rise,endX,endY);
        }
        canvas.drawPath(path, shoulder);
        canvas.drawPath(path, edge);
        canvas.drawPath(path, asphalt);
        canvas.drawPath(path, lane);
        super.dispatchDraw(canvas);
    }

    private Paint roadPaint(int width, int color) {
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(width));
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setColor(color);
        return paint;
    }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(dp(radius));
        return shape;
    }

    private TextView label(String value, int size, int color, boolean bold) {
        TextView label = new TextView(getContext());
        label.setText(value);
        label.setTextSize(size);
        label.setTextColor(color);
        label.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        if (bold) label.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return label;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
