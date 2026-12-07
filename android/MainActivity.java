package com.printtagweb.elegoou1;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.nfc.NdefMessage;
import android.nfc.NdefRecord;
import android.nfc.NfcAdapter;
import android.nfc.Tag;
import android.nfc.tech.Ndef;
import android.nfc.tech.NdefFormatable;
import android.os.Bundle;
import android.util.Base64;
import android.webkit.JavascriptInterface;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

public final class MainActivity extends Activity {
    private static final String HOME = "file:///android_asset/index.html";
    private WebView web;
    private NfcAdapter adapter;
    private volatile Operation pending;

    private static final class Operation {
        final int id;
        final NdefMessage message;

        Operation(int id, NdefMessage message) {
            this.id = id;
            this.message = message;
        }
    }

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);
        adapter = NfcAdapter.getDefaultAdapter(this);
        web = new WebView(this);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setAllowFileAccess(false);
        web.getSettings().setAllowContentAccess(false);
        web.getSettings().setBlockNetworkLoads(true);
        web.addJavascriptInterface(new Bridge(), "AndroidNfc");
        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                if ("https".equals(uri.getScheme()) && request.hasGesture()) {
                    startActivity(new Intent(Intent.ACTION_VIEW, uri));
                }
                return true;
            }
        });
        setContentView(web);
        web.loadUrl(HOME);
    }

    @Override
    protected void onPause() {
        Operation operation = pending;
        if (operation != null) {
            stop(operation.id);
            reply(operation.id, null, null, "NFC scan canceled while the app was in the background.");
        }
        super.onPause();
    }

    public final class Bridge {
        @JavascriptInterface
        public void scan(int id) {
            runOnUiThread(() -> start(new Operation(id, null)));
        }

        @JavascriptInterface
        public void write(int id, String text) {
            try {
                JSONArray input = new JSONArray(text);
                NdefRecord[] records = new NdefRecord[input.length()];
                for (int i = 0; i < records.length; i++) {
                    JSONObject item = input.getJSONObject(i);
                    records[i] = NdefRecord.createMime(item.getString("mediaType"),
                            Base64.decode(item.getString("data"), Base64.DEFAULT));
                }
                NdefMessage message = new NdefMessage(records);
                runOnUiThread(() -> start(new Operation(id, message)));
            } catch (Exception error) {
                reply(id, null, null, "The tag data could not be encoded.");
            }
        }

        @JavascriptInterface
        public void cancel(int id) {
            runOnUiThread(() -> stop(id));
        }
    }

    private void start(Operation operation) {
        if (adapter == null || !adapter.isEnabled()) {
            reply(operation.id, null, null, "Turn on NFC in Android Settings and try again.");
            return;
        }
        pending = operation;
        adapter.enableReaderMode(this, tag -> onTag(operation, tag),
                NfcAdapter.FLAG_READER_NFC_A | NfcAdapter.FLAG_READER_NFC_B
                | NfcAdapter.FLAG_READER_NFC_F | NfcAdapter.FLAG_READER_NFC_V, null);
    }

    private void stop(int id) {
        if (pending != null && pending.id == id) {
            pending = null;
            adapter.disableReaderMode(this);
        }
    }

    private void onTag(Operation operation, Tag tag) {
        if (pending != operation) return;
        Ndef ndef = Ndef.get(tag);
        if (operation.message == null) {
            read(operation, tag, ndef);
            return;
        }

        String error = null;
        try {
            write(operation, tag, ndef);
        } catch (Exception failure) {
            error = failure.getMessage();
            if (error == null) error = "Write failed. Hold the phone still and try again.";
        }
        String result = error;
        runOnUiThread(() -> {
            if (pending != operation) return;
            stop(operation.id);
            reply(operation.id, null, null, result);
        });
    }

    private void write(Operation operation, Tag tag, Ndef ndef) throws Exception {
        NdefMessage message = operation.message;
        if (ndef == null) {
            NdefFormatable blank = NdefFormatable.get(tag);
            if (blank == null) throw new IOException("This sticker does not support writable NDEF.");
            try (blank) {
                blank.connect();
                if (pending == operation) blank.format(message);
            }
            return;
        }
        try (ndef) {
            ndef.connect();
            if (!ndef.isWritable()) throw new IOException("This sticker is read-only.");
            if (message.getByteArrayLength() > ndef.getMaxSize()) {
                throw new IOException("This sticker is too small. Try an NTAG215 or NTAG216.");
            }
            if (pending == operation) ndef.writeNdefMessage(message);
        }
    }

    private void read(Operation operation, Tag tag, Ndef ndef) {
        try {
            if (ndef == null) throw new IOException("This sticker has no readable NDEF data.");
            JSONArray records = new JSONArray();
            try (ndef) {
                ndef.connect();
                NdefMessage message = ndef.getNdefMessage();
                if (message == null) throw new IOException("This sticker is blank.");
                for (NdefRecord record : message.getRecords()) {
                    if (record.getTnf() == NdefRecord.TNF_MIME_MEDIA) {
                        records.put(new JSONObject()
                                .put("mediaType", new String(record.getType(), StandardCharsets.US_ASCII))
                                .put("data", Base64.encodeToString(record.getPayload(), Base64.NO_WRAP)));
                    }
                }
            }
            StringBuilder serial = new StringBuilder();
            for (byte value : tag.getId()) {
                if (serial.length() > 0) serial.append(':');
                serial.append(String.format(java.util.Locale.ROOT, "%02x", value));
            }
            if (pending == operation) reply(operation.id, records, serial.toString(), null);
        } catch (Exception error) {
            if (pending == operation) reply(operation.id, null, null, error.getMessage());
        }
    }

    private void reply(int id, JSONArray records, String serial, String error) {
        try {
            JSONObject result = new JSONObject().put("id", id)
                    .put("records", records).put("serialNumber", serial).put("error", error);
            runOnUiThread(() -> web.evaluateJavascript("window.onAndroidNfc(" + result + ")", null));
        } catch (org.json.JSONException errorEncodingResponse) {
            throw new IllegalStateException(errorEncodingResponse);
        }
    }
}
