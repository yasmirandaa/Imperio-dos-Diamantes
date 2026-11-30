
package com.ifpr.androidapptemplatear.ui

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class SharedModelViewModel : ViewModel() {

    val selectedModel = MutableLiveData<String>()

    val pontuacao = MutableLiveData(0)

    val tentativas = MutableLiveData(0)

    val gameOver = MutableLiveData(false)

    private val modelosEncontrados = mutableSetOf<String>()

    private var ultimaPedraSorteada: String? = null

    fun sortearPedra(pedras: List<String>): String? {
        if (pedras.isEmpty()) return null
        val opcoes = pedras.filterNot { it == ultimaPedraSorteada }.ifEmpty { pedras }
        return opcoes.random().also { ultimaPedraSorteada = it }
    }

    fun selectModel(modelPath: String) {
        selectedModel.value = modelPath
    }

    fun escavar(modelPath: String) {
        if (gameOver.value == true) return

        selectedModel.value = modelPath
        ultimaPedraSorteada = modelPath
        val encontrada = modelPath.contains("diamante", ignoreCase = true)
        if (encontrada) {
            registrarEncontro(modelPath)
            tentativas.value = 0
        } else {
            val restantes = (tentativas.value ?: 0) + 1
            tentativas.value = restantes
            if (restantes >= 3) gameOver.value = true
        }
    }

    fun jogarNovamente() {
        modelosEncontrados.clear()
        pontuacao.value = 0
        tentativas.value = 0
        gameOver.value = false
        selectedModel.value = "Diamante.glb"
        ultimaPedraSorteada = null
    }

    fun registrarEncontro(modelPath: String) {
        val modeloNovo = modelosEncontrados.add(modelPath)

        if (modeloNovo) {
            pontuacao.value = (pontuacao.value ?: 0) + 10
        }
    }
}
