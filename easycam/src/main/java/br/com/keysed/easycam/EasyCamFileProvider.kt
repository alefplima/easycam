package br.com.keysed.easycam

import androidx.core.content.FileProvider

/** Subclasse própria: não colide com um FileProvider que o app já tenha. */
class EasyCamFileProvider : FileProvider()
