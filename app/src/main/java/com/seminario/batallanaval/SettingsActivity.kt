package com.seminario.batallanaval

import android.content.Context
import android.content.SharedPreferences
import android.content.res.Configuration
import android.content.res.Resources
import android.os.Bundle
import android.util.DisplayMetrics
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.util.Locale

class SettingsActivity : AppCompatActivity() {
    private var sonido = true
    private var musica = false
    private var lang = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_settings)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val btMus = findViewById<Button>(R.id.btMusica)
        val btSon = findViewById<Button>(R.id.btSonido)
        val preferencias: SharedPreferences =
            getSharedPreferences("BatallaNavalSettings", MODE_PRIVATE)
        val mus = preferencias.getInt("musica", 0)
        if (mus == 1) {musica = true; btMus.text = getString(R.string.config_soundOn)}
        else {musica = false; btMus.text = getString(R.string.config_soundOff)}
        val son = preferencias.getInt("sonido", 1)
        if (son == 1) {sonido = true; btSon.text = getString(R.string.config_soundOn)}
        else {sonido = false; btSon.text = getString(R.string.config_soundOff)}
    }

    fun aceptar(v: View) {

        //guarda settings de sonido y musica
        val PREFS_NAME = "BatallaNavalSettings"
        val preferencias: SharedPreferences =
            this.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        val editor: SharedPreferences.Editor = preferencias.edit()
        editor.putInt("sonido", if (sonido) 1 else 0)
        editor.putInt("musica", if (musica) 1 else 0)
        editor.apply()

        //guarda settings del idioma
        val myLocale = Locale(lang)
        val res: Resources = getResources()
        val dm: DisplayMetrics = res.getDisplayMetrics()
        val conf: Configuration = res.getConfiguration()
        conf.setLocale(myLocale)
        res.updateConfiguration(conf, dm)

        finish()
    }
    fun cancelar(v: View) {
        finish()
    }

    fun toggleMusica(v: View) {
        v as Button

        if (v.text == getString(R.string.config_soundOn)) {
            v.text = getString(R.string.config_soundOff)
            musica = false
        } else {
            v.text = getString(R.string.config_soundOn)
            musica = true
        }
    }
    fun toggleSonido(v: View) {
        v as Button

        if (v.text == getString(R.string.config_soundOn)) {
            v.text = getString(R.string.config_soundOff)
            sonido = false
        } else {
            v.text = getString(R.string.config_soundOn)
            sonido = true
        }
    }
    fun cambiarIdioma(v: View) {
        v as Button
        val tx = findViewById<TextView>(R.id.lang)
        val s = findViewById<TextView>(R.id.txSonido)
        val m = findViewById<TextView>(R.id.txMusica)

        when (v.id) {
            R.id.es -> {lang = "es"; tx.text = "Idioma:"; s.text = "Sonido"; m.text = "Música"}
            R.id.en -> {lang = "en"; tx.text = "Language:"; s.text = "Sound"; m.text = "Music"}
            R.id.de -> {lang = "de"; tx.text = "Sprache:"; s.text = "Klingen"; m.text = "Musik"}
            R.id.fr -> {lang = "fr"; tx.text = "Langage:"; s.text = "Son"; m.text = "Musique"}
            R.id.hi -> {lang = "hi"; tx.text = "भाषा:"; s.text = "आवाज़"; m.text = "संगीत"}
            R.id.zh -> {lang = "zh"; tx.text = "语:"; s.text = "音"; m.text = "音乐"}
        }
    }

}