package com.orangnoob.belajarmandarin

import android.content.ContentValues
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.util.Base64
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.DownloadListener
import android.webkit.JavascriptInterface
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    private lateinit var webView: WebView
    private var fileChooserCallback: ValueCallback<Array<Uri>>? = null

    private val filePicker = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val callback = fileChooserCallback
        fileChooserCallback = null
        callback?.onReceiveValue(
            WebChromeClient.FileChooserParams.parseResult(result.resultCode, result.data)
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)

        window.statusBarColor = android.graphics.Color.rgb(46, 70, 54)
        window.navigationBarColor = android.graphics.Color.rgb(28, 42, 33)

        webView = WebView(this).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.databaseEnabled = true
            settings.allowFileAccess = true
            settings.allowContentAccess = true
            settings.mediaPlaybackRequiresUserGesture = false
            settings.javaScriptCanOpenWindowsAutomatically = false
            settings.setSupportMultipleWindows(false)
            settings.loadsImagesAutomatically = true
            settings.mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_NEVER_ALLOW
            CookieManager.getInstance().setAcceptCookie(true)
            addJavascriptInterface(AndroidFileBridge(), "AndroidFileBridge")
            webChromeClient = object : WebChromeClient() {
                override fun onShowFileChooser(
                    view: WebView?,
                    filePathCallback: ValueCallback<Array<Uri>>?,
                    fileChooserParams: FileChooserParams?
                ): Boolean {
                    fileChooserCallback?.onReceiveValue(null)
                    fileChooserCallback = filePathCallback
                    return try {
                        val intent = fileChooserParams?.createIntent()
                            ?: Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                                addCategory(Intent.CATEGORY_OPENABLE)
                                type = "*/*"
                            }
                        filePicker.launch(intent)
                        true
                    } catch (_: Exception) {
                        fileChooserCallback?.onReceiveValue(null)
                        fileChooserCallback = null
                        false
                    }
                }
            }
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                    val uri = request?.url ?: return false
                    if (uri.scheme == "http" || uri.scheme == "https" || uri.scheme == "file") return false
                    return try {
                        startActivity(Intent(Intent.ACTION_VIEW, uri))
                        true
                    } catch (_: Exception) {
                        true
                    }
                }

                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    installExportBridge()
                }
            }
            setDownloadListener(DownloadListener { url, userAgent, contentDisposition, mimeType, _ ->
                downloadUrl(url, userAgent, contentDisposition, mimeType)
            })
        }

        WebView.setWebContentsDebuggingEnabled(BuildConfig.DEBUG)
        setContentView(webView)
        webView.loadUrl("file:///android_asset/index.html")

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (webView.canGoBack()) {
                    webView.goBack()
                    return
                }
                webView.evaluateJavascript(
                    """
                    (function() {
                      var modal = document.getElementById('mw');
                      var drawer = document.getElementById('dw');
                      var mobileSheet = document.getElementById('mobileSheet');
                      if (mobileSheet && mobileSheet.classList.contains('open')) {
                        var closeSheet = document.querySelector('[data-a="mobileclose"]');
                        if (closeSheet) closeSheet.click();
                        return 'handled';
                      }
                      if ((modal && modal.classList.contains('open')) ||
                          (drawer && drawer.classList.contains('open'))) {
                        document.dispatchEvent(new KeyboardEvent('keydown', {key:'Escape', bubbles:true}));
                        return 'handled';
                      }
                      if (typeof PAGE !== 'undefined' && PAGE !== 'home' && typeof go === 'function') {
                        go('home');
                        return 'handled';
                      }
                      return 'exit';
                    })();
                    """.trimIndent()
                ) { result ->
                    if (result == "\"exit\"") finish()
                }
            }
        })
    }

    private fun installExportBridge() {
        val script = """
            (function() {
              if (window.__nativeExportInstalled) return;
              window.__nativeExportInstalled = true;
              var originalCreate = URL.createObjectURL.bind(URL);
              var blobs = new Map();
              URL.createObjectURL = function(blob) {
                var url = originalCreate(blob);
                blobs.set(url, blob);
                return url;
              };
              document.addEventListener('click', function(event) {
                var node = event.target;
                var anchor = node && node.closest ? node.closest('a[download]') : null;
                if (!anchor || !anchor.href || !anchor.href.startsWith('blob:')) return;
                var blob = blobs.get(anchor.href);
                if (!blob || !window.AndroidFileBridge) return;
                event.preventDefault();
                var reader = new FileReader();
                reader.onload = function() {
                  var encoded = String(reader.result).split(',')[1] || '';
                  window.AndroidFileBridge.saveFile(
                    anchor.download || 'belajar-mandarin-export',
                    blob.type || 'application/octet-stream',
                    encoded
                  );
                };
                reader.onerror = function() {
                  console.error('Gagal membaca file ekspor.');
                };
                reader.readAsDataURL(blob);
              }, true);
            })();
        """.trimIndent()
        webView.evaluateJavascript(script, null)
    }

    private fun downloadUrl(url: String, userAgent: String, contentDisposition: String, mimeType: String) {
        try {
            val request = android.app.DownloadManager.Request(Uri.parse(url))
                .setMimeType(mimeType)
                .addRequestHeader("User-Agent", userAgent)
                .setNotificationVisibility(android.app.DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setTitle(android.webkit.URLUtil.guessFileName(url, contentDisposition, mimeType))
                .setDescription("Mengunduh file dari Belajar Mandarin")
                .setAllowedOverMetered(true)
                .setAllowedOverRoaming(false)
            CookieManager.getInstance().getCookie(url)?.let { request.addRequestHeader("Cookie", it) }
            request.setDestinationInExternalPublicDir(
                Environment.DIRECTORY_DOWNLOADS,
                android.webkit.URLUtil.guessFileName(url, contentDisposition, mimeType)
            )
            val manager = getSystemService(DOWNLOAD_SERVICE) as android.app.DownloadManager
            manager.enqueue(request)
            Toast.makeText(this, "Unduhan dimulai.", Toast.LENGTH_SHORT).show()
        } catch (_: Exception) {
            Toast.makeText(this, "Tidak dapat mengunduh file.", Toast.LENGTH_LONG).show()
        }
    }

    private inner class AndroidFileBridge {
        @JavascriptInterface
        fun saveFile(fileName: String, mimeType: String, base64Data: String) {
            try {
                val safeName = File(fileName).name.ifBlank {
                    "belajar-mandarin-" + SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(Date())
                }
                val bytes = Base64.decode(base64Data, Base64.DEFAULT)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val values = ContentValues().apply {
                        put(MediaStore.Downloads.DISPLAY_NAME, safeName)
                        put(MediaStore.Downloads.MIME_TYPE, mimeType)
                        put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                        put(MediaStore.Downloads.IS_PENDING, 1)
                    }
                    val uri = contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                        ?: throw IllegalStateException("Tidak dapat membuat file unduhan")
                    contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
                        ?: throw IllegalStateException("Tidak dapat menulis file unduhan")
                    values.clear()
                    values.put(MediaStore.Downloads.IS_PENDING, 0)
                    contentResolver.update(uri, values, null, null)
                } else {
                    val directory = getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
                        ?: throw IllegalStateException("Folder unduhan tidak tersedia")
                    directory.mkdirs()
                    File(directory, safeName).writeBytes(bytes)
                }
                runOnUiThread {
                    Toast.makeText(this@MainActivity, "File disimpan: $safeName", Toast.LENGTH_LONG).show()
                }
            } catch (_: Exception) {
                runOnUiThread {
                    Toast.makeText(this@MainActivity, "Ekspor file gagal.", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    override fun onPause() {
        if (::webView.isInitialized) webView.onPause()
        super.onPause()
    }

    override fun onResume() {
        super.onResume()
        if (::webView.isInitialized) webView.onResume()
    }

    override fun onDestroy() {
        if (::webView.isInitialized) {
            fileChooserCallback?.onReceiveValue(null)
            fileChooserCallback = null
            webView.removeJavascriptInterface("AndroidFileBridge")
            webView.stopLoading()
            webView.destroy()
        }
        super.onDestroy()
    }
}
