package com.example.comhcmuewhat2eat.model;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Handler;
import android.os.Looper;
import android.util.LruCache;
import android.widget.ImageView;
import com.example.comhcmuewhat2eat.R;
import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * [MVC - MODEL / UTILITY] Tải và cắt ảnh từng món ăn từ 17 file WebP Sprite Sheet (assets/foods/).
 * Tối ưu hiệu năng: giải mã bất đồng bộ trên ExecutorService + cache 2 tầng LruCache (tileCache & sheetCache).
 */
public class FoodImageLoader {
    private static final int MAX_MEMORY_KB = (int) (Runtime.getRuntime().maxMemory() / 1024);
    private static final int TILE_CACHE_KB = Math.max(4 * 1024, MAX_MEMORY_KB / 8);
    private static final int SHEET_CACHE_KB = Math.max(4 * 1024, MAX_MEMORY_KB / 8);

    private static final LruCache<Integer, Bitmap> tileCache = new LruCache<>(TILE_CACHE_KB) {
        @Override
        protected int sizeOf(Integer key, Bitmap value) {
            return Math.max(1, value.getByteCount() / 1024);
        }
    };

    private static final LruCache<String, Bitmap> sheetCache = new LruCache<>(SHEET_CACHE_KB) {
        @Override
        protected int sizeOf(String key, Bitmap value) {
            return Math.max(1, value.getByteCount() / 1024);
        }
    };

    private static final ExecutorService executor = Executors.newFixedThreadPool(2);
    private static final Handler mainHandler = new Handler(Looper.getMainLooper());

    public static void loadDishBitmapAsync(Context context, int imageId, ImageView target) {
        if (target == null) return;
        target.setTag(imageId);

        if (imageId < 0) {
            target.setImageResource(R.drawable.ic_custom_dish);
            return;
        }

        Bitmap cached = tileCache.get(imageId);
        if (cached != null && !cached.isRecycled()) {
            target.setImageBitmap(cached);
            return;
        }

        target.setImageDrawable(null);
        final Context appContext = context.getApplicationContext();
        final WeakReference<ImageView> targetRef = new WeakReference<>(target);

        executor.execute(() -> {
            Bitmap bmp = getDishBitmap(appContext, imageId);
            if (bmp == null) return;
            mainHandler.post(() -> {
                ImageView iv = targetRef.get();
                if (iv != null && Integer.valueOf(imageId).equals(iv.getTag())) {
                    iv.setImageBitmap(bmp);
                }
            });
        });
    }

    public static Bitmap getDishBitmap(Context context, int imageId) {
        if (imageId < 0) return null;

        Bitmap cachedTile = tileCache.get(imageId);
        if (cachedTile != null && !cachedTile.isRecycled()) {
            return cachedTile;
        }

        boolean common = imageId >= 120;
        boolean lunch = imageId >= 72 && !common;
        boolean expanded = imageId >= 36;

        String atlas;
        int index;
        int cols;
        int rows;

        if (common) {
            atlas = "food-common-" + ((imageId - 120) / 12) + ".webp";
            index = (imageId - 120) % 12;
            cols = 4;
            rows = 3;
        } else if (lunch) {
            atlas = "food-lunch-" + ((imageId - 72) / 12) + ".webp";
            index = (imageId - 72) % 12;
            cols = 4;
            rows = 3;
        } else if (expanded) {
            atlas = "food-expanded-" + ((imageId - 36) / 12) + ".webp";
            index = (imageId - 36) % 12;
            cols = 4;
            rows = 3;
        } else {
            atlas = "food-hd-" + (imageId / 4) + ".webp";
            index = imageId % 4;
            cols = 2;
            rows = 2;
        }

        Bitmap sheet = loadSheet(context.getApplicationContext(), atlas);
        if (sheet == null) return null;

        int col = index % cols;
        int row = index / cols;
        int tileW = sheet.getWidth() / cols;
        int tileH = sheet.getHeight() / rows;
        int cropH = common ? (int) (tileH * 0.96f) : (lunch ? (int) (tileH * 0.93f) : tileH);

        Bitmap tile = Bitmap.createBitmap(sheet, col * tileW, row * tileH, tileW, cropH);
        tileCache.put(imageId, tile);
        return tile;
    }

    private static Bitmap loadSheet(Context context, String fileName) {
        Bitmap cached = sheetCache.get(fileName);
        if (cached != null && !cached.isRecycled()) {
            return cached;
        }
        synchronized (sheetCache) {
            cached = sheetCache.get(fileName);
            if (cached != null && !cached.isRecycled()) {
                return cached;
            }
            try (InputStream is = context.getAssets().open("foods/" + fileName)) {
                Bitmap bmp = BitmapFactory.decodeStream(is);
                if (bmp != null) {
                    sheetCache.put(fileName, bmp);
                }
                return bmp;
            } catch (Exception e) {
                return null;
            }
        }
    }
}
