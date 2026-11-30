package com.example.duality;

import android.graphics.Bitmap;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

/**
 * Cover game yang dipilih dari galeri disimpan sebagai file di folder internal app
 * (filesDir/covers). Data lama yang berupa link http(s) tetap bisa ditampilkan.
 */
public class CoverUtils {

    private static final String DIR = "covers";
    private static final String PREFIX = "cover_";

    public static boolean hasImage(String value) {
        return value != null && !value.trim().isEmpty();
    }

    /** true kalau nilainya path file lokal (bukan link http/https dan tidak kosong). */
    public static boolean isLocal(String value) {
        if (!hasImage(value)) return false;
        String v = value.trim();
        return !v.startsWith("http://") && !v.startsWith("https://");
    }

    /** Simpan bitmap dan kembalikan path-nya (null jika gagal). */
    public static String save(File filesDir, Bitmap bitmap) {
        File dir = new File(filesDir, DIR);
        if (!dir.exists() && !dir.mkdirs()) return null;
        File out = new File(dir, PREFIX + System.currentTimeMillis() + ".jpg");
        try (FileOutputStream fos = new FileOutputStream(out)) {
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, fos);
        } catch (IOException e) {
            return null;
        }
        return out.getAbsolutePath();
    }

    /** Hapus file cover lokal. Link http(s) dan file di luar folder covers diabaikan. */
    public static void delete(String path) {
        if (!isLocal(path)) return;
        File f = new File(path.trim());
        File parent = f.getParentFile();
        if (parent != null && DIR.equals(parent.getName()) && f.getName().startsWith(PREFIX)) {
            //noinspection ResultOfMethodCallIgnored
            f.delete();
        }
    }
}
