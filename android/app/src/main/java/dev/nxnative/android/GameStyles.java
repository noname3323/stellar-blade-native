package dev.nxnative.android;

import android.content.Context;

/**
 * One-tap Style 1 / Style 2 presets copied from the verified RE trial for Stellar only.
 * Uses only existing per-game SharedPreferences keys (zero new keys, so Reset to defaults
 * and test_android_settings_slim stay untouched) and zero new R.string keys.
 */
final class GameStyles {
    private GameStyles() {}

    static final String STELLAR_BLADE = "0400341027E14000";

    static final class Style {
        final String shortName, name, detail;
        final int consoleMode;      // 0 Handheld, 1 Docked, -1 untouched
        final String window;        // null = default, else explicit size (e.g. "1280x720", "960x540")
        final int dlssMode;         // DlssTune.MODE_* (only for dlssGame)
        final int dlssClarity;      // 0..4 for GSR 2, -1 untouched
        final int dlssSharp;        // index into DlssTune.SHARPS (0 = Off, 2 = 10, 3 = 15)
        final int screenScale;      // DlssTune.SCREEN_SGSR1
        final boolean handheld960;  // Stellar Blade DM_UE_HANDHELD_960
        final boolean zeroPacer;    // DM_ZEROPACER when ZeroFG is used
        final boolean tlv16;        // Stellar Blade DM_UE_TLV_16
        final boolean lightDist;    // Stellar Blade DM_UE_LIGHT_DISTANCE
        final boolean coarserMeshes;// Stellar Blade DM_UE_COARSER_MESHES

        Style(String shortName, String name, String detail, int consoleMode, String window,
              int dlssMode, int dlssClarity, int dlssSharp, int screenScale, boolean handheld960,
              boolean zeroPacer, boolean tlv16, boolean lightDist, boolean coarserMeshes) {
            this.shortName = shortName;
            this.name = name;
            this.detail = detail;
            this.consoleMode = consoleMode;
            this.window = window;
            this.dlssMode = dlssMode;
            this.dlssClarity = dlssClarity;
            this.dlssSharp = dlssSharp;
            this.screenScale = screenScale;
            this.handheld960 = handheld960;
            this.zeroPacer = zeroPacer;
            this.tlv16 = tlv16;
            this.lightDist = lightDist;
            this.coarserMeshes = coarserMeshes;
        }
    }

    private static final String[] SB_OFF_OPTIONS = {
        "DM_VK_VRS_COARSE",
        "DM_UE_SHARPEN",
        "DM_UE_SKEL_LOD",
        "DM_UE_TRANSLUCENT_VOLUME_OFF"
    };

    // Calibrated on Odin 3 (Turnip_v27.0.0-R4):
    // - GSR 2 c0 + SGSR 1 (dlssSharp=0) beats FSR 3.1 by -4.6 ms GPU / -42 ms latency with zero double-sharpening grain.
    // - ZeroPacer enabled on both styles with DM_VK_SUB_SLOTS=8 and 0-draw duplicate pacer skip.
    private static final Style[] STELLAR_BLADE_STYLES = {
        new Style(
            "Style 1 · 720p Mượt & Nét",
            "Style 1 — 720p Mượt & Nét (960x540 -> 720p)",
            "Handheld 720p (75% = 960x540) · GSR 2 c0 + SGSR 1 · TLV 16 · ZeroFG + ZeroPacer",
            0, null, DlssTune.MODE_GSR2, 0, 0, DlssTune.SCREEN_SGSR1, true, true, true, true, true
        ),
        new Style(
            "Style 2 · 1080p Sắc Nét",
            "Style 2 — 1080p Sắc nét (960x540 -> 1080p)",
            "Docked 1080p (50% = 960x540) · GSR 2 c0 + SGSR 1 · TLV 16 · ZeroFG + ZeroPacer",
            1, "960x540", DlssTune.MODE_GSR2, 0, 0, DlssTune.SCREEN_SGSR1, false, true, true, true, true
        )
    };

    static Style[] of(String titleId) { return of(null, titleId); }

    static Style[] of(Context c, String titleId) {
        return STELLAR_BLADE.equals(titleId) ? STELLAR_BLADE_STYLES : new Style[0];
    }

    static boolean hasStyles(String titleId) { return STELLAR_BLADE.equals(titleId); }

    static int active(Context c, String titleId) {
        Style[] list = of(c, titleId);
        if (list.length == 0) return -1;
        Profile prof = Profile.of(titleId);
        boolean hasConsole = prof != null && prof.consoleChoice();
        boolean hasModes = prof != null && prof.modes() != null;
        boolean isDlss = Prefs.dlssGame(titleId);
        int cm = Prefs.consoleMode(c, titleId);
        boolean ownWin = Prefs.ownWindow(c, titleId);
        String win = Prefs.gameWindow(c, titleId);
        int dlss = isDlss ? GameUpscaler.dlssMode(c, titleId) : -1;
        int clarity = isDlss ? GameUpscaler.clarity(c, titleId) : -1;
        int scr = isDlss ? GameUpscaler.screen(c, titleId) : -1;
        int ndsr = isDlss ? -1 : GameUpscaler.mode(c, titleId);
        int dsharp = isDlss ? GameUpscaler.dlssSharp(c, titleId) : -1;
        boolean zp = Lsfg.zeroPacer(c, titleId);

        boolean sbTlv16 = false, sbHh960 = false, sbLightDist = false, sbCoarser = false;
        if (STELLAR_BLADE.equals(titleId)) {
            sbTlv16 = Prefs.gameOption(c, titleId, "DM_UE_TLV_16");
            sbHh960 = Prefs.gameOption(c, titleId, "DM_UE_HANDHELD_960");
            sbLightDist = Prefs.gameOption(c, titleId, "DM_UE_LIGHT_DISTANCE");
            sbCoarser = Prefs.gameOption(c, titleId, "DM_UE_COARSER_MESHES");
            for (String opt : SB_OFF_OPTIONS) {
                if (Prefs.gameOption(c, titleId, opt)) return -1;
            }
        }
        if (!Lsfg.effectiveOn(c, titleId)) return -1;
        for (int i = 0; i < list.length; i++) {
            Style s = list[i];
            boolean cmMatch = !hasConsole || s.consoleMode < 0 || cm == s.consoleMode;
            boolean winMatch = hasModes
                ? (prof.modeOf(win) == prof.modeOf(s.window))
                : (s.window == null ? !ownWin : (ownWin && s.window.equals(win)));
            boolean upMatch = isDlss
                ? (dlss == s.dlssMode && scr == s.screenScale && dsharp == s.dlssSharp &&
                   (s.dlssClarity < 0 || clarity == s.dlssClarity))
                : (ndsr == GameUpscaler.MODE_DEFAULT);
            boolean sbMatch = !STELLAR_BLADE.equals(titleId) ||
                (sbTlv16 == s.tlv16 && sbHh960 == s.handheld960 &&
                 sbLightDist == s.lightDist && sbCoarser == s.coarserMeshes);
            if (cmMatch && winMatch && upMatch && sbMatch && zp == s.zeroPacer) return i;
        }
        return -1;
    }

    static void apply(Context c, String titleId, int index) {
        Style[] list = of(c, titleId);
        if (index < 0 || index >= list.length) return;
        Style s = list[index];
        Profile prof = Profile.of(titleId);
        boolean hasConsole = prof != null && prof.consoleChoice();
        boolean isDlss = Prefs.dlssGame(titleId);

        Prefs.backToRecommended(c, titleId);
        if (hasConsole && s.consoleMode >= 0) Prefs.consoleMode(c, titleId, s.consoleMode);
        Prefs.gameWindow(c, titleId, s.window);
        if (isDlss) {
            GameUpscaler.dlssMode(c, titleId, s.dlssMode);
            if (s.dlssClarity >= 0) GameUpscaler.clarity(c, titleId, s.dlssClarity);
            GameUpscaler.dlssSharp(c, titleId, s.dlssSharp);
            GameUpscaler.screen(c, titleId, s.screenScale);
        } else {
            GameUpscaler.mode(c, titleId, GameUpscaler.MODE_DEFAULT);
        }
        Prefs.fpsCap(c, titleId, null);

        if (STELLAR_BLADE.equals(titleId)) {
            Prefs.gameOption(c, titleId, "DM_UE_TLV_16", s.tlv16);
            Prefs.gameOption(c, titleId, "DM_UE_HANDHELD_960", s.handheld960);
            Prefs.gameOption(c, titleId, "DM_UE_LIGHT_DISTANCE", s.lightDist);
            Prefs.gameOption(c, titleId, "DM_UE_COARSER_MESHES", s.coarserMeshes);
            for (String opt : SB_OFF_OPTIONS) Prefs.gameOption(c, titleId, opt, false);
        }
        if (!Lsfg.effectiveOn(c, titleId)) {
            Lsfg.pick(c, titleId, FgChoice.ZEROFG);
            Prefs.of(c).edit().putInt(OwnSetting.key("lsfg_mult", titleId), 2).commit();
        }
        Prefs.of(c).edit().putBoolean(OwnSetting.key("zeropacer", titleId), s.zeroPacer).commit();
        Prefs.customPicked(c, titleId, false);
    }
}
