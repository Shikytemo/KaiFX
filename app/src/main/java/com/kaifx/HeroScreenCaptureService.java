package com.kaifx;

import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.graphics.Bitmap;
import android.graphics.PixelFormat;
import android.hardware.display.DisplayManager;
import android.hardware.display.VirtualDisplay;
import android.media.Image;
import android.media.ImageReader;
import android.media.projection.MediaProjection;
import android.media.projection.MediaProjectionManager;
import android.os.Build;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.view.WindowManager;

import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;

import java.nio.ByteBuffer;
import java.util.concurrent.atomic.AtomicBoolean;

public class HeroScreenCaptureService extends Service {
    public static final String ACTION_DRAFT_SCAN = "com.kaifx.ACTION_DRAFT_SCAN";
    public static volatile boolean running = false;
    public static volatile Bitmap lastFrame = null;
    public static volatile String lastError = "";
    public static volatile String lastDetected = "";

    private MediaProjection projection;
    private VirtualDisplay display;
    private ImageReader reader;
    private HandlerThread thread;
    private Handler handler;
    private TextRecognizer recognizer;
    private long lastProcess = 0;
    private final AtomicBoolean busy = new AtomicBoolean(false);
    private String lastBroadcastPicks = "";

    @Override public IBinder onBind(Intent intent) { return null; }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent == null) { stopSelf(); return START_NOT_STICKY; }
        if (running) return START_STICKY;
        startForeNotification();
        int resultCode = intent.getIntExtra("resultCode", 0);
        Intent data = intent.getParcelableExtra("data");
        if (data == null) { stopSelf(); return START_NOT_STICKY; }
        try {
            MediaProjectionManager mpm = (MediaProjectionManager) getSystemService(Context.MEDIA_PROJECTION_SERVICE);
            if (mpm == null) { lastError = "MediaProjection unavailable"; stopSelf(); return START_NOT_STICKY; }
            projection = mpm.getMediaProjection(resultCode, data);
            if (projection == null) { lastError = "MediaProjection permission denied"; stopSelf(); return START_NOT_STICKY; }
            thread = new HandlerThread("KaiFXDraftScan");
            thread.start();
            handler = new Handler(thread.getLooper());
            recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);
            projection.registerCallback(new MediaProjection.Callback() {
                @Override public void onStop() { stopSelf(); }
            }, new Handler(Looper.getMainLooper()));
            startVirtualDisplay();
            running = true;
            lastError = "";
            broadcast();
        } catch (Exception e) {
            lastError = e.getMessage() == null ? "Unable to start capture" : e.getMessage();
            stopSelf();
        }
        return START_STICKY;
    }

    private void startForeNotification() {
        try {
            if (Build.VERSION.SDK_INT >= 29) {
                startForeground(NotificationHelper.ID_CAPTURE, NotificationHelper.captureNotification(this),
                        ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION);
            } else {
                startForeground(NotificationHelper.ID_CAPTURE, NotificationHelper.captureNotification(this));
            }
        } catch (Exception e) {
            lastError = "Foreground service failed: " + e.getMessage();
        }
    }

    private void startVirtualDisplay() {
        WindowManager wm = (WindowManager) getSystemService(Context.WINDOW_SERVICE);
        DisplayMetrics dm = new DisplayMetrics();
        wm.getDefaultDisplay().getRealMetrics(dm);
        int density = dm.densityDpi;
        int width = dm.widthPixels;
        int height = dm.heightPixels;
        reader = ImageReader.newInstance(width, height, PixelFormat.RGBA_8888, 2);
        reader.setOnImageAvailableListener(r -> onImage(r), handler);
        display = projection.createVirtualDisplay("KaiFX_DraftScan", width, height, density,
                DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR, reader.getSurface(), null, handler);
    }

    private void onImage(ImageReader r) {
        Image image = null;
        Bitmap bitmap = null;
        try {
            image = r.acquireLatestImage();
            if (image == null) return;
            long now = System.currentTimeMillis();
            if (now - lastProcess < 1400 || busy.get()) return;
            lastProcess = now;
            Image.Plane[] planes = image.getPlanes();
            ByteBuffer buffer = planes[0].getBuffer();
            int pixelStride = planes[0].getPixelStride();
            int rowStride = planes[0].getRowStride();
            int rowPadding = rowStride - pixelStride * image.getWidth();
            int bmpWidth = image.getWidth() + rowPadding / pixelStride;
            bitmap = Bitmap.createBitmap(bmpWidth, image.getHeight(), Bitmap.Config.ARGB_8888);
            bitmap.copyPixelsFromBuffer(buffer);
            if (bmpWidth != image.getWidth()) {
                bitmap = Bitmap.createBitmap(bitmap, 0, 0, image.getWidth(), image.getHeight());
            }
            int maxW = 720;
            if (bitmap.getWidth() > maxW) {
                int h = Math.round(bitmap.getHeight() * (maxW / (float) bitmap.getWidth()));
                Bitmap scaled = Bitmap.createScaledBitmap(bitmap, maxW, h, true);
                bitmap.recycle();
                bitmap = scaled;
            }
            lastFrame = bitmap;
            busy.set(true);
            final Bitmap ocrBmp = bitmap;
            InputImage input = InputImage.fromBitmap(ocrBmp, 0);
            recognizer.process(input)
                    .addOnSuccessListener(text -> {
                        String all = text.getText();
                        String hits = DataRepository.get(this).detectHeroes(all);
                        lastDetected = hits;
                        if (!hits.isEmpty()) {
                            VaultStore.get(this).setLastDetectedPicks(hits);
                        }
                        if (!hits.equals(lastBroadcastPicks) || !hits.isEmpty()) {
                            lastBroadcastPicks = hits;
                            broadcast();
                        }
                        busy.set(false);
                    })
                    .addOnFailureListener(e -> {
                        lastError = "OCR: " + e.getMessage();
                        busy.set(false);
                        broadcast();
                    });
        } catch (Exception e) {
            lastError = "Capture: " + e.getMessage();
            busy.set(false);
        } finally {
            if (image != null) { try { image.close(); } catch (Exception ignored) {} }
        }
    }

    private void broadcast() {
        Intent i = new Intent(ACTION_DRAFT_SCAN).setPackage(getPackageName());
        sendBroadcast(i);
    }

    @Override public void onDestroy() {
        running = false;
        try { broadcast(); } catch (Exception ignored) {}
        try { if (display != null) display.release(); } catch (Exception ignored) {}
        try { if (reader != null) reader.close(); } catch (Exception ignored) {}
        try { if (projection != null) projection.stop(); } catch (Exception ignored) {}
        try { if (recognizer != null) recognizer.close(); } catch (Exception ignored) {}
        try { if (thread != null) thread.quitSafely(); } catch (Exception ignored) {}
        lastFrame = null;
        super.onDestroy();
    }
}
