package cm.mtnvpn.config

import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.util.Locale

class MainActivity : ComponentActivity() {
    private lateinit var profilesView: TextView

    private val openConfig = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) importConfig(uri)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(28), dp(24), dp(24))
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        content.addView(TextView(this).apply {
            text = "MTN VPN Cameroun"
            textSize = 26f
            setTextColor(0xFF173B2A.toInt())
        })
        content.addView(TextView(this).apply {
            text = "Gestion locale de profils VPN pour le réseau MTN au Cameroun."
            textSize = 16f
            setPadding(0, dp(12), 0, dp(20))
        })

        val importButton = Button(this).apply {
            text = "Importer un profil VPN"
            setOnClickListener { openConfig.launch(arrayOf("*/*")) }
        }
        content.addView(importButton)

        content.addView(TextView(this).apply {
            text = "Profils importés"
            textSize = 20f
            setPadding(0, dp(24), 0, dp(8))
        })
        profilesView = TextView(this).apply {
            textSize = 15f
            gravity = Gravity.TOP
        }
        content.addView(profilesView)
        content.addView(TextView(this).apply {
            text = "La connexion VPN n’est pas encore activée. Les profils restent sur cet appareil."
            textSize = 13f
            setPadding(0, dp(24), 0, 0)
        })

        setContentView(content)
        refreshProfiles()
    }

    private fun importConfig(uri: Uri) {
        val name = queryDisplayName(uri)
        val extension = name.substringAfterLast('.', "").lowercase(Locale.ROOT)
        if (extension != "ovpn" && extension != "conf") {
            Toast.makeText(this, "Choisis un fichier .ovpn ou .conf", Toast.LENGTH_LONG).show()
            return
        }

        try {
            val directory = File(filesDir, "vpn-profiles")
            if (!directory.exists() && !directory.mkdirs()) {
                throw IOException("Impossible de créer le dossier privé des profils")
            }
            val destination = File(directory, "profile-${System.currentTimeMillis()}.$extension")
            val input = contentResolver.openInputStream(uri)
                ?: throw IOException("Impossible de lire le fichier sélectionné")
            input.use { source ->
                FileOutputStream(destination).use { output -> source.copyTo(output) }
            }
            refreshProfiles()
            Toast.makeText(this, "Profil importé sur cet appareil", Toast.LENGTH_SHORT).show()
        } catch (error: IOException) {
            Toast.makeText(this, "Échec de l’import : ${error.localizedMessage}", Toast.LENGTH_LONG).show()
        } catch (error: SecurityException) {
            Toast.makeText(this, "Accès refusé au fichier sélectionné", Toast.LENGTH_LONG).show()
        }
    }

    private fun queryDisplayName(uri: Uri): String {
        contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (nameIndex >= 0) return cursor.getString(nameIndex) ?: ""
            }
        }
        return ""
    }

    private fun refreshProfiles() {
        val directory = File(filesDir, "vpn-profiles")
        val profiles = directory.listFiles()?.sortedBy { it.name }.orEmpty()
        profilesView.text = if (profiles.isEmpty()) {
            "Aucun profil importé."
        } else {
            profiles.joinToString("\n") { "• ${it.name}" }
        }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
