package com.coswipe.componentes

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.test.*
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

/**
 * Pruebas de interfaz de los componentes con Compose UI Testing y JUnit 5.
 *
 * Cada test muestra un componente aislado, simula una acción del usuario o un cambio
 * de estado y comprueba lo que aparece en pantalla y los eventos que emite.
 * Se ejecutan en un emulador o en un móvil.
 */
@OptIn(ExperimentalTestApi::class)
@DisplayName("Componentes: pruebas de interfaz")
class ComponentesUiTest {
    @Test
    @DisplayName("Muestra el rango inicial y actualiza las etiquetas al cambiar el estado")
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
    @DisplayName("Al mover la barra emite un rango nuevo y válido")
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
    @DisplayName("Usa las etiquetas personalizadas")
    fun barraDineroEtiquetasPersonalizadas() {
        runComposeUiTest {
            setContent { MaterialTheme { BarraDinero(etiquetaMinimo = "Min", etiquetaMaximo = "Max") } }
            onNodeWithText("Min: 20 €").assertIsDisplayed()
            onNodeWithText("Max: 80 €").assertIsDisplayed()
        }
    }

    @Test
    @DisplayName("Al mover la barra emite el nuevo número y muestra 10+")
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
    @DisplayName("Con 1 jugador usa la palabra en singular")
    fun barraJugadorSingular() {
        runComposeUiTest {
            setContent { MaterialTheme { BarraJugador(Jugadores(1)) } }
            onNodeWithText("1 jugador").assertIsDisplayed()
        }
    }

    @Test
    @DisplayName("Deshabilitada no se puede mover")
    fun barraJugadorDeshabilitada() {
        runComposeUiTest {
            setContent { MaterialTheme { BarraJugador(habilitado = false) } }
            onNodeWithTag("rangoJugadores").assertIsNotEnabled()
        }
    }

    @Test
    @DisplayName("Cada botón emite su voto en el orden pulsado")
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
    @DisplayName("Deshabilitados no se pueden pulsar")
    fun botonesDeshabilitados() {
        runComposeUiTest {
            setContent { MaterialTheme { BotonLikeDislike(habilitado = false) } }
            onNodeWithTag("botonLike").assertIsNotEnabled()
            onNodeWithTag("botonDislike").assertIsNotEnabled()
        }
    }

    @Test
    @DisplayName("Tras votar, informa del voto a la accesibilidad")
    fun botonesInformanDelVoto() {
        runComposeUiTest {
            setContent { MaterialTheme { BotonLikeDislike() } }
            onNodeWithTag("botonLike").performClick()
            onNode(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "♡ Me gusta")).assertExists()
        }
    }

    @Test
    @DisplayName("Usa los textos personalizados")
    fun botonesTextosPersonalizados() {
        runComposeUiTest {
            setContent { MaterialTheme { BotonLikeDislike(textoLike = "Like", textoDislike = "Pass") } }
            onNodeWithText("Like").assertIsDisplayed()
            onNodeWithText("Pass").assertIsDisplayed()
        }
    }

    @Test
    @DisplayName("Filtra lo pegado y emite el PIN solo cuando está completo")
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
    @DisplayName("Vacío no muestra el mensaje de error")
    fun pinVacioSinError() {
        runComposeUiTest {
            setContent { MaterialTheme { CampoPin() } }
            onNodeWithText("Introduce los seis caracteres").assertDoesNotExist()
        }
    }

    @Test
    @DisplayName("Con el alfabeto de sala convierte a mayúsculas y acepta letras")
    fun pinAlfabetoDeSala() {
        runComposeUiTest {
            val pin = mutableStateOf("")
            val completos = mutableListOf<String>()
            setContent { MaterialTheme { CampoPin(pin.value, { pin.value = it }, caracteres = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789", onPinCompleto = { completos.add(it) }) } }
            onNodeWithTag("campoPin").performTextInput("ab23cd")
            runOnIdle { assertEquals("AB23CD", pin.value); assertEquals(listOf("AB23CD"), completos) }
        }
    }

    @Test
    @DisplayName("Deshabilitado no se puede editar")
    fun pinDeshabilitado() {
        runComposeUiTest {
            setContent { MaterialTheme { CampoPin(habilitado = false) } }
            onNodeWithTag("campoPin").assertIsNotEnabled()
        }
    }

    @Test
    @DisplayName("Se actualiza con el número y mantiene el anterior si llega un negativo")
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
    @DisplayName("Usa la etiqueta personalizada")
    fun participantesEtiquetaPersonalizada() {
        runComposeUiTest {
            setContent { MaterialTheme { IndicadorParticipantesSala(3, etiqueta = "En la sala") } }
            onNodeWithText("En la sala: 3").assertIsDisplayed()
        }
    }

    @Test
    @DisplayName("Cambia el texto al conectarse y desconectarse")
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

    @Test
    @DisplayName("Usa los textos personalizados")
    fun estadoTextosPersonalizados() {
        runComposeUiTest {
            setContent { MaterialTheme { PanelEstadoSala(true, textoConectado = "Online", textoDesconectado = "Offline") } }
            onNodeWithText("Online").assertIsDisplayed()
            onNodeWithText("Offline").assertDoesNotExist()
        }
    }
}
