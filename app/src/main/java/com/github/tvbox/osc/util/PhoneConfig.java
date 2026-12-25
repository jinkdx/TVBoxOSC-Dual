package com.github.tvbox.osc.util;

import android.content.Context;

import com.github.tvbox.osc.R;

/**
 * 手机竖屏版（phone flavor）与 TV 版的差异开关。
 * 由 res/values/bools.xml 中的 is_phone 决定，TV 版为 false，手机版为 true。
 */
public class PhoneConfig {

    private static Boolean sPhone = null;

    private static boolean load(Context context) {
        if (sPhone == null && context != null) {
            try {
                Context app = context.getApplicationContext();
                sPhone = (app != null ? app.getResources() : context.getResources()).getBoolean(R.bool.is_phone);
            } catch (Throwable th) {
                sPhone = false;
            }
        }
        return sPhone != null && sPhone;
    }

    public static boolean isPhone(Context context) {
        return load(context);
    }

    public static boolean isPhone() {
        return sPhone != null && sPhone;
    }
}
