package app.velora.reader.crtui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.View;

/** An original bookplate, drawn from typographic rules and an open book. */
final class BookplateView extends View {
    private final Paint ink = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path lines = new Path();
    private final RectF frame = new RectF(12, 6, 84, 94);
    private final RectF inset = new RectF(16, 10, 80, 90);

    BookplateView(Context context) {
        super(context);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        ink.setStrokeJoin(Paint.Join.ROUND);
        ink.setStrokeCap(Paint.Cap.ROUND);
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float scale = Math.min(getWidth() / 96f, getHeight() / 100f);
        int save = canvas.save();
        canvas.translate((getWidth() - 96 * scale) / 2f, (getHeight() - 100 * scale) / 2f);
        canvas.scale(scale, scale);
        ink.setStyle(Paint.Style.FILL);
        ink.setColor(0xffe3e9e9);
        canvas.drawRoundRect(frame, 36, 36, ink);
        ink.setStyle(Paint.Style.STROKE);
        ink.setColor(NoirHomeStyle.ACCENT);
        ink.setStrokeWidth(1.15f);
        canvas.drawRoundRect(frame, 36, 36, ink);
        ink.setStrokeWidth(.6f);
        canvas.drawRoundRect(inset, 32, 32, ink);
        canvas.drawLine(48, 22, 48, 38, ink);
        canvas.drawLine(40, 30, 56, 30, ink);
        canvas.drawLine(44, 26, 52, 34, ink);
        canvas.drawLine(44, 34, 52, 26, ink);

        ink.setStrokeWidth(1.2f);
        lines.reset();
        lines.moveTo(48, 52);
        lines.cubicTo(42, 47, 34, 46, 27, 47);
        lines.lineTo(27, 65);
        lines.cubicTo(35, 64, 42, 65, 48, 71);
        lines.cubicTo(54, 65, 61, 64, 69, 65);
        lines.lineTo(69, 47);
        lines.cubicTo(62, 46, 54, 47, 48, 52);
        lines.lineTo(48, 71);
        lines.moveTo(24, 50);
        lines.lineTo(24, 69);
        lines.quadTo(38, 68, 48, 75);
        lines.quadTo(58, 68, 72, 69);
        lines.lineTo(72, 50);
        canvas.drawPath(lines, ink);

        ink.setStrokeWidth(.65f);
        for (int y = 53; y <= 61; y += 4) {
            lines.reset();
            lines.moveTo(31, y);
            lines.quadTo(39, y - 1, 44, y + 3);
            lines.moveTo(52, y + 3);
            lines.quadTo(57, y - 1, 65, y);
            canvas.drawPath(lines, ink);
        }
        canvas.restoreToCount(save);
    }
}
