package io.baidu.tieba.post.ui.common.theme.utils;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.res.ColorStateList;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
import android.widget.BaseAdapter;
import android.widget.ListAdapter;
import android.widget.WrapperListAdapter;

import androidx.annotation.AttrRes;
import androidx.annotation.ColorInt;
import androidx.annotation.ColorRes;
import androidx.annotation.Nullable;
import androidx.core.graphics.drawable.DrawableCompat;
import androidx.recyclerview.widget.RecyclerView;

import io.baidu.tieba.post.ui.common.theme.interfaces.ExtraRefreshable;
import io.baidu.tieba.post.ui.common.theme.interfaces.ThemeSwitcher;
import io.baidu.tieba.post.ui.common.theme.interfaces.Tintable;

/**
 * 主题工具类
 *
 * @since 2026-12-16
 */
public class ThemeUtils {
    private static ThemeSwitcher mThemeSwitcher;

    public static Drawable tintDrawable(Drawable drawable, ColorStateList colorStateList) {
        if (drawable == null) {
            return null;
        }
        Drawable wrapper = DrawableCompat.wrap(drawable.mutate());
        DrawableCompat.setTintList(wrapper, colorStateList);
        DrawableCompat.setTintMode(drawable, PorterDuff.Mode.SRC_IN);
        return drawable;
    }

    public static Drawable tintDrawable(Drawable drawable, @ColorInt int color) {
        if (drawable == null) {
            return null;
        }
        Drawable wrapper = DrawableCompat.wrap(drawable.mutate());
        DrawableCompat.setTint(wrapper, color);
        DrawableCompat.setTintMode(drawable, PorterDuff.Mode.SRC_IN);
        return drawable;
    }

    public static void init(ThemeSwitcher themeSwitcher) {
        mThemeSwitcher = themeSwitcher;
    }

    @ColorInt
    public static int getColorByAttr(Context context, @AttrRes int attrId) {
        if (mThemeSwitcher == null) {
            throw new IllegalStateException("ThemeSwitcher is uninitialized.");
        }
        return mThemeSwitcher.getColorByAttr(context, attrId);
    }

    @ColorInt
    public static int getColorById(Context context, @ColorRes int colorId) {
        if (mThemeSwitcher == null) {
            throw new IllegalStateException("ThemeSwitcher is uninitialized.");
        }
        return mThemeSwitcher.getColorById(context, colorId);
    }

    public static void refreshUI(Context context) {
        refreshUI(context, null);
    }

    @Nullable
    public static Activity getWrapperActivity(Context context) {
        if (context instanceof Activity activity) {
            return activity;
        } else if (context instanceof ContextWrapper contextWrapper) {
            return getWrapperActivity(contextWrapper.getBaseContext());
        }
        return null;
    }

    public static void refreshUI(Context context, ExtraRefreshable extraRefreshable) {
        Activity activity = getWrapperActivity(context);
        if (activity != null) {
            if (extraRefreshable != null) {
                extraRefreshable.refreshGlobal(activity);
            }
            View rootView = activity.getWindow().getDecorView().findViewById(android.R.id.content);
            refreshView(rootView);
        }
    }

    private static void refreshView(View view) {
        if (view == null) {
            return;
        }
        view.destroyDrawingCache();
        if (view instanceof Tintable tintable) {
            tintable.tint();
            if (view instanceof ViewGroup viewGroup) {
                for (int i = 0; i < viewGroup.getChildCount(); i++) {
                    refreshView(viewGroup.getChildAt(i));
                }
            }
        } else {
            if (view instanceof AbsListView absListView) {
                ListAdapter adapter = absListView.getAdapter();
                while (adapter instanceof WrapperListAdapter wrapperListAdapter) {
                    adapter = wrapperListAdapter.getWrappedAdapter();
                }
                if (adapter instanceof BaseAdapter baseAdapter) {
                    baseAdapter.notifyDataSetChanged();
                }
            }
            if (view instanceof RecyclerView recyclerView) {
                recyclerView.getRecycledViewPool().clear();
                for (int i = 0; i < recyclerView.getItemDecorationCount(); i++) {
                    RecyclerView.ItemDecoration itemDecoration = recyclerView.getItemDecorationAt(i);
                    if (itemDecoration instanceof Tintable tintable) {
                        tintable.tint();
                    }
                }
                recyclerView.invalidateItemDecorations();
            }
            if (view instanceof ViewGroup viewGroup) {
                for (int i = 0; i < viewGroup.getChildCount(); i++) {
                    refreshView(viewGroup.getChildAt(i));
                }
            }
        }
    }
}
