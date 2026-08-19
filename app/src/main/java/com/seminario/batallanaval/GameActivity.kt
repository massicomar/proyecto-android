package com.seminario.batallanaval

import android.content.Intent
import android.content.SharedPreferences
import android.media.MediaPlayer
import android.os.Bundle
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TableLayout
import android.widget.TableRow
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.view.MenuHost
import androidx.core.view.MenuProvider
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.io.File
import java.io.IOException
import kotlin.random.Random

class GameActivity : AppCompatActivity() {


    //variables de la grilla
    private var cantBarcos = Random.nextInt(10, 16)
    private val arrayBotones = mutableListOf<ImageButton>()
    private var tam = 0
    private lateinit var diff : String

    //variables de estadisticas
    private var cantClicks = 0
    private var cantAciertos = 0
    private var cantResto = cantBarcos
    private var playerName = ""


    // Arreglos para informacion del archivo
    private var nombres = Array<String>(5) { i -> "nombre"+i }
    private var aciertos = Array<Int>(5) { 0 }
    private var movimientos = Array<Int>(5) { 0 }
    private var puntaje = Array<Float>(5) { 0F }
    //variables del reloj
    private var tiempo = 0
    private var enJuego = false
    private lateinit var reloj : TextView
    private val handler = Handler(Looper.getMainLooper())
    private val runnable = object : Runnable {
        override fun run() {
            Log.d("reloj", "entro al runnable con $tiempo")

            tiempo--
            val string = "⏱️   " + (tiempo).toString()
            reloj.text = string

            if (tiempo > 0) { //llama a si mismo recursivamente hasta que tiempo = 0
                handler.postDelayed(this, 1000) // Repite cada 1 segundo
            } else {
                llamarDialogoDerrota()
            }
        }
    }

    //variables de sonidos
    private lateinit var splashSound: MediaPlayer
    private lateinit var explosionSound: MediaPlayer
    private lateinit var musicSound: MediaPlayer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_game)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        Log.d("cargarActividad", "Se CARGA BIEN el juego")
        // Crea la toolbar

        // Asigna a la Toolbar definida en el XML como un Action Bar
        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)

        // Añade el nombre del jugador al texto del Toolbar
        playerName = intent.extras?.getString("player_name").toString()
        toolbar.setTitle(toolbar.title.toString() + " " + playerName)

        val menuHost: MenuHost = this
        menuHost.addMenuProvider(object: MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                menuInflater.inflate(R.menu.game_menu, menu)
            }

            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                return when (menuItem.itemId) {
                    R.id.back -> {
                        finish()
                        true
                    }
                    R.id.help -> {
                        val helpScreen = Intent(this@GameActivity, HelpActivity::class.java)
                        startActivity(helpScreen)
                        true
                    }
                    else -> false
                }
            }
        }, this)

        // Crea la grilla de juego
        val extras = intent.extras
        tam = extras?.getString("tam")?.toInt()!!
        diff = extras.getString("diff")!!
        Log.d("diff", diff)
        asignarGrilla(tam)
        asignarBarcos()
        actualizarTexto()

        asignarTiempo(tam)
        reloj = findViewById<TextView>(R.id.reloj)
        inicializarSonidos()
    }


    //funciones de logica de juego
    fun check(view: View){
        val v = view as ImageButton
        //checkea si el boton apretado es un barco, y modifica las variables de manera acorde

        if (!enJuego) {
            Log.d("reloj", "entro al reloj")
            // el primer check va a iniciar el reloj
            enJuego = true
            iniciarReloj()
        }

        if (esBarco(v)) { //si la casilla es barco
            v.setImageResource(R.drawable.redpeg)
            cantAciertos += 1
            cantResto -= 1
            cantClicks += 1
            v.tag = "barco tocado"

            if (haySonido()) { //si el sonido esta activo
                if ( splashSound.isPlaying ) {
                    splashSound.pause(); splashSound.seekTo(0)
                }
                if ( explosionSound.isPlaying ) {
                    explosionSound.pause(); explosionSound.seekTo(0)
                }
                explosionSound.start()
            }

        } else if (v.tag != "tocado" && v.tag != "barco tocado") { //si la casilla no es barco y aún no fue tocada
            v.setImageResource(R.drawable.whitepeg)
            cantClicks += 1
            v.tag = "tocado"

            if (haySonido()) { //si el sonido esta activo
                if ( splashSound.isPlaying ) {
                    splashSound.pause(); splashSound.seekTo(0)
                }
                if ( explosionSound.isPlaying ) {
                    explosionSound.pause(); explosionSound.seekTo(0)
                }
                splashSound.start()
            }

        }

        actualizarTexto()

        //si no quedan barcos entonces ganaste o perdiste
        if (cantResto == 0) {

            handler.removeCallbacks(runnable) //para el reloj

            if (tiempo != 0) {

                if (rankingEnTop5()) { //comprueba si ganaste
                    llamarDialogoTop5()
                } else {
                    llamarDialogoVictoria()
                }
            }
        }

    }
    private fun esBarco(v: View): Boolean {

        //devuelve true si la casilla tiene tag "barco"
        if (v.tag == "barco") { return true }
            else { return false }
    }
    private fun actualizarTexto() {
        //Actualiza el texto de la interfaz de usuario

        // Busca por id los textos de la interfaz de usuario
        val barcos = findViewById<TextView>(R.id.txBarcos)
        val movimientos = findViewById<TextView>(R.id.txMovimientos)
        val resto = findViewById<TextView>(R.id.txResto)

        // Se modifica el texto para que muestre los valores iniciales
        barcos.text = cantAciertos.toString()
        movimientos.text = cantClicks.toString()
        resto.text = cantResto.toString()
    }

    //funciones del reloj de juego
    private fun iniciarReloj() {
        handler.postDelayed(runnable, 1000)
    }
    private fun rankingEnTop5(): Boolean {

        // Crea las variables para verificar si el puntaje es Top 5
        var enTop5 = false
        var i = 0

        // Llamo a la funcion para cargar el ranking
        cargarRanking(nombres, aciertos, movimientos, puntaje)

        // Recorro la lista de puntajes
        while ((i < 5) and (!enTop5)) {
            if (puntaje[i] < cantAciertos/cantClicks.toFloat()) {
                enTop5 = true
            }
            i++
        }

        // Devuelvo el resultado de la busqueda
        return enTop5
    }

    fun llamarDialogoDerrota() {

        // Creo un elemento para construir el AlertDialog
        val builder = AlertDialog.Builder(this)

        builder.setTitle("¡Tiempo agotado! Has perdido la partida")

        builder.setPositiveButton(getString(R.string.diaRestart)) { dialog, which ->
            reiniciarJuego(null)
        }
        builder.setNegativeButton(getString(R.string.diaLeave)) { dialog, which ->
            finish()
        }
        builder.setCancelable(false)
        // Muestra en pantalla la lista de selección
        val dialog = builder.create()
        dialog.show()
    }
    fun llamarDialogoTop5() {
        // Creo un elemento para construir el AlertDialog
        val builder = AlertDialog.Builder(this)

        builder.setTitle(getString(R.string.diaVictory))

        builder.setMessage(getString(R.string.diaHits)+": "+cantAciertos+" / "+getString(R.string.diaMoves)+": "+cantClicks+"\n"+getString(R.string.diaTop5))

        // Almacena el puntaje en la memoria local
        guardarPuntaje()

        builder.setPositiveButton(getString(R.string.diaAccept)) { dialog, which ->
            val i = Intent(this, RankingActivity::class.java)
            startActivity(i)
            this.finish()
        }
        builder.setNeutralButton(getString(R.string.diaShare)) {dialog, which ->
            //logica de compartir resultado aqui

            // Defino el Intent y sus atributos
            val intentSend: Intent = Intent()

            intentSend.action = Intent.ACTION_SEND
            //intentSend.putExtra("Screenshot", captura)
            intentSend.putExtra(Intent.EXTRA_TEXT, getString(R.string.imTop5))
            // Se vienen cositas
            // intentSend.putExtra(Intent.EXTRA_STREAM, uriToImage)
            intentSend.type = "text/plain"

            // Creo y ejecuto un Intent para compartir el resultado
            val intentShare = Intent.createChooser(intentSend, null)
            startActivity(intentShare)

        }
        builder.setNegativeButton(getString(R.string.diaRestart)) { dialog, which ->
            reiniciarJuego(null)
        }
        builder.setCancelable(false)
        // Muestra en pantalla la lista de selección
        val dialog = builder.create()
        dialog.show()
    }
    fun llamarDialogoVictoria() {
        // Creo un elemento para construir el AlertDialog
        val builder = AlertDialog.Builder(this)

        builder.setTitle(getString(R.string.diaVictory))
        builder.setMessage(getString(R.string.diaHits)+": "+cantAciertos+" / "+getString(R.string.diaMoves)+": "+cantClicks)

        builder.setPositiveButton(getString(R.string.diaAccept)) { dialog, which ->
            val i = Intent(this, RankingActivity::class.java)
            startActivity(i)
            this.finish()
        }
        builder.setNegativeButton(getString(R.string.diaRestart)) { dialog, which ->
            reiniciarJuego(null)
        }
        builder.setCancelable(false)
        // Muestra en pantalla la lista de selección
        val dialog = builder.create()
        dialog.show()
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

        // Crea los arreglos para almacenar la informacion
        /*var nombres = Array<String>(5) {i -> "nombre"+i }
        var aciertos = Array<Int>(5) { 0 }
        var movimientos = Array<Int>(5) { 0 }
        var puntajes = Array<Int>(5) { 0 } */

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

    fun guardarPuntaje() {
        var contenido = ""
        val cantPuntaje = cantAciertos.toFloat() / cantClicks.toFloat()
        Log.d("guardarPuntaje", "Se comienza a cargar el archivo en PUNTAJE")
        var archivo = cargarArchivo()

        var nombres = Array<String>(5) { i -> "nombre"+i }
        var aciertos = Array<Int>(5) { 0 }
        var movimientos = Array<Int>(5) { 0 }
        var puntaje = Array<Float>(5) { 0F }

        // Llama al metodo para cargar el ranking
        cargarRanking(nombres, aciertos, movimientos, puntaje)

        var mostrarNombres = ""
        nombres.forEach(){
            mostrarNombres += it + ", "
        }
        Log.d("guardarPuntaje", mostrarNombres)

        // Añade el nuevo puntaje a los arreglos
        var i = 0
        var j = 4
        var pos = 5

        // TD: PUNTAJE SE ORDENA DE MAYOR A MENOR
        while ((i < 5) and (cantPuntaje < puntaje[i])) {

                Log.d("Iteracion", i.toString() + ": " + cantAciertos.toString() +
                        "/" + cantClicks.toString() +" < " + puntaje[i].toString())
                i++

        }
        if (i < 5) {
            pos = i
        }

        // Desplaza los puntajes para almacenar el nuevo puntaje
        if (pos < 5) {
            while ((j < 5) and (j > pos)) {
                puntaje[j] = puntaje[j - 1]
                nombres[j] = nombres[j - 1]
                aciertos[j] = aciertos[j - 1]
                movimientos[j] = movimientos[j - 1]
                j--
            }

            // Almacena el nuevo puntaje en las posiciones liberadas
            puntaje[pos] = cantPuntaje
            nombres[pos] = playerName
            aciertos[pos] = cantAciertos
            movimientos[pos] = cantClicks

            // Convierte los arreglos a una cadena de texto para su almacenamiento
            for (i in 0..4) {
                contenido =
                    contenido + nombres[i] + "\n" + aciertos[i] + "\n" + movimientos[i] + "\n"
                Log.d("cargarPuntaje", "Contenido en iteracion: " + i + ":\n" + contenido)
                Log.d("cargarPuntaje", "Puntaje: " + puntaje[i])
            }

            // Intenta guardar el puntaje en el archivo del ranking
            try {
                archivo.writeText(contenido)
            } catch (e: IOException) {
                e.printStackTrace()
            }
        }
    }

    //funciones de creación de nivel
    private fun asignarGrilla(cantRows: Int) {
        //crea un array de botones <arrayBotones> con todos los botones de la grilla


        //guarda en variable la grilla
        val grilla : TableLayout = findViewById<TableLayout>(R.id.grilla)
        //guarda en variable el estilo de los botones
        val buttonStyle = R.style.BotonBatallaNaval

        for (i in 1..cantRows) {

            //Crea una fila,
            val tableRow = TableRow(this)

            for (j in 1..cantRows) {
                //Crea un boton a añadir
                val button = ImageButton(this, null, 0, buttonStyle)

                //Asigna propiedades al boton
                val layoutParams = TableRow.LayoutParams(
                    0, // Width will be weighted
                    TableRow.LayoutParams.WRAP_CONTENT
                )
                layoutParams.weight = 1.0f
                button.layoutParams = layoutParams
                button.setImageResource(R.drawable.emptypeg)
                button.tag = "!"

                //Asigna el boton a la fila y lista
                tableRow.addView(button)
                arrayBotones.add(button)
            }

            //Asigna la fila a la grilla
            grilla.addView(tableRow)
        }

    }
    private fun asignarBarcos() {
        //Asigna a una cantidad = <noBotones> de botones en un array de botones = <arrayBotones> el tag "barco"

        val noBotones = arrayBotones.size
        val noBarcos = cantBarcos

        val indices = (0 until noBotones).toMutableList()
        indices.shuffle()
        val randomIndices = indices.take(noBarcos)

        for (index in randomIndices) {
            val button = arrayBotones[index]
            button.tag = "barco"
        }
    }
    private fun asignarTiempo(tam: Int) {
        if (tam == 6) {
            tiempo = 21
        }
        if (tam == 8) {
            tiempo = 26
        }
        if (tam == 10) {
            tiempo = 31
        }
    }
    private fun inicializarSonidos() {
        if (haySonido()) {
            splashSound = MediaPlayer.create(this, R.raw.splash)
            explosionSound = MediaPlayer.create(this, R.raw.explosion)
        }
        if (hayMusica()) {
            musicSound = MediaPlayer.create(this, R.raw.bg_music)
            musicSound.isLooping = true
            musicSound.start()
        }
    }
    private fun haySonido(): Boolean {
        val preferencias: SharedPreferences =
            getSharedPreferences("BatallaNavalSettings",MODE_PRIVATE)

        val sonido = preferencias.getInt("sonido", 1)
        Log.d("sonido", sonido.toString())
        if (sonido == 1) {
            return true
        } else {return false}
    }
    private fun hayMusica(): Boolean {
        val preferencias: SharedPreferences =
            getSharedPreferences("BatallaNavalSettings",MODE_PRIVATE)

        val musica = preferencias.getInt("musica", 0)
        Log.d("musica", musica.toString())
        if (musica == 1) {
            return true
        } else {return false}
    }

    // funciones de botones
    fun reiniciarJuego(v: View?) {

        // Reinicia los contadores
        cantClicks = 0
        cantAciertos = 0
        cantBarcos = Random.nextInt(10, 16)
        cantResto = cantBarcos
        enJuego = false
        asignarTiempo(tam)

        // Actualiza los contadores en la interfaz
        actualizarTexto()

        // Reasigna la grilla (elimina la grilla existente y crea una nueva)
        for (view in arrayBotones) {
            val parent = view.parent as? ViewGroup
            parent?.removeView(view)
        }
        arrayBotones.clear()
        asignarGrilla(tam)

        //Accedo a cada elemento y lo reinicio
        arrayBotones.forEach() {
            it.tag = "casilla"
        }

        // Reasigno los barcos
        asignarBarcos()
    }
    fun gotoHelp(v: View?) {
        val help = Intent(this, HelpActivity::class.java)
        startActivity(help)
    }
    fun salir(v : View?) {
        finish()
    }

    //funciones para restaurar el estado
    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)

        val estados = ArrayList<Int>() //array

        var i = 0;
        for (el in arrayBotones) {
            // Añado 0 si no toco, 1 si es barco, 2 si es agua tocado, 4 si es barco tocado
            when (el.tag) {
                "!" -> estados.add(0)
                "barco" -> estados.add(1)
                "tocado" -> estados.add(2)
                "barco tocado" -> estados.add(3)
            }
            i++
        }
        Log.d("a",estados.toString())
        outState.putIntegerArrayList("estados", estados)

        outState.putInt("cantResto", cantResto)
        outState.putInt("cantClicks", cantClicks)
        outState.putInt("cantAciertos", cantAciertos)
    }
    override fun onRestoreInstanceState(savedInstanceState: Bundle) {
        super.onRestoreInstanceState(savedInstanceState)
        cantResto = savedInstanceState.getInt("cantResto")
        cantClicks = savedInstanceState.getInt("cantClicks")
        cantAciertos = savedInstanceState.getInt("cantAciertos")
        actualizarTexto()
        val estados = savedInstanceState.getIntegerArrayList("estados")
        Log.d("b", estados.toString())
        var i = 0
        for (el in arrayBotones) {
            if (estados != null) {
                Log.d("estados, ","no null")
                when (estados.get(i)) {
                    0 -> {el.tag = "!"}
                    1 -> {el.tag = "barco"}
                    2 -> {el.tag = "tocado"; el.setImageResource(R.drawable.whitepeg)}
                    3 -> {el.tag = "barco tocado"; el.setImageResource(R.drawable.redpeg)}
                }
            }
            else Log.d("estados, ","null")
            Log.d("Pasar", "Posicion " + i.toString() + " es " + el.tag.toString())
            i++
        }
    }
    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(runnable)
        if (this::splashSound.isInitialized) {
            splashSound.release()
        }
        if (this::explosionSound.isInitialized) {
            explosionSound.release()
        }
        if (this::musicSound.isInitialized) {
            musicSound.release()
        }
    }
}