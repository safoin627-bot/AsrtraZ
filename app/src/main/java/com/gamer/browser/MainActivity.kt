package com.gamer.browser

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import java.net.URLEncoder

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private lateinit var urlBar: EditText
    private lateinit var progressBar: ProgressBar
    private val homeUrl = "https://www.google.com"

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.parseColor("#0B0E17")
        window.navigationBarColor = Color.parseColor("#0B0E17")

        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0B0E17"))
        }

        // Top Gaming HUD Bar
        val topHud = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(16, 14, 16, 14)
            setBackgroundColor(Color.parseColor("#121726"))
        }

        val logoBadge = TextView(this).apply {
            text = "GX"
            setTextColor(Color.parseColor("#0B0E17"))
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(18, 10, 18, 10)
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#00F3FF"))
                cornerRadius = 12f
            }
            setOnClickListener { webView.loadUrl(homeUrl) }
        }

        urlBar = EditText(this).apply {
            hint = "Search Google or enter URL..."
            setHintTextColor(Color.parseColor("#6E7A99"))
            setTextColor(Color.parseColor("#E0F7FA"))
            textSize = 14f
            isSingleLine = true
            imeOptions = EditorInfo.IME_ACTION_GO
            setPadding(24, 14, 24, 14)
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#0B0E17"))
                setStroke(3, Color.parseColor("#00F3FF"))
                cornerRadius = 14f
            }
            val params = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                setMargins(14, 0, 14, 0)
            }
            layoutParams = params

            setOnEditorActionListener { _, actionId, event ->
                if (actionId == EditorInfo.IME_ACTION_GO ||
                    (event != null && event.keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_DOWN)
                ) {
                    loadInput(text.toString())
                    true
                } else false
            }
        }

        val goBtn = createNeonButton("GO", "#FF0055") {
            loadInput(urlBar.text.toString())
        }

        topHud.addView(logoBadge)
        topHud.addView(urlBar)
        topHud.addView(goBtn)

        // Neon Progress Bar
        progressBar = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100
            progressDrawable.setColorFilter(
                Color.parseColor("#FF0055"),
                android.graphics.PorterDuff.Mode.SRC_IN
            )
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 8)
            visibility = View.GONE
        }

        // Main WebView
        webView = WebView(this).apply {
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f)
            setBackgroundColor(Color.parseColor("#0B0E17"))
            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                databaseEnabled = true
                useWideViewPort = true
                loadWithOverviewMode = true
                setSupportZoom(true)
                builtInZoomControls = true
                displayZoomControls = false
                cacheMode = WebSettings.LOAD_DEFAULT
            }

            webViewClient = object : WebViewClient() {
                override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                    urlBar.setText(url)
                    progressBar.visibility = View.VISIBLE
                }

                override fun onPageFinished(view: WebView?, url: String?) {
                    progressBar.visibility = View.GONE
                }
            }

            webChromeClient = object : WebChromeClient() {
                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                    progressBar.progress = newProgress
                }
            }
        }

        // Bottom Gaming Control Deck
        val bottomDeck = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(12, 10, 12, 10)
            setBackgroundColor(Color.parseColor("#121726"))
        }

        val deckWeight = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
            setMargins(8, 0, 8, 0)
        }

        val btnBack = createNeonButton("◀ BACK", "#00F3FF") { if (webView.canGoBack()) webView.goBack() }.apply { layoutParams = deckWeight }
        val btnHome = createNeonButton("⌂ GOOGLE", "#FF0055") { webView.loadUrl(homeUrl) }.apply { layoutParams = deckWeight }
        val btnReload = createNeonButton("↻ SYNC", "#00F3FF") { webView.reload() }.apply { layoutParams = deckWeight }
        val btnForward = createNeonButton("FWD ▶", "#00F3FF") { if (webView.canGoForward()) webView.goForward() }.apply { layoutParams = deckWeight }

        bottomDeck.addView(btnBack)
        bottomDeck.addView(btnHome)
        bottomDeck.addView(btnReload)
        bottomDeck.addView(btnForward)

        rootLayout.addView(topHud)
        rootLayout.addView(progressBar)
        rootLayout.addView(webView)
        rootLayout.addView(bottomDeck)

        setContentView(rootLayout)
        webView.loadUrl(homeUrl)

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (webView.canGoBack()) webView.goBack() else finish()
            }
        })
    }

    private fun createNeonButton(label: String, borderColor: String, onClick: () -> Unit): Button {
        return Button(this).apply {
            text = label
            setTextColor(Color.parseColor("#FFFFFF"))
            textSize = 11f
            typeface = Typeface.DEFAULT_BOLD
            setPadding(16, 10, 16, 10)
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#1A2238"))
                setStroke(2, Color.parseColor(borderColor))
                cornerRadius = 10f
            }
            setOnClickListener { onClick() }
        }
    }

    private fun loadInput(raw: String) {
        val input = raw.trim()
        if (input.isEmpty()) return

        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(urlBar.windowToken, 0)
        urlBar.clearFocus()

        val targetUrl = when {
            input.startsWith("http://") || input.startsWith("https://") -> input
            input.contains(".") && !input.contains(" ") -> "https://$input"
            else -> "https://www.google.com/search?q=${URLEncoder.encode(input, "UTF-8")}"
        }
        webView.loadUrl(targetUrl)
    }
}
