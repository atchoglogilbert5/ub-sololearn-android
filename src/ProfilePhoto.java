package com.ub.sololearn;

import android.content.ContentResolver;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.ImageDecoder;
import android.net.Uri;
import android.os.Build;
import android.util.AtomicFile;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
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

    byte[] readBytes() throws IOException {
        try (InputStream input = file.openRead();
                ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[4096];
            int count;
            while ((count = input.read(buffer)) != -1) {
                if (output.size() + count > 1024 * 1024)
                    throw new IOException("Profile picture is too large.");
                output.write(buffer, 0, count);
            }
            return output.toByteArray();
        } catch (FileNotFoundException missing) {
            if (file.getBaseFile().exists()) throw missing;
            return null;
        }
    }

    void restore(byte[] bytes) throws IOException {
        if (bytes.length < 3 || bytes.length > 1024 * 1024
                || (bytes[0] & 255) != 255 || (bytes[1] & 255) != 216)
            throw new IOException("Invalid cloud profile picture.");
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        BitmapFactory.decodeByteArray(bytes, 0, bytes.length, options);
        if (options.outWidth < 1 || options.outHeight < 1
                || options.outWidth > MAX_SIDE || options.outHeight > MAX_SIDE)
            throw new IOException("Invalid cloud profile picture dimensions.");
        Bitmap decoded = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
        if (decoded == null) throw new IOException("Invalid cloud profile picture.");
        decoded.recycle();
        FileOutputStream output = null;
        try {
            output = file.startWrite();
            output.write(bytes);
            file.finishWrite(output);
        } catch (IOException | RuntimeException error) {
            if (output != null) file.failWrite(output);
            throw error;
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
