// SPDX-License-Identifier: GPL-3.0-or-later

package dev.idroid.plus333;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;

import java.io.File;
import java.io.FileNotFoundException;

/**
 * The downloaded update APK shared with the package installer. The file lives in the app's
 * private files directory; the installer gets a read-only grant through this provider's URI.
 * No androidx FileProvider: this app builds without Gradle, so the provider serves the file
 * directly like LogProvider serves the log archives.
 */
public final class UpdateApkProvider extends ContentProvider {
    static final String AUTHORITY = "dev.idroid.plus333.update-file";
    static final String APK_NAME = "update.apk";

    static File file(Context c) {
        return new File(c.getFilesDir(), APK_NAME);
    }

    static Uri uri(Context c) {
        return new Uri.Builder().scheme("content").authority(AUTHORITY)
                .appendPath(APK_NAME).build();
    }

    private File file(Uri uri) throws FileNotFoundException {
        String name = uri.getLastPathSegment();
        if (!APK_NAME.equals(name)) throw new FileNotFoundException(String.valueOf(uri));
        File f = file(getContext());
        if (!f.isFile()) throw new FileNotFoundException(String.valueOf(uri));
        return f;
    }

    @Override
    public boolean onCreate() {
        return true;
    }

    @Override
    public String getType(Uri uri) {
        return "application/vnd.android.package-archive";
    }

    @Override
    public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
        if (!"r".equals(mode)) throw new SecurityException("read-only: " + uri);
        return ParcelFileDescriptor.open(file(uri), ParcelFileDescriptor.MODE_READ_ONLY);
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection, String[] args, String order) {
        File f;
        try {
            f = file(uri);
        } catch (FileNotFoundException e) {
            return null;
        }
        if (projection == null) projection = new String[] {OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE};
        java.util.List<String> columns = new java.util.ArrayList<>();
        java.util.List<Object> values = new java.util.ArrayList<>();
        for (String col : projection) {
            if (OpenableColumns.DISPLAY_NAME.equals(col)) { columns.add(col); values.add(f.getName()); }
            else if (OpenableColumns.SIZE.equals(col)) { columns.add(col); values.add(f.length()); }
        }
        MatrixCursor c = new MatrixCursor(columns.toArray(new String[0]), 1);
        c.addRow(values.toArray());
        return c;
    }

    @Override
    public Uri insert(Uri uri, ContentValues values) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int delete(Uri uri, String selection, String[] args) {
        throw new UnsupportedOperationException();
    }

    @Override
    public int update(Uri uri, ContentValues values, String selection, String[] args) {
        throw new UnsupportedOperationException();
    }
}
