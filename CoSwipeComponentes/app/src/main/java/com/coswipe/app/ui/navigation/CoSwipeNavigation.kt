package com.coswipe.app.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.coswipe.app.ui.screens.*
import com.coswipe.app.viewmodel.CoSwipeViewModel

@Composable fun CoSwipeNavigation(vm: CoSwipeViewModel) {
    val language by vm.language.collectAsStateWithLifecycle()
    CompositionLocalProvider(LocalLanguage provides language, LocalSetLanguage provides vm::setLanguage) {
        NavigationContent(vm)
    }
}
@Composable private fun NavigationContent(vm: CoSwipeViewModel) {
    val s by vm.state.collectAsStateWithLifecycle()
    val nav = rememberNavController()
    var confirmExit by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    val exit: () -> Unit = { if (!s.busy) confirmExit = true }
    LaunchedEffect(s.route) {
        if (nav.currentDestination?.route != s.route) nav.navigate(s.route) {
            popUpTo("home") { inclusive = s.route == "home" }
            launchSingleTop = true
        }
    }
    BackHandler(enabled = s.route != "home") { if (!s.busy) { if (s.route == "closed") vm.reset() else if (s.route == "results") vm.leave() else confirmExit = true } }
    NavHost(navController = nav, startDestination = "home") {
        composable("home") { HomeScreen(s, vm::setPin, vm::join, vm::create) }
        composable("loading") { LoadingScreen() }
        composable("setup") { SetupScreen(s, vm::setCategory, vm::toggleGenre, vm::togglePlatform, vm::setJugadores, vm::setPresupuesto, vm::saveConfiguration, vm::start, exit) }
        composable("lobby") { LobbyScreen(s, exit) }
        composable("voting") { VotingScreen(s, vm::vote, exit) }
        composable("waiting") { WaitingScreen(s, vm::finish, exit) }
        composable("more") { MoreContentScreen(s, vm::retryCatalog, exit) }
        composable("results") { ResultsScreen(s, { confirmDelete = true }, vm::leave) }
        composable("closed") { ClosedScreen(vm::reset) }
    }
    if (confirmDelete) AlertDialog(onDismissRequest = { confirmDelete = false }, title = { Text(tr("¿Eliminar la sala?", "Delete this room?")) }, text = { Text(tr("Se eliminarán sus votos, tarjetas y resultados para todos.", "Votes, cards and results will be deleted for everyone.")) }, confirmButton = { TextButton(onClick = { confirmDelete = false; vm.deleteRoom() }) { Text(tr("Eliminar", "Delete")) } }, dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text(tr("Cancelar", "Cancel")) } })
    if (confirmExit) AlertDialog(onDismissRequest = { confirmExit = false }, title = { Text(tr("¿Salir de la sala?", "Leave this room?")) },
        text = { Text(when (s.route) { "lobby" -> tr("Abandonarás la sala de espera.", "You will leave the waiting room."); "setup" -> tr("Cerrarás la sala.", "You will close the room."); else -> tr("Puedes volver con el mismo código y dispositivo.", "You can return with the same code and device.") }) },
        confirmButton = { TextButton(onClick = { confirmExit = false; vm.leave() }) { Text(tr("Salir", "Exit")) } },
        dismissButton = { TextButton(onClick = { confirmExit = false }) { Text(tr("Continuar", "Continue")) } })
    s.error?.let { error -> AlertDialog(onDismissRequest = vm::dismissError, title = { Text(tr("No se pudo completar", "Could not complete")) }, text = { Text(errorLabel(error)) },
        confirmButton = { TextButton(onClick = vm::dismissError) { Text(tr("Aceptar", "OK")) } },
        dismissButton = { if (s.room != null && s.online) TextButton(onClick = { vm.dismissError(); vm.reconnect() }) { Text(tr("Reconectar", "Reconnect")) } }) }
}
