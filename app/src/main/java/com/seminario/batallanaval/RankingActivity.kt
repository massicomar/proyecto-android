package com.seminario.batallanaval

import android.os.Bundle
import android.os.Environment
import android.util.Log
import android.view.View
import android.widget.GridLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.io.File

class RankingActivity : AppCompatActivity() {

    //private var proovedor = RankingProvider(filesDir)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_ranking)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        mostrarRanking()
    }


    fun cargarArchivo(): File {

        Log.d("cargarArchivo", "Se comenzo el cargado del archivo")
        val archivo: File
        val direccion = "ranking.txt"
        val estado = Environment.getExternalStorageState()

        // Revisa si se encuentra disponible la memoria externa
        /*if (estado.equals(Environment.MEDIA_MOUNTED)) {

            // Se ejecuta si se puede escribir sobre la memoria externa
            val carpeta = getExternalFilesDir(null)
            archivo = File(carpeta, direccion)

        } else {
*/
        // Se ejecuta si NO ES POSIBLE escribir en memoria ext
        archivo = File(filesDir, direccion)

        return archivo
    }

    fun cargarRanking(nombres: Array<String>, aciertos: Array<Int>, movimientos: Array<Int>, puntajes: Array<Float>) {

        Log.d("cargarRanking", "Se comienza a cargar el RANKING")
        // Lee la informacion desde el archivo
        var archivo = cargarArchivo()
        var lecturaArch: List<String>


        Log.d("cargarRanking", "Se cargo el archivo en cargarRanking")
        // Realiza una lectura sobre el archivo,
        // si este se encuentra creado
        if (archivo.exists()) {
            lecturaArch = archivo.readLines()
            Log.d("EXISTE", "EXISTE EL ARCHIVO, se leen sus lineas")
        } else {
            lecturaArch = List<String>(15) { i -> "0"}
        }

        for (i in 0 .. 4) {
            nombres[i] = lecturaArch[i*3]
            aciertos[i] = lecturaArch[(i*3)+1].toInt()
            movimientos[i] = lecturaArch[(i*3)+2].toInt()
            Log.d("Puntajes", "Aciertos en" + i+1 + ": " + aciertos[i].toString())
            Log.d("Puntajes", "Movimientos en" + i+1 + ": " + movimientos[i].toString())
        }

        // Calcula los puntajes y los almacena en un nuevo arreglo
        // to do: PUNTAJE INICIAL DEBERIA SER VALOR ALTO
        for (i in 0 .. 4) {
            if (movimientos[i] == 0) {
                puntajes[i] = 0F
            } else {
                puntajes[i] = aciertos[i] / movimientos[i].toFloat()
                Log.d("Puntajes", "Puntaje en" + i+1 + ": " + puntajes[i].toString())
            }

        }
    }

    private fun mostrarRanking() {

        var nombres = Array<String>(5) { i -> "nombre"+i }
        var aciertos = Array<Int>(5) { 0 }
        var movimientos = Array<Int>(5) { 0 }
        var puntajes = Array<Float>(5) { 0F }

        // Almacena el ranking en los arreglos creados
        cargarRanking(nombres,aciertos, movimientos, puntajes)

        // Obtiene la tabla desde la vista de la actividad
        val tablaRanking = findViewById<GridLayout>(R.id.rankingTable)

        for (i in 0 .. 4) {

            // Crea un nuevo elemento de texto para cada campo de la tabla
            var textNombre = TextView(this)
            var textMovimientos = TextView(this)
            var textAciertos = TextView(this)
            var textPuntaje = TextView(this)

            // Paso los valores a los nuevos elementos de texto
            if (puntajes[i] != 0F) {

                // Se añade el puntaje a la vista si el puntaje es distinto de 0
                textNombre.setText(nombres[i])
                textMovimientos.setText(movimientos[i].toString())
                textAciertos.setText(aciertos[i].toString())
                textPuntaje.setText(puntajes[i].toString())
            } else {
                textNombre.setText("-")
                textMovimientos.setText("-")
                textAciertos.setText("-")
                textPuntaje.setText("-")
            }

            // Añado a la vista el puntaje del jugador
            tablaRanking.addView(textNombre)
            tablaRanking.addView(textAciertos)
            tablaRanking.addView(textMovimientos)
            tablaRanking.addView(textPuntaje)
        }
    }

    fun exitRanking(v: View?) {
        this.finish()
    }
}