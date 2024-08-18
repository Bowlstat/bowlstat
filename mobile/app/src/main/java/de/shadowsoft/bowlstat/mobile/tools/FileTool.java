package de.shadowsoft.bowlstat.mobile.tools;

import android.content.ContentResolver;
import android.content.Context;
import android.net.Uri;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

public class FileTool {

    public static File getFileFromUri(Context context, Uri uri) {
        File file = null;
        try {
            ContentResolver contentResolver = context.getContentResolver();
            InputStream inputStream = contentResolver.openInputStream(uri);

            // Erstelle eine temporäre Datei
            file = new File(context.getCacheDir(), "tempfile");
            OutputStream outputStream = new FileOutputStream(file);

            // Kopiere die Datei vom InputStream in die temporäre Datei
            byte[] buffer = new byte[1024];
            int length;
            while ((length = inputStream.read(buffer)) > 0) {
                outputStream.write(buffer, 0, length);
            }

            outputStream.close();
            inputStream.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return file;
    }
}

