package local.han.qingbo;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.*;
import android.widget.*;

public final class MainActivity extends Activity {
    private static final int MINT = 0xff70eed2, WHITE = 0xfff5faff, DIM = 0xffadbed6;
    private TextView status, action, detail, interval, hint;
    private IntervalRuler ruler;

    private int dp(int n) { return Math.round(n * getResources().getDisplayMetrics().density); }

    private LinearLayout column(LinearLayout parent, int weight) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        parent.addView(box, new LinearLayout.LayoutParams(0, -1, weight));
        return box;
    }

    private void add(LinearLayout box, View view, int weight) {
        boolean row = box.getOrientation() == LinearLayout.HORIZONTAL;
        box.addView(view, new LinearLayout.LayoutParams(row ? 0 : -1, row ? -1 : 0, weight));
    }

    private TextView label(LinearLayout box, String text, int size, int color, int weight) {
        TextView v = new TextView(this);
        v.setText(text);
        v.setGravity(Gravity.CENTER_VERTICAL);
        v.setTextColor(color);
        v.setMaxLines(1);
        v.setIncludeFontPadding(false);
        v.setAutoSizeTextTypeUniformWithConfiguration(10, size, 1, TypedValue.COMPLEX_UNIT_DIP);
        add(box,v,weight);
        return v;
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout root = new LinearLayout(this);
        root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0xff0f274a,0xff09182e,0xff071224}));
        LinearLayout left = column(root,39);
        left.setPadding(dp(16),0,dp(16),0);
        add(left,new Space(this),19);
        ImageView logo = new ImageView(this);
        logo.setImageDrawable(getApplicationInfo().loadIcon(getPackageManager()));
        logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        add(left,logo,39);
        String name = getString(R.string.app_name);
        String version = getString(R.string.version);
        TextView title = label(left,name,29,WHITE,16);
        title.setGravity(Gravity.CENTER);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setLetterSpacing(0.12f);
        label(left,version,14,DIM,5).setGravity(Gravity.CENTER);
        add(left,new Space(this),21);

        LinearLayout right = column(root,55);
        LinearLayout margin = column(root,6);
        add(right,new Space(this),5);
        LinearLayout header = new LinearLayout(this);
        add(right,header,8);
        ImageView smallLogo = new ImageView(this);
        smallLogo.setImageDrawable(getApplicationInfo().loadIcon(getPackageManager()));
        smallLogo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        smallLogo.setVisibility(View.GONE);
        add(header,smallLogo,14);
        TextView brand = label(header,name + "  " + version,18,WHITE,42);
        brand.setPadding(dp(8),0,0,0);
        brand.setVisibility(View.GONE);
        status = label(header,"",17,MINT,44);
        root.addOnLayoutChangeListener((view,l,t,r,b,oldL,oldT,oldR,oldB) -> {
            int width = r-l;
            boolean compact = width < (b-t)*1.45f || width < dp(600);
            int inset = compact ? width / 16 : 0;
            right.setPadding(inset,0,inset,0);
            if (compact == (left.getVisibility() == View.GONE)) return;
            left.setVisibility(compact ? View.GONE : View.VISIBLE);
            margin.setVisibility(left.getVisibility());
            smallLogo.setVisibility(compact ? View.VISIBLE : View.GONE);
            brand.setVisibility(smallLogo.getVisibility());
            status.setGravity(Gravity.CENTER_VERTICAL | (compact ? Gravity.END : Gravity.START));
            ((LinearLayout.LayoutParams)header.getLayoutParams()).weight = compact ? 11 : 8;
        });
        label(right,getString(R.string.gesture),30,WHITE,13).setTypeface(Typeface.DEFAULT_BOLD);
        label(right,getString(R.string.description),16,DIM,8);
        add(right,new Space(this),4);
        interval = label(right,"",21,MINT,10);
        interval.setGravity(Gravity.CENTER);
        interval.setTypeface(Typeface.DEFAULT_BOLD);
        ruler = new IntervalRuler();
        add(right,ruler,18);
        hint = label(right,"",14,DIM,7);
        hint.setGravity(Gravity.CENTER);
        add(right,new Space(this),3);
        action = label(right,"",20,WHITE,14);
        action.setGravity(Gravity.CENTER);
        action.setFocusable(true);
        action.setTypeface(Typeface.DEFAULT_BOLD);
        action.setOnClickListener(v -> {
            boolean enable = !WheelService.prefs(this).getBoolean("enabled",false);
            WheelService.prefs(this).edit().putBoolean("enabled",enable).apply();
            WheelService.error = 0;
            if (enable) WheelService.start(this);
            else stopService(new Intent(this,WheelService.class));
            update();
        });
        detail = label(right,"",14,DIM,8);
        add(right,new Space(this),2);
        setContentView(root);
    }

    private void update() {
        boolean enabled = WheelService.prefs(this).getBoolean("enabled",false);
        boolean live = enabled && WheelService.running;
        boolean locked = enabled || WheelService.running;
        ruler.setEnabled(!locked);
        ruler.setAlpha(locked ? .5f : 1f);
        ruler.display(WheelService.interval(this));
        hint.setText(locked ? R.string.interval_locked : R.string.interval_hint);
        status.setText(live ? R.string.running : enabled ? R.string.disconnected : R.string.off);
        status.setTextColor(live ? MINT : DIM);
        action.setText(enabled ? R.string.turn_off : R.string.turn_on);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(14));
        bg.setColor(enabled ? 0xff173453 : MINT);
        if (enabled) bg.setStroke(dp(1),0xff4d708c);
        action.setBackground(bg);
        action.setTextColor(enabled ? WHITE : 0xff052735);
        detail.setText(WheelService.error != 0 ? WheelService.error : live ?
                R.string.running_detail : enabled ? R.string.retry_detail : R.string.off_detail);
    }

    private final class IntervalRuler extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int spacing = dp(11);
        private final int slop = ViewConfiguration.get(MainActivity.this).getScaledTouchSlop();
        private int value, initial;
        private float origin;
        private boolean dragged;

        IntervalRuler() {
            super(MainActivity.this);
            paint.setTextAlign(Paint.Align.CENTER);
            paint.setStrokeCap(Paint.Cap.ROUND);
        }

        void display(int ms) {
            value = Math.max(Gesture.MIN_MS,Math.min(Gesture.MAX_MS,ms));
            interval.setText(getString(R.string.interval,value));
            setContentDescription(getString(R.string.interval_description,value));
            invalidate();
        }

        @Override protected void onDraw(Canvas canvas) {
            float center = getWidth() / 2f;
            float h = getHeight();
            paint.setTextSize(Math.min(dp(14),h * .27f));
            for (int ms = Gesture.MIN_MS; ms <= Gesture.MAX_MS; ms += Gesture.STEP_MS) {
                float x = center + (ms-value) / Gesture.STEP_MS * spacing;
                if (x < 0 || x > getWidth()) continue;
                boolean major = ms % 100 == 0;
                float top = major ? .12f : ms % 50 == 0 ? .25f : .36f;
                paint.setColor(major ? DIM : 0xff57718f);
                paint.setStrokeWidth(dp(1));
                canvas.drawLine(x,h*top,x,h*.54f,paint);
                if (major && x >= dp(18) && x <= getWidth()-dp(18)) {
                    paint.setColor(ms == value ? MINT : DIM);
                    canvas.drawText(Integer.toString(ms),x,h*.91f,paint);
                }
            }
            paint.setColor(MINT);
            paint.setStrokeWidth(dp(3));
            canvas.drawLine(center,h*.06f,center,h*.58f,paint);
        }

        @Override public boolean onTouchEvent(MotionEvent e) {
            if (!isEnabled()) return false;
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    origin = e.getX();
                    initial = value;
                    dragged = false;
                    return true;
                case MotionEvent.ACTION_MOVE:
                case MotionEvent.ACTION_UP:
                    float delta = origin-e.getX();
                    dragged |= Math.abs(delta) > slop;
                    boolean released = e.getActionMasked() == MotionEvent.ACTION_UP;
                    if (!dragged && !released) return true;
                    if (!dragged) delta = e.getX()-getWidth()/2f;
                    display(initial + Math.round(delta/spacing)*Gesture.STEP_MS);
                    if (released && value != initial) {
                        WheelService.prefs(MainActivity.this).edit().putInt(WheelService.INTERVAL,value).apply();
                    }
                    return true;
                case MotionEvent.ACTION_CANCEL:
                    display(initial);
                    return true;
                default:
                    return true;
            }
        }
    }

    @Override protected void onStart() {
        super.onStart();
        WheelService.onChange = this::update;
        update();
    }

    @Override protected void onStop() {
        WheelService.onChange = null;
        super.onStop();
    }
}
