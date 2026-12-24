package net.cosxive.client

import android.app.Activity
import android.os.Bundle
import android.view.View
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebSettings
import android.widget.FrameLayout
import android.widget.ProgressBar
import android.graphics.Color
import android.net.Uri
import android.content.Intent

class MainActivity : Activity() {
    private lateinit var webView: WebView
    private lateinit var progress: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(16, 16, 24)
        window.navigationBarColor = Color.rgb(16, 16, 24)

        val root = FrameLayout(this).apply { setBackgroundColor(Color.rgb(16, 16, 24)) }
        webView = WebView(this)
        progress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100
            progressTintList = android.content.res.ColorStateList.valueOf(Color.rgb(139, 92, 246))
        }
        root.addView(webView, FrameLayout.LayoutParams(-1, -1))
        root.addView(progress, FrameLayout.LayoutParams(-1, dp(3)))
        setContentView(root)

        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            loadsImagesAutomatically = true
            mediaPlaybackRequiresUserGesture = true
            cacheMode = WebSettings.LOAD_DEFAULT
            mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            setSupportZoom(true)
            builtInZoomControls = true
            displayZoomControls = false
        }
        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView, url: String) {
                super.onPageFinished(view, url)
                // Add Google's page-translation widget after the site renders. This keeps
                // the original site, media URLs and navigation intact while translating UI text.
                view.evaluateJavascript(TRANSLATION_SCRIPT, null)
            }

            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                val uri = request.url
                return if (uri.host == "cosxive.net" || uri.host?.endsWith(".cosxive.net") == true) {
                    false
                } else {
                    try { startActivity(Intent(Intent.ACTION_VIEW, uri)) } catch (_: Exception) {}
                    true
                }
            }
        }
        webView.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView, newProgress: Int) {
                progress.progress = newProgress
                progress.visibility = if (newProgress >= 100) View.GONE else View.VISIBLE
            }
        }
        if (savedInstanceState == null) webView.loadUrl(HOME_URL)
        else webView.restoreState(savedInstanceState)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        webView.saveState(outState)
        super.onSaveInstanceState(outState)
    }

    @Deprecated("Deprecated in Android API")
    override fun onBackPressed() {
        if (::webView.isInitialized && webView.canGoBack()) webView.goBack() else super.onBackPressed()
    }

    override fun onDestroy() {
        if (::webView.isInitialized) webView.destroy()
        super.onDestroy()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    companion object {
        private const val HOME_URL = "https://cosxive.net/trend"
        private val TRANSLATION_SCRIPT = """
            (function() {
              if (window.__cosxiveChineseInstalled) return;
              window.__cosxiveChineseInstalled = true;
              window.googleTranslateElementInit = function() {
                try {
                  new google.translate.TranslateElement({
                    pageLanguage: 'en',
                    includedLanguages: 'zh-CN',
                    autoDisplay: false,
                    layout: google.translate.TranslateElement.InlineLayout.SIMPLE
                  }, 'cosxive-google-translate');
                  var attempts = 0;
                  var timer = setInterval(function() {
                    var select = document.querySelector('.goog-te-combo');
                    if (select) {
                      select.value = 'zh-CN';
                      select.dispatchEvent(new Event('change'));
                      clearInterval(timer);
                      var hint = document.getElementById('cosxive-google-translate');
                      if (hint) hint.style.display = 'none';
                    }
                    if (++attempts > 30) clearInterval(timer);
                  }, 500);
                } catch (e) {}
              };
              var host = document.createElement('div');
              host.id = 'cosxive-google-translate';
              host.style.cssText = 'position:fixed;right:8px;bottom:12px;z-index:2147483647;background:#171724;color:white;padding:4px 8px;border-radius:10px;opacity:.92;font:12px sans-serif;';
              host.innerHTML = '<span style="color:#fff">正在启用中文翻译…</span>';
              (document.body || document.documentElement).appendChild(host);
              var script = document.createElement('script');
              script.src = 'https://translate.google.com/translate_a/element.js?cb=googleTranslateElementInit';
              script.onerror = function() { host.innerHTML = '<span style="color:#fff">中文翻译暂不可用</span>'; };
              document.head.appendChild(script);
            })();
        """.trimIndent()
    }
}
