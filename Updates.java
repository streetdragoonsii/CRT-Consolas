package es.crt.consolas;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;

final class Updates {
    static final String RELEASES = "https://github.com/streetdragoonsii/CRT-Consolas/releases/";
    static final String LATEST = RELEASES + "latest";

    static boolean valid(String version) {
        return version != null && version.matches("[0-9]{1,8}(\\.[0-9]{1,8}){1,2}");
    }

    static boolean newer(String candidate, String installed) {
        if (!valid(candidate) || !valid(installed)) return false;
        String[] x = candidate.split("\\."), y = installed.split("\\.");
        for (int i = 0; i < 3; i++) {
            int a = i < x.length ? Integer.parseInt(x[i]) : 0;
            int b = i < y.length ? Integer.parseInt(y[i]) : 0;
            if (a != b) return a > b;
        }
        return false;
    }

    static boolean due(long now, long last, boolean failed) {
        return last <= 0 || last > now || now - last >= (failed ? 3600000L : 86400000L);
    }

    static String latest() throws IOException {
        HttpURLConnection c = (HttpURLConnection) new URL(LATEST).openConnection();
        try {
            c.setRequestMethod("HEAD");
            c.setInstanceFollowRedirects(false);
            c.setConnectTimeout(6000);
            c.setReadTimeout(6000);
            c.setUseCaches(false);
            c.setRequestProperty("User-Agent", "CRTsim-AndroidTV");
            int code = c.getResponseCode();
            String target = c.getHeaderField("Location");
            if (code < 300 || code >= 400 || target == null) throw new IOException("No release");
            String prefix = RELEASES + "tag/";
            String address = new URL(c.getURL(), target).toString();
            if (!address.startsWith(prefix)) throw new IOException("Unexpected redirect");
            String name = address.substring(prefix.length()).replaceFirst("^v", "");
            if (!valid(name)) throw new IOException("Unexpected version");
            return name;
        } finally {
            c.disconnect();
        }
    }
}