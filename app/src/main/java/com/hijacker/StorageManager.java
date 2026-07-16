package com.hijacker;

import android.content.Context;
import android.os.Build;
import android.os.Environment;
import android.util.Log;

import androidx.core.content.ContextCompat;

import java.io.File;

/**
 * Utility class to handle storage paths safely on all Android versions including Android 15+
 */
public final class StorageManager {
    private static final String TAG = "HIJACKER/StorageManager";

    private StorageManager() {}

    /**
     * Get the Hijacker app data directory, handling Android 15 scoped storage properly
     * Returns app-specific external cache directory on Android 15+ if MANAGE_EXTERNAL_STORAGE not granted
     * Falls back to external storage on older Android versions
     */
    public static File getHijackerDataDirectory(Context context) {
        if (context == null) {
            Log.e(TAG, "Context is null");
            return null;
        }

        // Android 15+ or any version with strict storage requirements
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) { // Android 15 = API 35
            // First, try to use the app-specific external directory (no special permission needed)
            File appExternalDir = new File(context.getExternalFilesDir(null), "Hijacker");
            if (!appExternalDir.exists()) {
                if (!appExternalDir.mkdirs()) {
                    Log.e(TAG, "Failed to create app external directory: " + appExternalDir.getAbsolutePath());
                    return null;
                }
            }
            Log.d(TAG, "Using app-specific external directory: " + appExternalDir.getAbsolutePath());
            return appExternalDir;
        }

        // Android 11-14: Try to use MANAGE_EXTERNAL_STORAGE if available
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) { // Android 11+
            if (Environment.isExternalStorageManager()) {
                // User granted MANAGE_EXTERNAL_STORAGE, use full external storage
                File externalDir = new File(Environment.getExternalStorageDirectory(), "Hijacker");
                if (!externalDir.exists()) {
                    if (!externalDir.mkdirs()) {
                        Log.e(TAG, "Failed to create external directory: " + externalDir.getAbsolutePath());
                        return null;
                    }
                }
                Log.d(TAG, "Using external storage directory (MANAGE_EXTERNAL_STORAGE granted): " + externalDir.getAbsolutePath());
                return externalDir;
            } else {
                // Fall back to app-specific directory
                File appExternalDir = new File(context.getExternalFilesDir(null), "Hijacker");
                if (!appExternalDir.exists()) {
                    if (!appExternalDir.mkdirs()) {
                        Log.e(TAG, "Failed to create app external directory: " + appExternalDir.getAbsolutePath());
                        return null;
                    }
                }
                Log.d(TAG, "Using app-specific external directory (fallback): " + appExternalDir.getAbsolutePath());
                return appExternalDir;
            }
        }

        // Android 6-10: Standard external storage with READ/WRITE_EXTERNAL_STORAGE
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) { // Android 6+
            // Check if we have READ_EXTERNAL_STORAGE permission
            if (ContextCompat.checkSelfPermission(context, android.Manifest.permission.READ_EXTERNAL_STORAGE)
                    != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                Log.w(TAG, "READ_EXTERNAL_STORAGE not granted, using app-specific directory");
                File appExternalDir = new File(context.getExternalFilesDir(null), "Hijacker");
                if (!appExternalDir.exists()) {
                    if (!appExternalDir.mkdirs()) {
                        Log.e(TAG, "Failed to create app external directory: " + appExternalDir.getAbsolutePath());
                        return null;
                    }
                }
                return appExternalDir;
            }
        }

        // Android 5 and below: Direct external storage access
        File externalDir = new File(Environment.getExternalStorageDirectory(), "Hijacker");
        if (!externalDir.exists()) {
            if (!externalDir.mkdirs()) {
                Log.e(TAG, "Failed to create external directory: " + externalDir.getAbsolutePath());
                return null;
            }
        }
        Log.d(TAG, "Using external storage directory: " + externalDir.getAbsolutePath());
        return externalDir;
    }

    /**
     * Create a directory safely with logging
     */
    public static boolean createDirectoryIfNeeded(File dir) {
        if (dir == null) {
            Log.e(TAG, "Directory path is null");
            return false;
        }

        if (dir.exists() && dir.isDirectory()) {
            return true;
        }

        if (dir.mkdirs()) {
            Log.d(TAG, "Created directory: " + dir.getAbsolutePath());
            return true;
        } else {
            Log.e(TAG, "Failed to create directory: " + dir.getAbsolutePath());
            return false;
        }
    }
}
