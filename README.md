# EasyCam

[![Maven Central](https://img.shields.io/maven-metadata/v.svg?metadataUrl=https%3A%2F%2Frepo1.maven.org%2Fmaven2%2Fbr%2Fcom%2Fkeysed%2Feasycam%2Fmaven-metadata.xml&label=maven-central)](https://central.sonatype.com/artifact/br.com.keysed/easycam)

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

## Problemas comuns

| Sintoma | Causa e solução |
|---|---|
| `IllegalStateException: ... attempting to register while current state is RESUMED` | A `EasyCam` foi criada dentro do clique. Crie como **propriedade** da Activity/Fragment. |
| `SecurityException` ao abrir a câmera | O app declara `CAMERA` e o usuário não concedeu. Remova `CAMERA` do Manifest. |
| `onCancel` chamado direto, sem abrir nada | O aparelho (ou emulador) não tem app de câmera. |
| `Failed to find configured root` em teste no Windows | Use `EasyCam.uriFor = { _, f -> Uri.fromFile(f) }` no teste (seção acima). |
| `NullPointerException` no `ImageDecoder` ao testar `setImageURI` | Anote a classe de teste com `@GraphicsMode(GraphicsMode.Mode.NATIVE)`. |

## Licença

MIT. Criada por Alessandro Lima ([keysed.com.br](https://keysed.com.br/)) para a disciplina de Programação para Dispositivos Móveis.
