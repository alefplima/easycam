# EasyCam

Câmera e galeria no Android com uma linha. A EasyCam junta o que todo app precisa para receber uma foto:

- **TakePicture**: o app de câmera grava a foto inteira (não a miniatura) numa pasta privada do app;
- **Photo Picker**: o usuário escolhe uma foto, e o app recebe só aquela;
- **FileProvider**: já declarado no Manifest da biblioteca e mesclado no seu app automaticamente.

O app **não precisa de nenhuma permissão**. Não declare `CAMERA`: se ela estiver declarada e não tiver sido concedida, a câmera lança `SecurityException`.

## Instalação

```kotlin
// app/build.gradle.kts
dependencies {
    implementation("br.com.keysed:easycam:1.0.0")
}
```

Requisitos: minSdk 24 e o repositório `mavenCentral()`, que já vem nos projetos novos do Android Studio.

## Uso

```kotlin
class MainActivity : AppCompatActivity() {

    // Crie como propriedade, antes de a tela aparecer
    private val cam = EasyCam(this, onCancel = { aviso.text = "Nenhuma foto" }) { uri ->
        imagem.load(uri)   // Coil, Glide... ou imagem.setImageURI(uri)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        // ...
        btnCamera.setOnClickListener { cam.takePhoto() }
        btnGaleria.setOnClickListener { cam.pickPhoto() }
    }
}
```

- Também funciona dentro de um `Fragment`: `EasyCam(this) { uri -> ... }`.
- As fotos da câmera ficam em `EasyCam.photosDir(context)`.
- Quando o usuário cancela, o arquivo vazio é apagado.

### Testes com Robolectric no Windows

No Robolectric para Windows, o FileProvider não reconhece caminhos com `\`. Troque o gerador de endereço só no teste:

```kotlin
EasyCam.uriFor = { _, arquivo -> Uri.fromFile(arquivo) }
```

O módulo `exemplo` traz um teste que faz o papel da câmera e do Photo Picker.

## Licença

MIT. Criada por Alessandro Lima ([keysed.com.br](https://keysed.com.br/)) para a disciplina de Programação para Dispositivos Móveis.
