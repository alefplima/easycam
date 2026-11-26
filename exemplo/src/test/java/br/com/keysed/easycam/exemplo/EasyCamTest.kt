package br.com.keysed.easycam.exemplo

import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.provider.MediaStore
import androidx.core.content.IntentCompat
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import br.com.keysed.easycam.EasyCam
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import java.io.File

@RunWith(AndroidJUnit4::class)
@org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE)
class EasyCamTest {

    private fun Activity.ultimoPedido(): Intent = shadowOf(this).nextStartedActivityForResult.intent

    @Test
    fun providerVemDaBiblioteca() {
        val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
        val info = ctx.packageManager.resolveContentProvider("${ctx.packageName}.easycam", PackageManager.MATCH_ALL)
        println("Provider mesclado no app: ${info?.name} (authority ${info?.authority})")
        assertEquals("br.com.keysed.easycam.EasyCamFileProvider", info?.name)
    }

    @Test
    fun cameraGaleriaECancelar() {
        EasyCam.uriFor = { _, f -> Uri.fromFile(f) }   // Robolectric no Windows
        ActivityScenario.launch(MainActivity::class.java).use { cenario ->
            lateinit var act: MainActivity
            cenario.onActivity { act = it }
            run {
                // Câmera
                act.btnCamera.performClick()
                val pedido = act.ultimoPedido()
                val destino = IntentCompat.getParcelableExtra(pedido, MediaStore.EXTRA_OUTPUT, Uri::class.java)!!
                println("Câmera → ${pedido.action} · gravar em ${File(destino.path!!).parentFile!!.name}/")
                File(destino.path!!).outputStream().use { Bitmap.createBitmap(60, 80, Bitmap.Config.ARGB_8888).compress(Bitmap.CompressFormat.JPEG, 90, it) }
                shadowOf(act).receiveResult(pedido, Activity.RESULT_OK, null)
                println("Depois da câmera: ${act.aviso.text} · arquivos: ${EasyCam.photosDir(act).list()!!.size}")

                // Câmera cancelada: o arquivo vazio é apagado
                act.btnCamera.performClick()
                shadowOf(act).receiveResult(act.ultimoPedido(), Activity.RESULT_CANCELED, null)
                println("Câmera cancelada: ${act.aviso.text} · arquivos: ${EasyCam.photosDir(act).list()!!.size}")
                assertEquals(1, EasyCam.photosDir(act).list()!!.size)

                // Galeria
                act.btnGaleria.performClick()
                val pick = act.ultimoPedido()
                println("Galeria → ${pick.action}")
                val escolhida = File(act.cacheDir, "g.jpg").apply { writeBytes(File(destino.path!!).readBytes()) }
                shadowOf(act).receiveResult(pick, Activity.RESULT_OK, Intent().setData(Uri.fromFile(escolhida)))
                println("Depois da galeria: ${act.aviso.text}")
                assertTrue(act.aviso.text.startsWith("Foto pronta"))
            }
        }
    }
}
