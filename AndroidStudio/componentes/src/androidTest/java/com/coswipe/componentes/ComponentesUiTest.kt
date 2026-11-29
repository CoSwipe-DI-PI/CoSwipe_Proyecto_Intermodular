package com.coswipe.componentes

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.test.*
import androidx.compose.ui.semantics.SemanticsActions
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

@OptIn(ExperimentalTestApi::class)
class ComponentesUiTest {

    @Test
    fun barraDineroMuestraRangoInicialYActualizaEtiquetas() {
        runComposeUiTest {
            val valor = mutableStateOf(Presupuesto())
            setContent { MaterialTheme { BarraDinero(valor.value, { valor.value = it }) } }
            onNodeWithText("Mínimo: 20 €").assertIsDisplayed()
            onNodeWithText("Máximo: 80 €").assertIsDisplayed()
            runOnIdle { valor.value = Presupuesto(25,100) }
            onNodeWithText("Mínimo: 25 €").assertIsDisplayed()
            onNodeWithText("Máximo: 100+ €").assertIsDisplayed()
        }
    }

    @Test
    fun barraDineroEmiteCambioDesdeControl() {
        runComposeUiTest {
            val valor = mutableStateOf(Presupuesto())
            setContent { MaterialTheme { BarraDinero(valor.value, { valor.value = it }) } }
            val slider = SemanticsMatcher.keyIsDefined(SemanticsActions.SetProgress)
            onAllNodes(slider, useUnmergedTree = true)[0].performSemanticsAction(SemanticsActions.SetProgress) { it(40f) }
            runOnIdle { assertTrue(valor.value != Presupuesto()); assertTrue(valor.value.minimo <= valor.value.maximo) }
        }
    }

    @Test
    fun barraJugadorEmiteCambio() {
        runComposeUiTest {
            val valor = mutableStateOf(Jugadores())
            setContent { MaterialTheme { BarraJugador(valor.value, { valor.value = it }) } }
            onNodeWithText("2 jugadores").assertIsDisplayed()
            onNodeWithTag("rangoJugadores").performSemanticsAction(SemanticsActions.SetProgress) { it(10f) }
            onNodeWithText("10+ jugadores").assertIsDisplayed()
            runOnIdle { assertEquals(10, valor.value.numero) }
        }
    }

    @Test
    fun botonesDespachanVotos() {
        runComposeUiTest {
            val votos = mutableListOf<VotoComponente>()
            setContent { MaterialTheme { BotonLikeDislike(onVoto = { votos.add(it) }) } }
            onNodeWithTag("botonLike").performClick()
            onNodeWithTag("botonDislike").performClick()
            runOnIdle { assertEquals(listOf(VotoComponente.LIKE, VotoComponente.DISLIKE), votos) }
        }
    }

    @Test
    fun botonesDeshabilitados() {
        runComposeUiTest {
            setContent { MaterialTheme { BotonLikeDislike(habilitado = false) } }
            onNodeWithTag("botonLike").assertIsNotEnabled()
            onNodeWithTag("botonDislike").assertIsNotEnabled()
        }
    }

    @Test
    fun pinFiltraPegadoYEmiteCompleto() {
        runComposeUiTest {
            val pin = mutableStateOf("")
            val completos = mutableListOf<String>()
            setContent { MaterialTheme { CampoPin(pin.value, { pin.value = it }, onPinCompleto = { completos.add(it) }) } }
            onNodeWithTag("campoPin").performTextInput("a123")
            runOnIdle { assertEquals("123", pin.value); assertTrue(completos.isEmpty()) }
            onNodeWithText("Introduce los seis caracteres").assertIsDisplayed()
            onNodeWithTag("campoPin").performTextReplacement("1234567")
            runOnIdle { assertEquals("123456", pin.value); assertEquals(listOf("123456"), completos) }
        }
    }

    @Test
    fun participantesActualizaEIgnoraNegativos() {
        runComposeUiTest {
            val numero = mutableIntStateOf(0)
            setContent { MaterialTheme { IndicadorParticipantesSala(numero.intValue) } }
            onNodeWithText("Participantes: 0").assertIsDisplayed()
            runOnIdle { numero.intValue = 5 }
            onNodeWithText("Participantes: 5").assertIsDisplayed()
            runOnIdle { numero.intValue = -2 }
            onNodeWithText("Participantes: 5").assertIsDisplayed()
        }
    }

    @Test
    fun estadoCambiaConexion() {
        runComposeUiTest {
            val conectado = mutableStateOf(false)
            setContent { MaterialTheme { PanelEstadoSala(conectado.value) } }
            onNodeWithText("Desconectado").assertIsDisplayed()
            runOnIdle { conectado.value = true }
            onNodeWithText("Conectado").assertIsDisplayed()
            runOnIdle { conectado.value = false }
            onNodeWithText("Desconectado").assertIsDisplayed()
        }
    }
}
