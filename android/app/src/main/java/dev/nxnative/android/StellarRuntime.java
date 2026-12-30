package dev.nxnative.android;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Xml;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.List;
import org.xmlpull.v1.XmlPullParser;

/** Runtime defaults and the compute supplement of the verified RE trial. */
final class StellarRuntime {
    private StellarRuntime() {}

    /** Seed fresh settings once; existing player choices and later resets win. */
    static void defaults(Context context) {
        SharedPreferences prefs = Prefs.of(context);
        String marker = "stellar_re_defaults_v1";
        if (prefs.getBoolean(marker, false)) return;
        SharedPreferences.Editor edit = prefs.edit();
        try (InputStream in = context.getAssets().open("stellar_runtime/render_defaults.xml")) {
            XmlPullParser xml = Xml.newPullParser();
            xml.setInput(in, "UTF-8");
            for (int event = xml.next(); event != XmlPullParser.END_DOCUMENT; event = xml.next()) {
                if (event != XmlPullParser.START_TAG) continue;
                String key = xml.getAttributeValue(null, "name");
                if (key == null || prefs.contains(key)) continue;
                String value = xml.getAttributeValue(null, "value");
                switch (xml.getName()) {
                    case "boolean": edit.putBoolean(key, Boolean.parseBoolean(value)); break;
                    case "int": edit.putInt(key, Integer.parseInt(value)); break;
                    case "float": edit.putFloat(key, Float.parseFloat(value)); break;
                    case "string": edit.putString(key, xml.nextText()); break;
                }
            }
            edit.putBoolean(marker, true).commit();
        } catch (Exception e) {
            android.util.Log.w("StellarRuntime", "Reference defaults not installed", e);
        }
    }

    static void apply(Context context, String id, List<String> env) throws IOException {
        if (!"0400341027E14000".equals(id)) return;
        // Copied from the trial's per-game environment. User overrides follow.
        env.add("DM_VK_PLACE_LAZY=0");
        env.add("DM_AUDIO_CONTINUITY=1");
        env.add("DM_VK_POOL_UPDATE_WAIT=0");
        if (env.stream().anyMatch(s -> s.startsWith("DM_VK_MOD_SHLIB="))) return;
        // A versioned file avoids re-copying 48 MiB on each start. No driver or
        // external Lossless library is shipped or selected here.
        File dir = new File(context.getFilesDir(), "compatibility/stellar-re-8bbec5e176c6759e");
        File library = new File(dir, "dmsh_vk.lib");
        if (!library.isFile() || library.length() != 50812166L) {
            Files.createDirectories(dir.toPath());
            File temp = new File(dir, "dmsh_vk.lib.new");
            try (InputStream in = context.getAssets().open("stellar_runtime/dmsh_vk.lib")) {
                Files.copy(in, temp.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
            if (temp.length() != 50812166L) throw new IOException("Incomplete Stellar compute supplement");
            Files.move(temp.toPath(), library.toPath(), StandardCopyOption.REPLACE_EXISTING);
        }
        env.add("DM_VK_MOD_SHLIB=" + library.getPath());
    }
}
