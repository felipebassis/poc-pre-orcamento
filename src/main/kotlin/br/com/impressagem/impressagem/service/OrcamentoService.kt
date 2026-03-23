package br.com.impressagem.impressagem.service

import br.com.impressagem.impressagem.extensions.toDuration
import br.com.impressagem.impressagem.web.OrcamentoDTO
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.util.StopWatch
import org.springframework.web.multipart.MultipartFile
import java.io.File
import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import java.nio.file.Path
import java.util.concurrent.TimeUnit
import java.util.zip.ZipFile
import kotlin.io.path.absolutePathString

@Service
class OrcamentoService {

    private val logger = LoggerFactory.getLogger(this.javaClass)
    private val slicerConfig: Path = ResourceUtils.getConfigFile()
    private val slicer: Path = ResourceUtils.getSlicerPath()

    private val regexExtracaoTempoEstimado = Regex(";\\s*total estimated time\\s*:\\s*([\\d\\sdhms]+)")
    private val regexExtracaoQuantidadeFilamento = Regex(";\\s*filament\\sused\\s\\[g]\\s*=\\s*(\\d+)\\.(\\d+)")

    fun calcularOrcamento(stlFile: MultipartFile): OrcamentoDTO {
        val outputDir = ResourceUtils.createTempDir()
        try {
            val stopWatch = StopWatch()
            val stl = ResourceUtils.createTempStl(outputDir)
            stlFile.transferTo(stl)
            val outputFile = ResourceUtils.createTempOutput3mf(outputDir)

            stopWatch.start()
            logger.info("Iniciando processo de geração do arquivo .gcode")
            val processoGeracaoGcode = ProcessBuilder(
                "xvfb-run", "-a",
                slicer.absolutePathString(),
                "--arrange", "1",
                "--orient", "1",
                "--slice", "0",
                "--export-3mf", outputFile.absolutePath,
                slicerConfig.absolutePathString(),
                stl.absolutePath
            ).start()
            if (processoGeracaoGcode.waitFor() == 0) {
                stopWatch.stop()
                logger.info("Finalizado a geração do arquivo .gcode. Tempo: {}s", stopWatch.getTotalTime(TimeUnit.SECONDS))

                return extrairInformacoes(outputFile)
            }
            throw IllegalStateException("Erro ao gerar arquivo gcode")
        } finally {
            outputDir.toFile().deleteRecursively()
        }
    }

    private fun extrairInformacoes(outputFile: File): OrcamentoDTO = ZipFile(outputFile).use {
        val gcode = it.getEntry("Metadata/plate_1.gcode")
        if (gcode != null) {
            it.getInputStream(gcode).bufferedReader().use { reader ->
                val fileContent = reader.readText()
                val tempoEstimado = regexExtracaoTempoEstimado.find(fileContent)
                    ?.groupValues
                    ?.get(1)
                    ?.trim()
                    ?.toDuration() ?: throw IllegalStateException("Tempo estimado não encontrado no arquivo gcode")
                val quantidadeFilamento = regexExtracaoQuantidadeFilamento.find(fileContent)
                    ?.groupValues
                    ?.get(1)
                    ?.toDoubleOrNull() ?: throw IllegalStateException("Quantidade de filamento gasto não encontrado no arquivo gcode")
                return OrcamentoDTO(
                    valorOrcamento = BigDecimal(tempoEstimado.toMinutes() * (POTENCIA_A1 * (KILLOWATT_HORA / 60)) + (quantidadeFilamento * GRAMA_DO_FILAMENTO) * (1 + MARGEM_LUCRO), MathContext(2, RoundingMode.UP))
                )
            }
        }
        throw IllegalStateException("Arquivo gcode não encontrado")
    }

    companion object {
        private const val POTENCIA_A1 = 0.15
        private const val KILLOWATT_HORA =  0.859565
        private const val GRAMA_DO_FILAMENTO = 100.0 / 1000
        private const val MARGEM_LUCRO = 3.00
    }
}