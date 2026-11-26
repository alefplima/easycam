package br.com.keysed.easycam.exemplo

import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import br.com.keysed.easycam.EasyCam

class MainActivity : AppCompatActivity() {

    lateinit var foto: ImageView
    lateinit var aviso: TextView
    lateinit var btnCamera: Button
    lateinit var btnGaleria: Button

    // Uma linha: câmera e galeria prontas
    private val cam = EasyCam(this, onCancel = { aviso.text = "Nenhuma foto escolhida" }) { uri ->
        foto.setImageURI(uri)
        aviso.text = "Foto pronta"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        foto = ImageView(this).apply { layoutParams = LinearLayout.LayoutParams(480, 640) }
        aviso = TextView(this).apply { text = "Tire ou escolha uma foto"; gravity = Gravity.CENTER }
        btnCamera = Button(this).apply { text = "Câmera"; setOnClickListener { cam.takePhoto() } }
        btnGaleria = Button(this).apply { text = "Galeria"; setOnClickListener { cam.pickPhoto() } }
        setContentView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER_HORIZONTAL; setPadding(48, 96, 48, 48)
            addView(foto); addView(aviso); addView(btnCamera); addView(btnGaleria)
        })
    }
}
