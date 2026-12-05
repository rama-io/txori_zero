package com.rama.txori_zero.managers;

import static com.rama.txori_zero.objects.Themes.getColor;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.StateListDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
import android.widget.ImageView;
import android.widget.TextView;

import com.rama.txori_zero.R;
import com.rama.txori_zero.helpers.SystemBars;
import com.rama.txori_zero.objects.PrefTheme;
import com.rama.txori_zero.objects.Themes;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public final class ThemeManager {
    private static final Random RANDOM = new Random();

    private ThemeManager() {
    }

    public static Themes.Palette currentPalette(Context context) {
        PrefsManager prefs = PrefsManager.getInstance(context);
        String accent = prefs.getAccent();
        if (PrefTheme.ACCENT_RANDOM.equals(accent)) {
            accent = prefs.getRolledAccent();
        }
        return Themes.palette(prefs.getFlavor(), accent);
    }

    public static void rollIfRandom(Context context) {
        PrefsManager prefs = PrefsManager.getInstance(context);
        if (Themes.hasAccents(prefs.getFlavor()) && PrefTheme.ACCENT_RANDOM.equals(prefs.getAccent())) {
            roll(context);
        }
    }

    public static void roll(Context context) {
        PrefsManager prefs = PrefsManager.getInstance(context);
        List<String> pool = Themes.accentIds();
        String previous = prefs.getRolledAccent();
        String next;
        do {
            next = pool.get(RANDOM.nextInt(pool.size()));
        } while (next.equals(previous) && pool.size() > 1);
        prefs.setRolledAccent(next);
    }

    public static void applyTheme(Context context, View root) {
        Themes.Palette palette = currentPalette(context);
        if (context instanceof Activity activity) {
            SystemBars.apply(activity, palette);
        }
        applyRecursively(root, palette, colorMapFor(context, palette));
    }

    public static void applyViews(Context context, View root) {
        Themes.Palette palette = currentPalette(context);
        applyRecursively(root, palette, colorMapFor(context, palette));
    }

    /** Font, theme and zoom for views added at runtime. */
    public static void styleViews(Context context, View root) {
        FontManager.apply(root, FontManager.getJersey25(context));
        applyViews(context, root);
        ZoomManager.apply(context, root);
    }

    private static Themes.Palette cachedPalette;
    private static Map<Integer, Integer> cachedMap;

    private static Map<Integer, Integer> colorMapFor(Context context, Themes.Palette palette) {
        if (cachedPalette != palette || cachedMap == null) {
            cachedMap = buildColorMap(context, palette);
            cachedPalette = palette;
        }
        return cachedMap;
    }

    public static int withAlpha(int color, int alpha) {
        return (color & 0x00FFFFFF) | (alpha << 24);
    }

    private static void applyRecursively(View view, Themes.Palette palette, Map<Integer, Integer> map) {
        applyToView(view, palette, map);
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                applyRecursively(group.getChildAt(i), palette, map);
            }
        }
    }

    private static void applyToView(View view, Themes.Palette palette, Map<Integer, Integer> map) {
        Object tag = view.getTag();
        int themeColor = palette.text;
        if (tag instanceof String) {
            themeColor = getColor(palette, (String) tag);
        }
        if (view instanceof AbsListView) {
            ((AbsListView) view).setSelector(buildSelector(palette));
        }
        if (view instanceof TextView textView) {
            if (tag instanceof String) {
                textView.setTextColor(themeColor);
            } else {
                Integer mapped = map.get(textView.getCurrentTextColor());
                if (mapped != null) {
                    textView.setTextColor(mapped);
                }
            }
        }
        if (view instanceof ImageView) {
            ((ImageView) view).setColorFilter(themeColor, PorterDuff.Mode.SRC_IN);
        }
        Drawable background = view.getBackground();
        if (background instanceof ColorDrawable) {
            int color = ((ColorDrawable) background).getColor();
            Integer mapped = map.get(color);

            if (mapped != null) {
                view.setBackgroundColor(mapped);
            }
        } else if (background != null) {
            background.mutate().setColorFilter(themeColor, PorterDuff.Mode.SRC_IN);
        }
    }

    private static Drawable buildSelector(Themes.Palette palette) {
        int highlight = withAlpha(palette.accent, 110);
        StateListDrawable selector = new StateListDrawable();
        selector.addState(new int[]{android.R.attr.state_pressed}, new ColorDrawable(highlight));
        selector.addState(new int[]{android.R.attr.state_focused}, new ColorDrawable(highlight));
        selector.addState(new int[]{}, new ColorDrawable(Color.TRANSPARENT));
        return selector;
    }

    @SuppressWarnings("deprecation")
    private static Map<Integer, Integer> buildColorMap(Context context, Themes.Palette target) {
        Map<Integer, Integer> map = new HashMap<>();
        int[] to = Themes.colors(target);
        for (Themes.Palette palette : Themes.all()) {
            int[] from = Themes.colors(palette);
            for (int i = 0; i < to.length; i++) map.put(from[i], to[i]);
        }
        // XML defaults, in the same order as Themes.colors()
        int[] defaults = {R.color.text, R.color.base, R.color.surface_0, R.color.surface_1, R.color.disabled,
                R.color.border, R.color.accent, R.color.success, R.color.warning, R.color.error};
        for (int i = 0; i < to.length; i++) map.put(context.getResources().getColor(defaults[i]), to[i]);
        return map;
    }
}
