package br.com.impressagem.impressagem.service

import java.io.File
import java.nio.file.Files
import java.nio.file.Path
import java.util.*
import kotlin.io.path.toPath

object ResourceUtils {

    fun createTempStl(directory: Path): File = Files.createTempFile(directory.toAbsolutePath(), "stl", ".stl")
        .toFile()

    fun createTempOutput3mf(directory: Path): File = Files.createTempFile(directory.toAbsolutePath(), "output", ".3mf")
        .toFile()

    fun getConfigFile(): Path =
        this.javaClass.classLoader.getResource("slicer-config/config.3mf")
        ?.toURI()
        ?.toPath()
        ?: throw IllegalStateException("Diretorio de configuracao não encontrado.")

    fun createTempDir(): Path = Files.createTempDirectory(UUID.randomUUID().toString())

    fun getSlicerPath(): Path =
        this.javaClass.classLoader.getResource("orca-slicer/OrcaSlicer_Linux_AppImage_Ubuntu2404_V2.3.1.AppImage")
            ?.toURI()
            ?.toPath()
            ?: throw IllegalStateException("Fatiador não encontrado.")
}