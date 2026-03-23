package net.trivialapps.reallycost.app

import android.app.Activity
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import net.trivialapps.reallycost.R
import net.trivialapps.reallycost.ReallyCostApplication
import net.trivialapps.reallycost.app.nav.AppNavHost
import net.trivialapps.reallycost.core.data.AppPrefs
import net.trivialapps.reallycost.core.data.ThemeOverride
import net.trivialapps.reallycost.core.legal.LegalLinks
import net.trivialapps.reallycost.core.legal.PrivacyPolicyConsentDialog
import net.trivialapps.reallycost.core.ui.GradientBackground
import net.trivialapps.reallycost.core.ui.ReallyCostTheme

@Composable
fun ReallyCostRoot() {
    val context = LocalContext.current
    val activity = context as? Activity
    val uriHandler = LocalUriHandler.current
    val scope = rememberCoroutineScope()
    val app = context.applicationContext as ReallyCostApplication

    var showSplash by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        delay(3_000)
        showSplash = false
    }

    val prefsState by produceState<AppPrefs?>(initialValue = null, app) {
        app.prefs.prefsFlow.collect { value = it }
    }

    val systemDarkTheme = isSystemInDarkTheme()
    val currentPrefs = prefsState ?: AppPrefs()

    val darkTheme = when (currentPrefs.themeOverride) {
        ThemeOverride.DARK -> true
        ThemeOverride.LIGHT -> false
        null -> systemDarkTheme
    }

    ReallyCostTheme(darkTheme = darkTheme) {
        Surface(modifier = Modifier.fillMaxSize()) {
            if (showSplash) {
                SplashScreen()
            } else {
                GradientBackground {
                    val prefs = prefsState

                    if (prefs == null) {
                        Box(modifier = Modifier.fillMaxSize())
                    } else {
                        LaunchedEffect(prefs.policyAccepted) {
                            if (prefs.policyAccepted) {
                                app.adMob.initialize()
                                app.premium.connect()
                            }
                        }

                        if (prefs.policyAccepted) {
                            AppNavHost(
                                prefs = app.prefs,
                                adsPolicy = app.adsPolicy,
                                premium = app.premium
                            )
                        } else {
                            Box(modifier = Modifier.fillMaxSize())

                            PrivacyPolicyConsentDialog(
                                onAccept = {
                                    scope.launch {
                                        app.prefs.acceptPrivacyPolicy()
                                    }
                                },
                                onDecline = {
                                    activity?.finishAndRemoveTask()
                                },
                                onOpenOnline = {
                                    uriHandler.openUri(LegalLinks.PRIVACY_POLICY_URL)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SplashScreen() {
    val transition = rememberInfiniteTransition(label = "splash_transition")
    val scale by transition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "splash_scale"
    )

    GradientBackground {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.reallycost_logo),
                contentDescription = null,
                modifier = Modifier
                    .size(220.dp)
                    .scale(scale)
            )
        }
    }
}