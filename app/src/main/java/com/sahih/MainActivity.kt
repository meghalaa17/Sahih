package com.sahih

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.sahih.callshield.CallWarningNotifier
import com.sahih.engine.RiskLevel
import com.sahih.i18n.LocalLang
import com.sahih.ui.components.SahihBottomBar
import com.sahih.ui.screens.AlertsScreen
import com.sahih.ui.screens.AskFamilyScreen
import com.sahih.ui.screens.CallWarningScreen
import com.sahih.ui.screens.CallingScreen
import com.sahih.ui.screens.CheckScreen
import com.sahih.ui.screens.FamilyScreen
import com.sahih.ui.screens.HelperSetupScreen
import com.sahih.ui.screens.HomeScreen
import com.sahih.ui.screens.LearnScreen
import com.sahih.ui.screens.LessonScreen
import com.sahih.ui.screens.OnboardingScreen
import com.sahih.ui.screens.QuizScreen
import com.sahih.ui.screens.ResultScreen
import com.sahih.ui.screens.ScammedScreen
import com.sahih.ui.screens.StopThinkScreen
import com.sahih.ui.theme.SahihTheme

/** Something that arrived from outside the app: a share or a Call Shield warning. */
sealed class Incoming {
    data class SharedText(val text: String) : Incoming()
    data class SharedImage(val uri: Uri) : Incoming()
    data class CallWarning(val number: String) : Incoming()
}

class MainActivity : ComponentActivity() {
    private val vm: AppViewModel by viewModels()
    private val incoming = mutableStateOf<Incoming?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handle(intent)
        setContent {
            val settings = vm.settings
            CompositionLocalProvider(LocalLang provides settings.lang) {
                SahihTheme(textScale = settings.textSize.scale) {
                    Surface(Modifier.fillMaxSize()) {
                        SahihApp(vm, incoming.value) { incoming.value = null }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handle(intent)
    }

    private fun handle(intent: Intent?) {
        if (intent == null) return
        intent.getStringExtra(CallWarningNotifier.EXTRA_WARNING_NUMBER)?.let {
            incoming.value = Incoming.CallWarning(it); return
        }
        if (intent.action != Intent.ACTION_SEND) return
        val type = intent.type.orEmpty()
        if (type.startsWith("text/")) {
            intent.getStringExtra(Intent.EXTRA_TEXT)?.let { incoming.value = Incoming.SharedText(it) }
        } else if (type.startsWith("image/")) {
            val uri: Uri? = if (Build.VERSION.SDK_INT >= 33) intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
            else @Suppress("DEPRECATION") intent.getParcelableExtra(Intent.EXTRA_STREAM)
            uri?.let { incoming.value = Incoming.SharedImage(it) }
        }
    }
}

private val tabRoutes = setOf("home", "learn", "family")

@Composable
fun SahihApp(vm: AppViewModel, incoming: Incoming?, onConsumed: () -> Unit) {
    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val route = backStack?.destination?.route

    LaunchedEffect(Unit) { vm.refreshAlerts() }

    // FR04.1 share sheet and FR03.4 call warning
    LaunchedEffect(incoming) {
        when (incoming) {
            is Incoming.SharedText -> {
                vm.newCheck(); vm.input = incoming.text
                nav.navigate("check") { launchSingleTop = true }
                vm.runCheck { r -> afterCheck(nav, r.level) }
            }
            is Incoming.SharedImage -> {
                vm.newCheck(); vm.readPhoto(incoming.uri) // the senior confirms the OCR text first (FR04.2)
                nav.navigate("check") { launchSingleTop = true }
            }
            is Incoming.CallWarning -> nav.navigate("callwarning/${Uri.encode(incoming.number)}") { launchSingleTop = true }
            null -> return@LaunchedEffect
        }
        onConsumed()
    }

    val start = if (vm.settings.onboarded) "home" else "onboarding"
    val home: () -> Unit = { nav.navigate("home") { popUpTo("home") { inclusive = true }; launchSingleTop = true } }
    val setup: () -> Unit = { nav.navigate("setup") }

    Scaffold(bottomBar = {
        if (route in tabRoutes) SahihBottomBar(route) { r ->
            nav.navigate(r) { popUpTo("home") { saveState = true }; launchSingleTop = true; restoreState = true }
        }
    }) { padding ->
        NavHost(nav, start, Modifier.padding(padding)) {
            composable("onboarding") {
                val finish: (String) -> Unit = { next ->
                    vm.update { it.copy(onboarded = true) }
                    nav.navigate("home") { popUpTo("onboarding") { inclusive = true } }
                    if (next == "setup") nav.navigate("setup")
                }
                OnboardingScreen(vm, onSetup = { finish("setup") }, onSkip = { finish("home") })
            }
            composable("home") { HomeScreen(vm) { nav.navigate(it) } }
            composable("learn") { LearnScreen(vm, onLesson = { nav.navigate("lesson/$it") }, onAlerts = { nav.navigate("alerts") }) }
            composable("family") { FamilyScreen(vm, onSetup = setup) }

            composable("check") { CheckScreen(vm, onBack = { nav.popBackStack() }, onResult = { afterCheck(nav, vm.result?.level) }) }
            composable("result") {
                ResultScreen(
                    vm, onBack = home,
                    onAskFamily = { nav.navigate("askfamily") },
                    onStopThink = { nav.navigate("stop") },
                    onCheckAnother = { vm.newCheck(); nav.navigate("check") { popUpTo("home") } },
                )
            }
            composable("askfamily") { AskFamilyScreen(vm, onBack = { nav.popBackStack() }, onSetup = setup) }
            composable("stop") { StopThinkScreen(vm, onHome = home, onNoContact = setup) }

            composable("calling") {
                CallingScreen(
                    vm, onBack = { nav.popBackStack() }, onStopThink = { nav.navigate("stop") },
                    onDemoWarning = { nav.navigate("callwarning/${Uri.encode("+60123334444")}") }, onNoContact = setup,
                )
            }
            composable("callwarning/{number}", arguments = listOf(navArgument("number") { type = NavType.StringType })) { e ->
                CallWarningScreen(
                    vm, number = e.arguments?.getString("number").orEmpty(),
                    onStopThink = { nav.navigate("stop") }, onClose = home, onNoContact = setup,
                )
            }

            composable("scammed") { ScammedScreen(vm, onExit = home, onSetup = setup) }
            composable("alerts") { AlertsScreen(vm, onBack = { nav.popBackStack() }) }
            composable("lesson/{id}") { e ->
                val id = e.arguments?.getString("id").orEmpty()
                LessonScreen(vm, id, onBack = { nav.popBackStack() }, onQuiz = { nav.navigate("quiz/$id") })
            }
            composable("quiz/{id}") { e ->
                QuizScreen(vm, e.arguments?.getString("id").orEmpty(), onDone = { nav.navigate("learn") { popUpTo("learn") { inclusive = true } } })
            }
            composable("setup") { HelperSetupScreen(vm, onDone = { nav.popBackStack() }) }
        }
    }
}

/** FR04.13: a High result opens Stop and Think on top of the result (system Back returns to it). */
private fun afterCheck(nav: NavHostController, level: RiskLevel?) {
    nav.navigate("result") { popUpTo("check") { inclusive = true } }
    if (level == RiskLevel.HIGH) nav.navigate("stop")
}
