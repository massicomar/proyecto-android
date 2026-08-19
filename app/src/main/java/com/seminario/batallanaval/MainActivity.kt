package com.seminario.batallanaval

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    fun revisarNombre(v: View?) {

        // Busca al insert para el nombre del jugador
        val i = Intent(this, GameActivity::class.java)
        val name = findViewById<EditText>(R.id.player_name_text)
        val name_text = name.text.toString()
        if (name_text != "") {
            selectGrilla(null)
        }

        else {
            // Avisa que se debe insertar un nombre para el jugador
            Toast.makeText(this, getString(R.string.mm_toastPlayerName),Toast.LENGTH_SHORT).show()
        }

    }

    fun comenzarJuego(v: View?, item: Int){

        val i = Intent(this, GameActivity::class.java)
        val name = findViewById<EditText>(R.id.player_name_text)
        val name_text = name.text.toString()

        // Envia como extra el valor recibido desde el select
        when (item) {
            // 6x6
            0 -> i.putExtra("tam", "6").putExtra("diff","facil")
            1 -> i.putExtra("tam", "8").putExtra("diff", "medio")
            2 -> i.putExtra("tam", "10").putExtra("diff", "dificil")
        }
        i.putExtra("player_name", name_text)
        Log.d("cargarActividad", "Se carga jueguito")
        startActivity(i)

    }
    fun refreshStrings() {
        recreate()
        findViewById<EditText>(R.id.player_name_text).hint = getString(R.string.mm_name)
        findViewById<Button>(R.id.btComenzar).text = getString(R.string.mm_start)
        findViewById<Button>(R.id.btHighscores).text = getString(R.string.mm_highScores)
        findViewById<Button>(R.id.btAyuda).text = getString(R.string.mm_help)
    }

    fun gotoHelp(v: View?) {
        val help = Intent(this, HelpActivity::class.java)
        startActivity(help)
    }
    fun gotoConfig(v: View?) {
        val help = Intent(this, SettingsActivity::class.java)
        startActivity(help)
        refreshStrings()
    }

    fun gotoRanking(v: View) {
        val rank = Intent(this, RankingActivity::class.java)
        startActivity(rank)
    }

    fun salir(v: View) {
        finish()
    }

    fun selectGrilla(v :View?) {

        // Creo un elemento para construir el AlertDialog
        val builder = AlertDialog.Builder(this)

        // Creo una lista con las opciones
        val items = arrayOf(getString(R.string.game_6), getString(R.string.game_8), getString(R.string.game_10))

        // Creo una variable entero para almacenar el elemento seleccionado
        var itemElegido = -1

        builder.setTitle(getString(R.string.select_desc))
        builder.setSingleChoiceItems(items, -1) {
                dialog, which ->

            // Define el nuevo elemento seleccionado
            itemElegido = which
        }
        builder.setPositiveButton(getString(R.string.select_ok)) { dialog, which ->

            // Al presionar el botón de aceptar:
            if (itemElegido > -1) {

                // Llama al metodo para iniciar el juego
                comenzarJuego(null, itemElegido)
            } else {

                // En caso de que no se haya seleccionado nada
                Toast.makeText(this, getString(R.string.select_toast), Toast.LENGTH_SHORT).show()
            }
        }
        builder.setNegativeButton(getString(R.string.select_back)) { dialog, which ->

            // Al pulsar el boton de cancelar, se cierra el menú select
            dialog.dismiss()
        }

        // Muestra en pantalla la lista de selección
        val dialog = builder.create()
        dialog.show()
    }

}