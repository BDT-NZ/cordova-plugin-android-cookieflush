package nz.bdt.androidcookieflush;

import android.util.Log;
import android.webkit.CookieManager;

import org.apache.cordova.CordovaPlugin;
import org.apache.cordova.CallbackContext;
import org.json.JSONArray;

public class CookieFlush extends CordovaPlugin {
    private static final String TAG = "CookieFlush";

    @Override
    public boolean execute(String action, JSONArray args, final CallbackContext callbackContext) {
        if ("flush".equals(action)) {
            // CookieManager.flush() blocks and may perform disk I/O — run it off the UI/WebCore thread.
            cordova.getThreadPool().execute(new Runnable() {
                public void run() {
                    if (flushSafe()) {
                        callbackContext.success();
                    } else {
                        callbackContext.error("CookieManager.flush failed");
                    }
                }
            });
            return true;
        }
        return false;
    }

    // Deliberately synchronous in the lifecycle hooks below: the flush must finish before the
    // process is torn down. flush() takes only a few ms, so jank during pause/destroy is moot.
    private boolean flushSafe() {
        try {
            CookieManager.getInstance().flush();
            Log.d(TAG, "cookies flushed");
            return true;
        } catch (Throwable t) {
            // getInstance() can throw if the WebView provider is being updated.
            Log.w(TAG, "flush failed: " + t.getMessage());
            return false;
        }
    }

    @Override
    public void onPause(boolean multitasking) {
        super.onPause(multitasking);
        flushSafe();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        flushSafe();
    }
}
