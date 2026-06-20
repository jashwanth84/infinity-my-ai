package com.example;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.graphics.LinearGradient;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;
import java.util.Random;

public class AudioVisualizerView extends View {

    public enum State {
        IDLE, LISTENING, SPEAKING
    }

    private State currentState = State.IDLE;
    private float phase = 0;
    private final Paint wavePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path1 = new Path();
    private final Path path2 = new Path();
    private final Path path3 = new Path();
    private final RectF rectF = new RectF();
    private final Random random = new Random();

    // Default accent colors matching "Geometric Balance" design theme
    private int primaryColor = 0xFF00E5FF;   // Neon Cyan
    private int secondaryColor = 0xFF9D00FF; // Deep Purple/Neon magenta

    // Animated bar heights for transitions
    private final float[] barHeights = new float[16];
    private final float[] targetHeights = new float[16];

    public AudioVisualizerView(Context context) {
        super(context);
        init();
    }

    public AudioVisualizerView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public AudioVisualizerView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        wavePaint.setStyle(Paint.Style.STROKE);
        wavePaint.setAntiAlias(true);

        barPaint.setStyle(Paint.Style.FILL);
        barPaint.setAntiAlias(true);

        glowPaint.setStyle(Paint.Style.FILL);
        glowPaint.setAntiAlias(true);
    }

    public void setState(State state) {
        this.currentState = state;
        invalidate();
    }

    public void setColors(int primary, int secondary) {
        this.primaryColor = primary;
        this.secondaryColor = secondary;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int width = getWidth();
        int height = getHeight();
        float centerY = height / 2.0f;

        if (width <= 0 || height <= 0) return;

        double rawTime = System.currentTimeMillis() / 1000.0;
        phase += 0.12f;

        if (currentState == State.IDLE) {
            // Idle state: Draw a delicate, beautiful glowing geometric flatline
            wavePaint.setColor((primaryColor & 0x00FFFFFF) | 0x22000000); // Transparent trace
            wavePaint.setStrokeWidth(2.0f);
            canvas.drawLine(16, centerY, width - 16, centerY, wavePaint);

            // Draw a tiny central flatline aura pulse
            float pulseRadius = 4f + (float) Math.abs(Math.sin(rawTime * 2.0)) * 2f;
            wavePaint.setColor((primaryColor & 0x00FFFFFF) | 0x44000000);
            canvas.drawCircle(width / 2.0f, centerY, pulseRadius, wavePaint);

            postInvalidateOnAnimation();
            return;
        }

        // Draw multiple premium bezier / wave layers under the spectrum bar
        drawWaveCarrier(canvas, width, height, centerY, rawTime);

        // Draw beautiful 12-pillar rounded spectral bars
        drawSpectralBars(canvas, width, height, centerY, rawTime);

        // Continuous redraw
        postInvalidateOnAnimation();
    }

    private void drawWaveCarrier(Canvas canvas, int width, int height, float centerY, double rawTime) {
        path1.reset();
        path2.reset();
        path3.reset();

        float baseAmp = (currentState == State.LISTENING) ? 14f : 24f;
        
        // Add speech envelope modulation to the wave
        if (currentState == State.SPEAKING) {
            double amplitudeMod = Math.abs(Math.sin(rawTime * 1.8)) * 0.4 + 0.6;
            double syllableEnv = Math.pow(Math.max(0, Math.sin(rawTime * 10.0) * Math.cos(rawTime * 3.5)), 2);
            baseAmp = (float) (baseAmp * (amplitudeMod * 0.5 + syllableEnv * 0.5));
        }

        path1.moveTo(0, centerY);
        path2.moveTo(0, centerY);
        path3.moveTo(0, centerY);

        float freq1 = 0.025f;
        float freq2 = 0.038f;
        float freq3 = 0.051f;

        for (int x = 0; x < width; x += 3) {
            float y1 = centerY + baseAmp * (float) Math.sin(x * freq1 + phase);
            float y2 = centerY + (baseAmp * 0.6f) * (float) Math.sin(x * freq2 - phase * 1.3f + 1.0f);
            float y3 = centerY + (baseAmp * 0.35f) * (float) Math.sin(x * freq3 + phase * 2.1f + 2.0f);

            path1.lineTo(x, y1);
            path2.lineTo(x, y2);
            path3.lineTo(x, y3);
        }

        path1.lineTo(width, centerY);
        path2.lineTo(width, centerY);
        path3.lineTo(width, centerY);

        // Layer 1 - Strong primary trace
        wavePaint.setStrokeWidth(3.5f);
        wavePaint.setColor((primaryColor & 0x00FFFFFF) | 0xDD000000); // 86% Solid
        canvas.drawPath(path1, wavePaint);

        // Layer 2 - Medium secondary trace
        wavePaint.setStrokeWidth(2.0f);
        wavePaint.setColor((secondaryColor & 0x00FFFFFF) | 0x77000000); // 46% tint
        canvas.drawPath(path2, wavePaint);

        // Layer 3 - Gentle high frequency background trace
        wavePaint.setStrokeWidth(1.2f);
        wavePaint.setColor((primaryColor & 0x00FFFFFF) | 0x33000000); // 20% tint
        canvas.drawPath(path3, wavePaint);
    }

    private void drawSpectralBars(Canvas canvas, int width, int height, float centerY, double rawTime) {
        int numBars = 15;
        float barWidth = 6f;
        float barGap = 10f;
        float totalWidth = (numBars * barWidth) + ((numBars - 1) * barGap);
        float startX = (width - totalWidth) / 2.0f;

        float maxBarHeight = height * 0.8f;

        // Populate beautiful real-time target heights
        for (int i = 0; i < numBars; i++) {
            float ampFactor = 0f;
            if (currentState == State.LISTENING) {
                // Listening: Bounces rhythmically in a wave sequence
                ampFactor = 0.3f + 0.5f * (float) Math.abs(Math.sin(rawTime * 4.0 - i * 0.3));
            } else if (currentState == State.SPEAKING) {
                // Speaking: Interactive human syllables flutter envelope
                double wave = Math.sin(rawTime * 1.5 - i * 0.2);
                double envelope = Math.abs(wave) * 0.3 + 0.7;
                double syllableEnv = Math.pow(Math.max(0, Math.sin(rawTime * 12.0 - i * 0.4) * Math.cos(rawTime * 3.5)), 2);
                ampFactor = (float) (envelope * syllableEnv);
                
                // Keep some background action active even in syllabus pauses
                if (ampFactor < 0.15f) {
                    ampFactor = 0.15f + 0.1f * (float) Math.sin(rawTime * 8.0 + i);
                }
            }

            targetHeights[i] = ampFactor * maxBarHeight;

            // Smooth interpolation to avoid jitter
            barHeights[i] += (targetHeights[i] - barHeights[i]) * 0.3f;
            
            // Draw each bar symmetrically from center
            float roundedHeight = Math.max(8f, barHeights[i]);
            float left = startX + i * (barWidth + barGap);
            float top = centerY - roundedHeight / 2.0f;
            float right = left + barWidth;
            float bottom = centerY + roundedHeight / 2.0f;

            rectF.set(left, top, right, bottom);

            // Apply premium vertical color gradients matching current state
            int startColor = (currentState == State.LISTENING) ? primaryColor : secondaryColor;
            int endColor = (currentState == State.LISTENING) ? secondaryColor : primaryColor;
            
            LinearGradient gradient = new LinearGradient(
                    left, top, left, bottom,
                    startColor, endColor,
                    Shader.TileMode.CLAMP
            );
            barPaint.setShader(gradient);

            // Draw shadow layers to create high-concept visual glows
            if (currentState == State.SPEAKING) {
                glowPaint.setColor((primaryColor & 0x00FFFFFF) | 0x22000000);
                canvas.drawRoundRect(left - 3, top - 3, right + 3, bottom + 3, (barWidth + 6) / 2.0f, (barWidth + 6) / 2.0f, glowPaint);
            }

            canvas.drawRoundRect(rectF, barWidth / 2.0f, barWidth / 2.0f, barPaint);
        }
    }
}
