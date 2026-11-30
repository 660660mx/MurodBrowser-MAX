package uz.murod.browser

import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.inputmethod.EditorInfo
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ProgressBar
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.WHITE)
        }

        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(12, 12, 12, 12)
            setBackgroundColor(Color.parseColor("#F1F3F4"))
        }

        val btnBack = Button(this).apply { text = "◀"; layoutParams = LinearLayout.LayoutParams(110, 110) }
        val btnForward = Button(this).apply { text = "▶"; layoutParams = LinearLayout.LayoutParams(110, 110) }
        val btnReload = Button(this).apply { text = "↻"; layoutParams = LinearLayout.LayoutParams(110, 110) }

        val urlInput = EditText(this).apply {
            hint = "Qidiruv yoki URL yozing..."
            setSingleLine(true)
            imeOptions = EditorInfo.IME_ACTION_GO
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        val progressBar = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 8)
        }

        val webView = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f)
            webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView?, url: String?) {
                    urlInput.setText(url)
                }
            }
            webChromeClient = object : WebChromeClient() {
                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                    progressBar.progress = newProgress
                }
            }
            loadUrl("https://www.google.com")
        }

        urlInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_GO || actionId == EditorInfo.IME_ACTION_DONE) {
                var query = urlInput.text.toString().trim()
                query = when {
                    query.startsWith("http://") || query.startsWith("https://") -> query
                    query.contains(".") && !query.contains(" ") -> "https://$query"
                    else -> "https://www.google.com/search?q=$query"
                }
                webView.loadUrl(query)
                true
            } else false
        }

        btnBack.setOnClickListener { if (webView.canGoBack()) webView.goBack() }
        btnForward.setOnClickListener { if (webView.canGoForward()) webView.goForward() }
        btnReload.setOnClickListener { webView.reload() }

        topBar.addView(btnBack)
        topBar.addView(btnForward)
        topBar.addView(btnReload)
        topBar.addView(urlInput)

        root.addView(topBar)
        root.addView(progressBar)
        root.addView(webView)
        setContentView(root)
    }
}
