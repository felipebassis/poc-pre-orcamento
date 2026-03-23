package br.com.impressagem.impressagem.web

import br.com.impressagem.impressagem.service.OrcamentoService
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.multipart.MultipartFile

@RestController
@RequestMapping("orcamentos")
internal class OrcamentoController(
    private val orcamentoService: OrcamentoService
) {

    @PostMapping
    internal fun gerarOrcamento(@RequestParam("stl-file") stlFile: MultipartFile) =
        orcamentoService.calcularOrcamento(stlFile)
}