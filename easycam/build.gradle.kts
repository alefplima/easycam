plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.maven.publish)
    signing
}

android {
    namespace = "br.com.keysed.easycam"
    compileSdk { version = release(37) }
    defaultConfig {
        minSdk = 24
        consumerProguardFiles("consumer-rules.pro")
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    // api: quem usa a EasyCam recebe Uri, ComponentActivity e Fragment destas bibliotecas
    api(libs.androidx.activity.ktx)
    api(libs.androidx.fragment.ktx)
    implementation(libs.androidx.core.ktx)
}

// Publicação no Maven Central (Central Portal). Credenciais e chave ficam FORA do projeto,
// em ~/.gradle/gradle.properties: mavenCentralUsername, mavenCentralPassword, signing.gnupg.keyName
mavenPublishing {
    publishToMavenCentral()
    // assina só quando a chave está configurada (o publishToMavenLocal funciona sem ela)
    if (providers.gradleProperty("signing.gnupg.keyName").isPresent) signAllPublications()
    coordinates("br.com.keysed", "easycam", "1.0.0")
    pom {
        name.set("EasyCam")
        description.set("Câmera e galeria no Android com uma linha: TakePicture + Photo Picker + FileProvider prontos, sem permissões.")
        inceptionYear.set("2026")
        url.set("https://github.com/alefplima/easycam")
        licenses {
            license {
                name.set("MIT License")
                url.set("https://opensource.org/license/mit")
                distribution.set("repo")
            }
        }
        developers {
            developer {
                id.set("alefplima")
                name.set("Alessandro Lima")
                url.set("https://keysed.com.br/")
            }
        }
        scm {
            url.set("https://github.com/alefplima/easycam")
            connection.set("scm:git:git://github.com/alefplima/easycam.git")
            developerConnection.set("scm:git:ssh://git@github.com/alefplima/easycam.git")
        }
    }
}

// Assina com o gpg instalado (a senha da chave é pedida pelo próprio gpg, nunca fica em arquivo)
signing { useGpgCmd() }
