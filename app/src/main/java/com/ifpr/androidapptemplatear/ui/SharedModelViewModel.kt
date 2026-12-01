package com.ifpr.androidapptemplatear.ui

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class SharedModelViewModel : ViewModel() {

    val selectedModel = MutableLiveData<String>()
    val pontuacao = MutableLiveData(0)
    val tentativas = MutableLiveData(0)
    val gameOver = MutableLiveData(false)

    // true somente enquanto existe uma pedra exibida na cena.
    val pedraVisivel = MutableLiveData(false)

    // true somente quando a pedra exibida é um diamante ainda não coletado.
    val diamanteDisponivel = MutableLiveData(false)

    private var ultimaPedraSorteada: String? = null

    fun sortearPedra(pedras: List<String>): String? {
        if (pedras.isEmpty() || gameOver.value == true) return null

        val opcoes = pedras
            .filterNot { it == ultimaPedraSorteada }
            .ifEmpty { pedras }

        return opcoes.random().also { ultimaPedraSorteada = it }
    }

    fun selectModel(modelPath: String) {
        selectedModel.value = modelPath
    }

    /** Inicia uma nova escavação e solicita a exibição da pedra sorteada. */
    fun escavar(modelPath: String) {
        if (gameOver.value == true) return

        // Alternar para false e true também força uma nova exibição
        // quando o sorteio resultar no mesmo arquivo da escavação anterior.
        pedraVisivel.value = false
        diamanteDisponivel.value = false

        selectedModel.value = modelPath
        ultimaPedraSorteada = modelPath

        val encontrouDiamante = modelPath.contains("diamante", ignoreCase = true)
        if (encontrouDiamante) {
            diamanteDisponivel.value = true
            tentativas.value = 0
        } else {
            val novasTentativas = (tentativas.value ?: 0) + 1
            tentativas.value = novasTentativas
            if (novasTentativas >= 3) {
                gameOver.value = true
                return
            }
        }

        pedraVisivel.value = true
    }

    /** Coleta apenas um diamante visível e soma os pontos uma única vez. */
    fun coletarDiamante(): Boolean {
        if (gameOver.value == true) return false
        if (pedraVisivel.value != true) return false
        if (diamanteDisponivel.value != true) return false

        diamanteDisponivel.value = false
        pedraVisivel.value = false
        pontuacao.value = (pontuacao.value ?: 0) + 10
        return true
    }

    fun jogarNovamente() {
        pontuacao.value = 0
        tentativas.value = 0
        gameOver.value = false
        diamanteDisponivel.value = false
        pedraVisivel.value = false
        ultimaPedraSorteada = null
        selectedModel.value = "Diamante.glb"
    }
}
