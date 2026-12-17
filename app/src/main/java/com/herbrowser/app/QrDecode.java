package com.herbrowser.app;

import android.graphics.Bitmap;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.BinaryBitmap;
import com.google.zxing.DecodeHintType;
import com.google.zxing.LuminanceSource;
import com.google.zxing.MultiFormatReader;
import com.google.zxing.RGBLuminanceSource;
import com.google.zxing.common.GlobalHistogramBinarizer;
import com.google.zxing.common.HybridBinarizer;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

/** Поиск и чтение QR-кода на готовом изображении (фото из галереи). */
final class QrDecode {
    private QrDecode() {
    }

    static String decode(Bitmap src) {
        if (src == null) return null;
        Bitmap b = src;
        int w = src.getWidth();
        int h = src.getHeight();
        int max = 1600;
        if (Math.max(w, h) > max) {
            float s = (float) max / Math.max(w, h);
            b = Bitmap.createScaledBitmap(src, Math.max(1, Math.round(w * s)), Math.max(1, Math.round(h * s)), true);
        }
        String t = tryDecode(b);
        if (t == null) {
            // уменьшенная копия иногда читается лучше большой
            Bitmap small = Bitmap.createScaledBitmap(b, Math.max(1, b.getWidth() / 2), Math.max(1, b.getHeight() / 2), true);
            t = tryDecode(small);
        }
        return t;
    }

    private static String tryDecode(Bitmap b) {
        int w = b.getWidth();
        int h = b.getHeight();
        int[] px = new int[w * h];
        b.getPixels(px, 0, w, 0, 0, w, h);
        LuminanceSource ls = new RGBLuminanceSource(w, h, px);
        Map<DecodeHintType, Object> hints = new EnumMap<DecodeHintType, Object>(DecodeHintType.class);
        hints.put(DecodeHintType.POSSIBLE_FORMATS, Collections.singletonList(BarcodeFormat.QR_CODE));
        hints.put(DecodeHintType.TRY_HARDER, Boolean.TRUE);
        MultiFormatReader reader = new MultiFormatReader();
        reader.setHints(hints);
        LuminanceSource[] sources = {ls, ls.invert()};
        for (LuminanceSource s : sources) {
            for (int k = 0; k < 2; k++) {
                BinaryBitmap bb = new BinaryBitmap(k == 0 ? new HybridBinarizer(s) : new GlobalHistogramBinarizer(s));
                try {
                    return reader.decodeWithState(bb).getText();
                } catch (Exception e) {
                    // в этом варианте кода нет
                } finally {
                    reader.reset();
                }
            }
        }
        return null;
    }
}
