package net.trivialapps.reallycost

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import net.trivialapps.reallycost.app.ReallyCostRoot
import net.trivialapps.reallycost.core.locale.AppLocaleManager

class MainActivity : ComponentActivity() {
    override fun attachBaseContext(newBase: Context) {
        val language = AppLocaleManager.readStoredLanguage(newBase)
        super.attachBaseContext(AppLocaleManager.wrapContext(newBase, language))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ReallyCostRoot() }
    }
}
