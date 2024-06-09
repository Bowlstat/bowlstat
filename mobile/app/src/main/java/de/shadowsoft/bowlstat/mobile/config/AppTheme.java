package de.shadowsoft.bowlstat.mobile.config;

import de.shadowsoft.bowlstat.mobile.R;

public enum AppTheme {
    LIGHT,
    DARK,
    SYSTEM;

    public int toStringId() {
        switch (this) {
            case LIGHT:
                return R.string.item_theme_light;
            case DARK:
                return R.string.item_theme_dark;
            case SYSTEM:
                return R.string.item_theme_system;
            default:
                return -1;
        }
    }

}
