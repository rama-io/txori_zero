package com.rama.txori_zero.widgets;

import android.content.Context;
import android.graphics.PorterDuff;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;

import com.rama.txori_zero.R;
import com.rama.txori_zero.objects.Themes;

public class WdNavbar extends LinearLayout {
    public static final int STOPWATCH = 0;
    public static final int TIMER = 1;
    public static final int HOME = 2;
    public static final int ROULETTE = 3;
    public static final int SETTINGS = 4;

    public interface OnNavigateListener {
        void onNavigate(int page);
    }

    private final View[] buttons = new View[5];
    private final ImageView[] icons = new ImageView[5];
    private final View[] separators = new View[4];
    private OnNavigateListener listener;

    public WdNavbar(Context context) {
        this(context, null);
    }

    public WdNavbar(Context context, AttributeSet attrs) {
        super(context, attrs);
        LayoutInflater.from(context).inflate(R.layout.wd_navbar, this, true);
        buttons[HOME] = findViewById(R.id.nav_home);
        buttons[STOPWATCH] = findViewById(R.id.nav_stopwatch);
        buttons[TIMER] = findViewById(R.id.nav_timer);
        buttons[ROULETTE] = findViewById(R.id.nav_roulette);
        buttons[SETTINGS] = findViewById(R.id.nav_settings);
        icons[HOME] = findViewById(R.id.nav_home_icon);
        icons[STOPWATCH] = findViewById(R.id.nav_stopwatch_icon);
        icons[TIMER] = findViewById(R.id.nav_timer_icon);
        icons[ROULETTE] = findViewById(R.id.nav_roulette_icon);
        icons[SETTINGS] = findViewById(R.id.nav_settings_icon);
        for (int i = 0; i < separators.length; i++) {
            separators[i] = getChildAt(i * 2 + 1);
        }
        for (int i = 0; i < buttons.length; i++) {
            final int page = i;
            buttons[i].setOnClickListener(v -> {
                if (listener != null) listener.onNavigate(page);
            });
        }
    }

    public void setOrder(int[] order) {
        removeAllViews();
        for (int i = 0; i < order.length; i++) {
            addView(buttons[order[i]]);
            addView(separators[i]);
        }
        addView(buttons[SETTINGS]);
    }

    public void setOnNavigateListener(OnNavigateListener listener) {
        this.listener = listener;
    }

    public void setActive(int page, Themes.Palette palette) {
        for (int i = 0; i < buttons.length; i++) {
            boolean active = i == page;
            buttons[i].setBackgroundColor(active ? palette.accent : palette.surface_0);
            buttons[i].setEnabled(!active);
            icons[i].setTag(active ? "base" : "text");
            icons[i].setColorFilter(active ? palette.base : palette.text, PorterDuff.Mode.SRC_IN);
        }
    }
}
