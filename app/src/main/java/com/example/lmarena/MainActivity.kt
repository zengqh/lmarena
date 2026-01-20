package com.example.lmarena
import android.os.Bundle
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity // 注意这里变了
import androidx.activity.OnBackPressedCallback

// 继承自 ComponentActivity 而不是 AppCompatActivity
class MainActivity : ComponentActivity() {

    private lateinit var webView: WebView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1. 动态创建 WebView
        webView = WebView(this).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        // 2. 设置视图
        setContentView(webView)

        // 3. 初始化设置
        initWebSettings()

        // 4. 处理返回键
        setupBackNavigation()

        // 5. 加载网址
        webView.loadUrl("https://lmarena.ai")
    }

    private fun initWebSettings() {
        val settings = webView.settings

        // 基础设置
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true // 保存 Token 必须
        settings.databaseEnabled = true
        settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE

        val defaultUserAgent = settings.userAgentString

        // 关键步骤：移除 "wv" 标识和 "Version/4.0" 标识
        // 这会让 Google 认为这是一个标准的 Chrome 浏览器，而不是 WebView
        val fixedUserAgent = defaultUserAgent
            .replace("; wv", "")
            .replace("Version/4.0 ", "")

        settings.userAgentString = fixedUserAgent

        // Cookie 设置 (保持登录状态)
        val cookieManager = CookieManager.getInstance()
        cookieManager.setAcceptCookie(true)
        cookieManager.setAcceptThirdPartyCookies(webView, true)

        // 客户端设置
        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean {
                return false // 在 WebView 内部打开链接
            }
        }
    }

    private fun setupBackNavigation() {
        // ComponentActivity 也支持 onBackPressedDispatcher
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (webView.canGoBack()) {
                    webView.goBack()
                } else {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        })
    }

    override fun onPause() {
        super.onPause()
        CookieManager.getInstance().flush() // 强制保存 Cookie
    }

    override fun onDestroy() {
        // 清理资源
        (webView.parent as? ViewGroup)?.removeView(webView)
        webView.destroy()
        super.onDestroy()
    }
}