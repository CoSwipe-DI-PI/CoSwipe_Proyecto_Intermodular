package com.coswipe.componentes
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.test.*
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
@OptIn(ExperimentalTestApi::class)
@DisplayName("Componentes: pruebas de interfaz")
class ComponentesUiTest {
    @Test fun barraDineroMuestraRangoInicialYActualizaEtiquetas() {
        runComposeUiTest {
            val valor = mutableStateOf(Presupuesto())
            setContent { MaterialTheme { BarraDinero(valor.value, { valor.value = it }) } }
            onNodeWithText("Mínimo: 20 €").assertIsDisplayed(); onNodeWithText("Máximo: 80 €").assertIsDisplayed()
            runOnIdle { valor.value = Presupuesto(25, 100) }
            onNodeWithText("Mínimo: 25 €").assertIsDisplayed(); onNodeWithText("Máximo: 100+ €").assertIsDisplayed()
        }
    }
    @Test fun barraDineroEmiteCambioDesdeControl() {
        runComposeUiTest {
            val valor = mutableStateOf(Presupuesto()); setContent { MaterialTheme { BarraDinero(valor.value, { valor.value = it }) } }
            val slider = SemanticsMatcher.keyIsDefined(SemanticsActions.SetProgress)
            onAllNodes(slider, useUnmergedTree = true)[0].performSemanticsAction(SemanticsActions.SetProgress) { it(40f) }
            runOnIdle { assertTrue(valor.value != Presupuesto()); assertTrue(valor.value.minimo <= valor.value.maximo) }
        }
    }
    @Test fun barraDineroEtiquetasPersonalizadas() { runComposeUiTest { setContent { MaterialTheme { BarraDinero(etiquetaMinimo = "Min", etiquetaMaximo = "Max") } }; onNodeWithText("Min: 20 €").assertIsDisplayed(); onNodeWithText("Max: 80 €").assertIsDisplayed() } }
    @Test fun barraJugadorEmiteCambio() { runComposeUiTest { val valor = mutableStateOf(Jugadores()); setContent { MaterialTheme { BarraJugador(valor.value, { valor.value = it }) } }; onNodeWithText("2 jugadores").assertIsDisplayed(); onNodeWithTag("rangoJugadores").performSemanticsAction(SemanticsActions.SetProgress) { it(10f) }; onNodeWithText("10+ jugadores").assertIsDisplayed(); runOnIdle { assertEquals(10, valor.value.numero) } } }
    @Test fun barraJugadorSingular() { runComposeUiTest { setContent { MaterialTheme { BarraJugador(Jugadores(1)) } }; onNodeWithText("1 jugador").assertIsDisplayed() } }
    @Test fun barraJugadorDeshabilitada() { runComposeUiTest { setContent { MaterialTheme { BarraJugador(habilitado = false) } }; onNodeWithTag("rangoJugadores").assertIsNotEnabled() } }
    @Test fun botonesDespachanVotos() { runComposeUiTest { val votos = mutableListOf<VotoComponente>(); setContent { MaterialTheme { BotonLikeDislike(onVoto = { votos.add(it) }) } }; onNodeWithTag("botonLike").performClick(); onNodeWithTag("botonDislike").performClick(); runOnIdle { assertEquals(listOf(VotoComponente.LIKE, VotoComponente.DISLIKE), votos) } } }
    @Test fun botonesDeshabilitados() { runComposeUiTest { setContent { MaterialTheme { BotonLikeDislike(habilitado = false) } }; onNodeWithTag("botonLike").assertIsNotEnabled(); onNodeWithTag("botonDislike").assertIsNotEnabled() } }
    @Test fun botonesInformanDelVoto() { runComposeUiTest { setContent { MaterialTheme { BotonLikeDislike() } }; onNodeWithTag("botonLike").performClick(); onNode(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "♡ Me gusta")).assertExists() } }
    @Test fun botonesTextosPersonalizados() { runComposeUiTest { setContent { MaterialTheme { BotonLikeDislike(textoLike = "Like", textoDislike = "Pass") } }; onNodeWithText("Like").assertIsDisplayed(); onNodeWithText("Pass").assertIsDisplayed() } }
    @Test fun pinFiltraPegadoYEmiteCompleto() { runComposeUiTest { val pin = mutableStateOf(""); val completos = mutableListOf<String>(); setContent { MaterialTheme { CampoPin(pin.value, { pin.value = it }, onPinCompleto = { completos.add(it) }) } }; onNodeWithTag("campoPin").performTextInput("a123"); runOnIdle { assertEquals("123", pin.value); assertTrue(completos.isEmpty()) }; onNodeWithText("Introduce los seis caracteres").assertIsDisplayed(); onNodeWithTag("campoPin").performTextReplacement("1234567"); runOnIdle { assertEquals("123456", pin.value); assertEquals(listOf("123456"), completos) } } }
    @Test fun pinVacioSinError() { runComposeUiTest { setContent { MaterialTheme { CampoPin() } }; onNodeWithText("Introduce los seis caracteres").assertDoesNotExist() } }
    @Test fun pinAlfabetoDeSala() { runComposeUiTest { val pin = mutableStateOf(""); val completos = mutableListOf<String>(); setContent { MaterialTheme { CampoPin(pin.value, { pin.value = it }, caracteres = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789", onPinCompleto = { completos.add(it) }) } }; onNodeWithTag("campoPin").performTextInput("ab23cd"); runOnIdle { assertEquals("AB23CD", pin.value); assertEquals(listOf("AB23CD"), completos) } } }
    @Test fun pinDeshabilitado() { runComposeUiTest { setContent { MaterialTheme { CampoPin(habilitado = false) } }; onNodeWithTag("campoPin").assertIsNotEnabled() } }
    @Test fun participantesActualizaEIgnoraNegativos() { runComposeUiTest { val numero = mutableIntStateOf(0); setContent { MaterialTheme { IndicadorParticipantesSala(numero.intValue) } }; onNodeWithText("Participantes: 0").assertIsDisplayed(); runOnIdle { numero.intValue = 5 }; onNodeWithText("Participantes: 5").assertIsDisplayed(); runOnIdle { numero.intValue = -2 }; onNodeWithText("Participantes: 5").assertIsDisplayed() } }
    @Test fun participantesEtiquetaPersonalizada() { runComposeUiTest { setContent { MaterialTheme { IndicadorParticipantesSala(3, etiqueta = "En la sala") } }; onNodeWithText("En la sala: 3").assertIsDisplayed() } }
    @Test fun estadoCambiaConexion() { runComposeUiTest { val conectado = mutableStateOf(false); setContent { MaterialTheme { PanelEstadoSala(conectado.value) } }; onNodeWithText("Desconectado").assertIsDisplayed(); runOnIdle { conectado.value = true }; onNodeWithText("Conectado").assertIsDisplayed(); runOnIdle { conectado.value = false }; onNodeWithText("Desconectado").assertIsDisplayed() } }
    @Test fun estadoTextosPersonalizados() { runComposeUiTest { setContent { MaterialTheme { PanelEstadoSala(true, textoConectado = "Online", textoDesconectado = "Offline") } }; onNodeWithText("Online").assertIsDisplayed(); onNodeWithText("Offline").assertDoesNotExist() } }
}
