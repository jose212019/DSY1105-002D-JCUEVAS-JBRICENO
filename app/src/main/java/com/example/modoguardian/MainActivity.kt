package com.example.modoguardian

import com.example.modoguardian.ui.screens.RegisterScreen
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.modoguardian.data.local.AppDatabase
import com.example.modoguardian.model.ModoTema
import com.example.modoguardian.model.Severidad
import com.example.modoguardian.navigation.NavigationEvent
import com.example.modoguardian.navigation.Screen
import com.example.modoguardian.repository.SecurityRepository
import com.example.modoguardian.ui.components.AvisoDatosGuardados
import com.example.modoguardian.ui.components.BarraNavegacion
import com.example.modoguardian.ui.screens.AlertaDetalleScreen
import com.example.modoguardian.ui.screens.AlertasScreen
import com.example.modoguardian.ui.screens.CamaraDetalleScreen
import com.example.modoguardian.ui.screens.CamarasScreen
import com.example.modoguardian.ui.screens.EventosScreen
import com.example.modoguardian.ui.screens.HistorialScreen
import com.example.modoguardian.ui.screens.HomeScreen
import com.example.modoguardian.ui.screens.LoginScreen
import com.example.modoguardian.ui.screens.PostScreen
import com.example.modoguardian.ui.screens.ProfileScreen
import com.example.modoguardian.ui.theme.ModoGuardianTheme
import com.example.modoguardian.viewmodel.CamarasViewModel
import com.example.modoguardian.viewmodel.LoginViewModel
import com.example.modoguardian.viewmodel.MainViewModel
import com.example.modoguardian.viewmodel.PerfilViewModel
import com.example.modoguardian.viewmodel.PostViewModel
import com.example.modoguardian.viewmodel.TemaViewModel

// Actividad principal: tema elegido, base de datos local, navegación con barra inferior y aviso de datos guardados
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            val temaViewModel: TemaViewModel = viewModel()
            val modoTema by temaViewModel.modo.collectAsState()
            val oscuro = when (modoTema) {
                ModoTema.AUTOMATICO -> isSystemInDarkTheme()
                ModoTema.CLARO -> false
                ModoTema.OSCURO -> true
            }

            DisposableEffect(oscuro) {
                this@MainActivity.enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(
                        android.graphics.Color.TRANSPARENT,
                        android.graphics.Color.TRANSPARENT
                    ) { oscuro },
                    navigationBarStyle = SystemBarStyle.auto(
                        android.graphics.Color.TRANSPARENT,
                        android.graphics.Color.TRANSPARENT
                    ) { oscuro }
                )
                onDispose { }
            }

            ModoGuardianTheme(darkTheme = oscuro) {
                val navController = rememberNavController()
                val contexto = LocalContext.current
                val baseDatos = remember { AppDatabase.obtener(contexto) }

                val mainViewModel: MainViewModel = viewModel(
                    factory = viewModelFactory {
                        initializer {
                            MainViewModel(
                                SecurityRepository(
                                    eventoDao = baseDatos.eventoDao(),
                                    accionDao = baseDatos.accionDao()
                                )
                            )
                        }
                    }
                )
                val loginViewModel: LoginViewModel = viewModel()
                val perfilViewModel: PerfilViewModel = viewModel()
                val estadoLogin by loginViewModel.estado.collectAsState()
                LaunchedEffect(estadoLogin.email, estadoLogin.rol) {
                    mainViewModel.establecerUsuario(estadoLogin.email, estadoLogin.rol)
                }
                val postViewModel: PostViewModel = viewModel()
                val camarasViewModel: CamarasViewModel = viewModel()

                val eventos by mainViewModel.events.collectAsState()
                val datosGuardados by mainViewModel.mostrandoDatosGuardados.collectAsState()
                val alertasPendientes = eventos.count { (it.severidad == Severidad.ALTA || it.severidad == Severidad.MEDIA) && !it.isResolved }

                val entradaActual by navController.currentBackStackEntryAsState()
                val rutaActual = entradaActual?.destination?.route
                val rutasConBarra = listOf(Screen.Home.route, Screen.Cameras.route, Screen.Events.route, Screen.Alerts.route, Screen.Profile.route, Screen.AlertDetail.route, Screen.CameraDetail.route, Screen.History.route, Screen.Posts.route, Screen.Settings.route)
                // En el detalle de una alerta o de una camara se resalta la pestana a la que pertenece
                val rutaBarra = when (rutaActual) { Screen.AlertDetail.route -> Screen.Alerts.route; Screen.CameraDetail.route -> Screen.Cameras.route
                    Screen.History.route, Screen.Settings.route -> Screen.Profile.route
                    Screen.Posts.route -> Screen.Home.route; Screen.History.route, Screen.Settings.route -> Screen.Profile.route; Screen.Posts.route -> Screen.Home.route; else -> rutaActual }

                LaunchedEffect(rutaActual) {
                    if (rutaActual == Screen.Events.route) {
                        mainViewModel.cargarEventos(silencioso = true)
                    }
                }

                LaunchedEffect(Unit) {
                    mainViewModel.navigationEvent.collect { evento ->
                        when (evento) {
                            is NavigationEvent.NavigateTo -> {
                                navController.navigate(evento.destination.route) {
                                    if (evento.limpiarPila) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            inclusive = true
                                        }
                                    }
                                    launchSingleTop = true
                                }
                            }

                            NavigationEvent.NavigateBack -> {
                                navController.popBackStack()
                            }
                        }
                    }
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    bottomBar = {
                        if (rutaActual != null && rutaActual != Screen.Login.route) {
                            Column {
                                if (datosGuardados) {
                                    AvisoDatosGuardados(onReintentar = { mainViewModel.cargarEventos() })
                                }
                                BarraNavegacion(
                                    rutaActual = rutaBarra,
                                    alertasPendientes = alertasPendientes,
                                    onSeleccionar = { destino ->
                                        // Si esta en el detalle de esa pestana, vuelve a su lista
                                        val volvio = rutaActual != destino.route &&
                                            rutaBarra == destino.route &&
                                            navController.popBackStack(destino.route, false)
                                        if (!volvio) {
                                            navController.navigate(destino.route) {
                                                popUpTo(Screen.Home.route) { saveState = true }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        }
                                    }
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = Screen.Login.route,
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable(Screen.Login.route) {
                            LoginScreen(
                                loginViewModel = loginViewModel,
                                mainViewModel = mainViewModel
                            )
                        }
                        composable(Screen.Register.route) { RegisterScreen(loginViewModel, mainViewModel) { navController.popBackStack() } }
                    composable(Screen.Home.route) {
                            HomeScreen(
                                loginViewModel = loginViewModel,
                                mainViewModel = mainViewModel
                            )
                        }
                        composable(Screen.Cameras.route) {
                            CamarasScreen(
                                camarasViewModel = camarasViewModel,
                                mainViewModel = mainViewModel,
                                onAbrirCamara = { id ->
                                    navController.navigate(Screen.CameraDetail.crearRuta(id))
                                }
                            )
                        }
                        composable(Screen.Events.route) {
                            EventosScreen(
                                loginViewModel = loginViewModel,
                                mainViewModel = mainViewModel
                            )
                        }
                        composable(Screen.Alerts.route) {
                            AlertasScreen(
                                mainViewModel = mainViewModel,
                                onAbrirAlerta = { id ->
                                    navController.navigate(Screen.AlertDetail.crearRuta(id))
                                }
                            )
                        }
                        composable(
                            route = Screen.AlertDetail.route,
                            arguments = listOf(navArgument("id") { type = NavType.StringType })
                        ) { entrada ->
                            AlertaDetalleScreen(
                                idAlerta = entrada.arguments?.getString("id"),
                                loginViewModel = loginViewModel,
                                mainViewModel = mainViewModel,
                                onVolver = { navController.popBackStack() }
                            )
                        }
                        composable(
                            route = Screen.CameraDetail.route,
                            arguments = listOf(navArgument("id") { type = NavType.StringType })
                        ) { entrada ->
                            CamaraDetalleScreen(
                                idCamara = entrada.arguments?.getString("id"),
                                camarasViewModel = camarasViewModel,
                                mainViewModel = mainViewModel,
                                onVolver = { navController.popBackStack() }
                            )
                        }
                        composable(Screen.Profile.route) {
                            ProfileScreen(
                                loginViewModel = loginViewModel,
                                mainViewModel = mainViewModel,
                                perfilViewModel = perfilViewModel,
                                temaViewModel = temaViewModel,
                                onAbrirHistorial = { navController.navigate(Screen.History.route) }
                            )
                        }
                        composable(Screen.History.route) {
                            HistorialScreen(
                                mainViewModel = mainViewModel,
                                onVolver = { navController.popBackStack() }
                            )
                        }
                        composable(Screen.Posts.route) {
                            PostScreen(
                                viewModel = postViewModel,
                                onVolver = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}