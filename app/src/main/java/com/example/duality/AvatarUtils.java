package com.example.duality;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.widget.ImageView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

/** Memuat foto profil: bisa dari link http(s) (data lama) atau file lokal hasil pilih galeri. */
public class AvatarUtils {

    public static boolean hasImage(String value) {
        return value != null && !value.trim().isEmpty();
    }

    public static void load(String value, ImageView view) {
        if (value == null || value.trim().isEmpty()) return;
        String v = value.trim();
        if (v.startsWith("http://") || v.startsWith("https://")) {
            ImageUtils.loadImage(v, view);
            return;
        }
        Bitmap bmp = BitmapFactory.decodeFile(v);
        if (bmp != null) view.setImageBitmap(bmp);
    }

    /** Simpan bitmap ke folder internal app dan kembalikan path-nya (null jika gagal). */
    public static String save(File dir, int userId, Bitmap bitmap) {
        File out = new File(dir, "avatar_" + userId + "_" + System.currentTimeMillis() + ".jpg");
        try (FileOutputStream fos = new FileOutputStream(out)) {
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, fos);
        } catch (IOException e) {
            return null;
        }
        // hapus avatar lama milik user yang sama
        File[] old = dir.listFiles((d, name) -> name.startsWith("avatar_" + userId + "_") && !name.equals(out.getName()));
        if (old != null) for (File f : old) f.delete();
        return out.getAbsolutePath();
    }
}
