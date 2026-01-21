package com.example.lmarena

import android.os.Bundle
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout // [NEW] 引入刷新控件

class MainActivity : ComponentActivity() {

    private lateinit var webView: WebView
    private lateinit var swipeRefreshLayout: SwipeRefreshLayout // [NEW] 声明刷新控件

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // [NEW] 1. 创建 SwipeRefreshLayout
        swipeRefreshLayout = SwipeRefreshLayout(this).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        // 2. 动态创建 WebView (作为 SwipeRefreshLayout 的子视图)
        webView = WebView(this).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        // [NEW] 3. 将 WebView 添加到 SwipeRefreshLayout 中
        swipeRefreshLayout.addView(webView)

        // [NEW] 4. 设置视图为 SwipeRefreshLayout (而不是直接设为 webView)
        setContentView(swipeRefreshLayout)

        // [NEW] 5. 设置下拉刷新监听器
        setupSwipeRefresh()

        // 6. 初始化 Web 设置
        initWebSettings()

        // 7. 处理返回键
        setupBackNavigation()

        // 8. 加载网址
        webView.loadUrl("https://lmarena.ai")
    }

    // [NEW] 配置下拉刷新逻辑
    private fun setupSwipeRefresh() {
        // 设置下拉时的操作
        swipeRefreshLayout.setOnRefreshListener {
            webView.reload() // 重新加载网页
        }

        // 可选：解决滑动冲突
        // 只有当 WebView 滚动条在顶部时，才启用下拉刷新，防止网页向下滑动时误触发刷新
        webView.viewTreeObserver.addOnScrollChangedListener {
            swipeRefreshLayout.isEnabled = (webView.scrollY == 0)
        }
    }

    private fun initWebSettings() {
        val settings = webView.settings

        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.databaseEnabled = true
        settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE

        val defaultUserAgent = settings.userAgentString
        val fixedUserAgent = defaultUserAgent
            .replace("; wv", "")
            .replace("Version/4.0 ", "")

        settings.userAgentString = fixedUserAgent

        val cookieManager = CookieManager.getInstance()
        cookieManager.setAcceptCookie(true)
        cookieManager.setAcceptThirdPartyCookies(webView, true)

        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean {
                return false
            }

            // [NEW] 关键步骤：页面加载结束后，停止刷新动画
            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                if (swipeRefreshLayout.isRefreshing) {
                    swipeRefreshLayout.isRefreshing = false
                }
            }
        }
    }

    private fun setupBackNavigation() {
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
        CookieManager.getInstance().flush()
    }

    override fun onDestroy() {
        // [NEW] 清理时先从 swipeRefreshLayout 移除
        (webView.parent as? ViewGroup)?.removeView(webView)
        webView.destroy()
        super.onDestroy()
    }
}