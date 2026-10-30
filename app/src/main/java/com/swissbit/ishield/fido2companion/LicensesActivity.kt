package com.swissbit.ishield.fido2companion

import android.graphics.Typeface
import android.os.Bundle
import android.text.method.LinkMovementMethod
import android.text.util.Linkify
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ScrollView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.mikepenz.aboutlibraries.Libs
import com.mikepenz.aboutlibraries.entity.Library
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LicensesActivity : AppCompatActivity() {
    private val scope = CoroutineScope(Dispatchers.Main + Job())

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_licenses)
        applyAppBarInsets()
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }

        findViewById<View>(R.id.appLicense).setOnClickListener {
            val text = resources.openRawResource(R.raw.app_license)
                .bufferedReader().use { it.readText() }
            showLicenseText(getString(R.string.app_license), text)
        }
        val list = findViewById<RecyclerView>(R.id.licenseList)
        list.layoutManager = LinearLayoutManager(this)
        scope.launch {
            val libraries = withContext(Dispatchers.IO) {
                val json = resources.openRawResource(R.raw.aboutlibraries)
                    .bufferedReader().use { it.readText() }
                Libs.Builder().withJson(json).build().libraries
            }
            findViewById<View>(R.id.licenseLoading).visibility = View.GONE
            list.adapter = LicenseAdapter(libraries) { library ->
                val text = library.licenses.joinToString("\n\n\n") { license ->
                    listOfNotNull(license.name, license.url, license.licenseContent)
                        .filter { it.isNotBlank() }.joinToString("\n\n")
                }
                showLicenseText(library.name, text)
            }
        }
    }

    private fun showLicenseText(title: String, text: String) {
        val padding = (24 * resources.displayMetrics.density).toInt()
        val content = TextView(this).apply {
            setPadding(padding, padding / 2, padding, padding / 2)
            textSize = 13f
            typeface = Typeface.MONOSPACE
            setTextIsSelectable(true)
            this.text = text
        }
        val scroll = ScrollView(this).apply { addView(content) }
        MaterialAlertDialogBuilder(this)
            .setTitle(title)
            .setView(scroll)
            .setPositiveButton(R.string.close, null)
            .show()
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    class LicenseAdapter(
        private val libraries: List<Library>,
        private val onViewLicenseText: (Library) -> Unit,
    ) :
        RecyclerView.Adapter<LicenseAdapter.LicenseViewHolder>() {

        class LicenseViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val name = view.findViewById<TextView>(R.id.txt_lib_name)
            val author = view.findViewById<TextView>(R.id.txt_lib_author)
            val licenses = view.findViewById<TextView>(R.id.txt_lib_license)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LicenseViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_license, parent, false)
            return LicenseViewHolder(view)
        }

        override fun onBindViewHolder(holder: LicenseViewHolder, position: Int) {
            val lib = libraries[position]
            holder.name.text = lib.name
            holder.author.visibility =
                if (lib.organization?.name.isNullOrEmpty()) View.GONE else View.VISIBLE
            holder.author.text = lib.organization?.name ?: ""

            val hasBundledLicenseText = lib.licenses.any { !it.licenseContent.isNullOrBlank() }

            // The license dialog contains source URLs when offline text is available. Keep URLs
            // in the list only as an online fallback for libraries without bundled license text.
            val licenseText = lib.licenses.joinToString(separator = "\n") { license ->
                val url = license.url?.trim()
                if (!hasBundledLicenseText && !url.isNullOrBlank()) {
                    "${license.name}\n  $url"
                } else {
                    license.name
                }
            }
            holder.licenses.autoLinkMask =
                if (hasBundledLicenseText) 0 else Linkify.WEB_URLS
            holder.licenses.linksClickable = !hasBundledLicenseText
            holder.licenses.text = licenseText
            holder.licenses.movementMethod =
                if (hasBundledLicenseText) null else LinkMovementMethod.getInstance()

            holder.itemView.isClickable = hasBundledLicenseText
            holder.itemView.isFocusable = hasBundledLicenseText
            holder.itemView.setOnClickListener(
                if (hasBundledLicenseText) {
                    View.OnClickListener { onViewLicenseText(lib) }
                } else {
                    null
                },
            )
        }

        override fun getItemCount(): Int = libraries.size
    }
}
