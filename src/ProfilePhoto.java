package com.ub.sololearn;

import android.content.ContentResolver;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.ImageDecoder;
import android.net.Uri;
import android.os.Build;
import android.util.AtomicFile;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

final class ProfilePhoto {
    private static final int MAX_SIDE = 512;
    private final AtomicFile file;

    ProfilePhoto(File directory) {
        file = new AtomicFile(new File(directory, "profile-photo.jpg"));
    }

    Bitmap load() {
        try (InputStream input = file.openRead()) {
            return BitmapFactory.decodeStream(input);
        } catch (IOException ignored) {
            return null;
        }
    }

    void save(ContentResolver resolver, Uri source) throws IOException {
        Bitmap photo;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            photo = ImageDecoder.decodeBitmap(ImageDecoder.createSource(resolver, source), (decoder, info, src) -> {
                int width = info.getSize().getWidth();
                int height = info.getSize().getHeight();
                float scale = Math.min(1f, (float) MAX_SIDE / Math.max(width, height));
                decoder.setTargetSize(Math.max(1, Math.round(width * scale)),
                    Math.max(1, Math.round(height * scale)));
                decoder.setAllocator(ImageDecoder.ALLOCATOR_SOFTWARE);
            });
        } else {
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            try (InputStream input = resolver.openInputStream(source)) {
                BitmapFactory.decodeStream(input, null, options);
            }
            options.inSampleSize = 1;
            while (Math.max(options.outWidth, options.outHeight) / options.inSampleSize > MAX_SIDE) {
                options.inSampleSize *= 2;
            }
            options.inJustDecodeBounds = false;
            try (InputStream input = resolver.openInputStream(source)) {
                photo = BitmapFactory.decodeStream(input, null, options);
            }
        }
        if (photo == null) throw new IOException("Could not read the picture.");
        FileOutputStream output = null;
        try {
            output = file.startWrite();
            if (!photo.compress(Bitmap.CompressFormat.JPEG, 90, output)) {
                throw new IOException("Could not save the picture.");
            }
            file.finishWrite(output);
        } catch (IOException | RuntimeException failure) {
            if (output != null) file.failWrite(output);
            throw failure;
        } finally {
            photo.recycle();
        }
    }
}
