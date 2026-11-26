package br.com.keysed.easycam

import android.content.ActivityNotFoundException
import android.content.Context
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.result.ActivityResultCaller
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.activity.result.contract.ActivityResultContracts.TakePicture
import androidx.annotation.VisibleForTesting
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import java.io.File

/**
 * Câmera e galeria com uma linha.
 *
 * ```
 * private val cam = EasyCam(this, onCancel = { /* desistiu */ }) { uri -> imagem.load(uri) }
 * botaoCamera.setOnClickListener { cam.takePhoto() }
 * botaoGaleria.setOnClickListener { cam.pickPhoto() }
 * ```
 *
 * - takePhoto(): o app de câmera grava a foto INTEIRA em files/easycam (privado do app).
 * - pickPhoto(): Photo Picker do sistema; o app recebe só a foto escolhida.
 * - Nenhuma permissão é necessária. Não declare CAMERA: declarada e não concedida,
 *   ela faz a câmera lançar SecurityException.
 *
 * Crie como propriedade da Activity/Fragment (antes de a tela aparecer), como todo registerForActivityResult.
 */
class EasyCam private constructor(
    caller: ActivityResultCaller,
    private val context: () -> Context,
    private val onCancel: () -> Unit,
    private val onPhoto: (Uri) -> Unit,
) {
    constructor(activity: ComponentActivity, onCancel: () -> Unit = {}, onPhoto: (Uri) -> Unit) :
        this(activity, { activity }, onCancel, onPhoto)

    constructor(fragment: Fragment, onCancel: () -> Unit = {}, onPhoto: (Uri) -> Unit) :
        this(fragment, { fragment.requireContext() }, onCancel, onPhoto)

    private var target: Uri? = null
    private var targetFile: File? = null

    private val camera = caller.registerForActivityResult(TakePicture()) { saved ->
        val uri = target
        if (saved && uri != null) onPhoto(uri) else { targetFile?.delete(); onCancel() }
        target = null; targetFile = null
    }

    private val gallery = caller.registerForActivityResult(PickVisualMedia()) { uri ->
        if (uri != null) onPhoto(uri) else onCancel()
    }

    /** Abre o app de câmera; a foto volta em onPhoto (ou onCancel se desistir ou não houver câmera). */
    fun takePhoto() {
        val ctx = context()
        val dir = File(ctx.filesDir, "easycam").apply { mkdirs() }
        val file = File(dir, "photo_${System.currentTimeMillis()}.jpg")
        val uri = uriFor(ctx, file)
        target = uri; targetFile = file
        try {
            camera.launch(uri)
        } catch (e: ActivityNotFoundException) {
            file.delete(); target = null; targetFile = null; onCancel()
        }
    }

    /** Abre o Photo Picker (só imagens). */
    fun pickPhoto() = gallery.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly))

    companion object {
        /** Pasta onde as fotos da câmera ficam guardadas. */
        fun photosDir(context: Context) = File(context.filesDir, "easycam")

        /**
         * Gera o content:// que a câmera recebe. Trocável SÓ em testes: no Robolectric para Windows o
         * FileProvider não reconhece caminhos com "\\"; use { _, f -> Uri.fromFile(f) }.
         */
        @VisibleForTesting
        var uriFor: (Context, File) -> Uri = { ctx, file ->
            FileProvider.getUriForFile(ctx, "${ctx.packageName}.easycam", file)
        }
    }
}
