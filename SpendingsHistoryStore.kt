package net.trivialapps.reallycost.app.nav

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import net.trivialapps.reallycost.core.ads.AdsPolicy
import net.trivialapps.reallycost.core.data.AppPrefsRepository
import net.trivialapps.reallycost.core.premium.PremiumManager
import net.trivialapps.reallycost.feature.credit.CreditScreen
import net.trivialapps.reallycost.feature.home.HomeScreen
import net.trivialapps.reallycost.feature.net.NetScreen
import net.trivialapps.reallycost.feature.savings.SavingsScreen
import net.trivialapps.reallycost.feature.settings.SettingsScreen
import net.trivialapps.reallycost.feature.spendings.SpendingsScreen

object Routes {
    const val Home = "home"
    const val Credit = "credit"
    const val Savings = "savings"
    const val Spendings = "spendings"
    const val Net = "net"
    const val Settings = "settings"
}

@Composable
fun AppNavHost(
    prefs: AppPrefsRepository,
    adsPolicy: AdsPolicy,
    premium: PremiumManager
) {
    val nav = rememberNavController()

    NavHost(
        navController = nav,
        startDestination = Routes.Home
    ) {
        composable(Routes.Home) {
            HomeScreen(
                prefs = prefs,
                onGoCredit = { nav.navigate(Routes.Credit) },
                onGoSavings = { nav.navigate(Routes.Savings) },
                onGoSpendings = { nav.navigate(Routes.Spendings) },
                onGoNet = { nav.navigate(Routes.Net) },
                onGoSettings = { nav.navigate(Routes.Settings) }
            )
        }

        composable(Routes.Credit) {
            CreditScreen(
                prefs = prefs,
                adsPolicy = adsPolicy,
                onBack = { nav.popBackStack() },
                onOpenPremium = { nav.navigate(Routes.Settings) }
            )
        }

        composable(Routes.Savings) {
            SavingsScreen(
                prefs = prefs,
                adsPolicy = adsPolicy,
                onBack = { nav.popBackStack() },
                onOpenPremium = { nav.navigate(Routes.Settings) }
            )
        }

        composable(Routes.Spendings) {
            SpendingsScreen(
                prefs = prefs,
                adsPolicy = adsPolicy,
                onBack = { nav.popBackStack() },
                onOpenPremium = { nav.navigate(Routes.Settings) }
            )
        }

        composable(Routes.Net) {
            NetScreen(
                prefs = prefs,
                adsPolicy = adsPolicy,
                onBack = { nav.popBackStack() },
                onOpenPremium = { nav.navigate(Routes.Settings) }
            )
        }

        composable(Routes.Settings) {
            SettingsScreen(prefs, premium, onBack = { nav.popBackStack() })
        }
    }
}