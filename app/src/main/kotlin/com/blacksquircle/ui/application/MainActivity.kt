/*
 * Copyright Squircle CE contributors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.blacksquircle.ui.application

import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.ViewModelProvider
import com.blacksquircle.ui.internal.AppComponent
import com.blacksquircle.ui.navigation.api.Navigator
import com.blacksquircle.ui.navigation.api.provider.EntryProvider
import javax.inject.Inject

internal class MainActivity : ComponentActivity() {

    @Inject
    lateinit var navigator: Navigator

    @Inject
    lateinit var entryProviders: Set<@JvmSuppressWildcards EntryProvider>

    private val viewModel: MainViewModel by lazy {
        val factory = MainViewModel.Factory().also(AppComponent.buildOrGet(this)::inject)
        ViewModelProvider(this, factory)[MainViewModel::class.java]
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        /** Swap straight to the identical in-app loading screen, no fade */
        installSplashScreen().setOnExitAnimationListener { it.remove() }
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            /** The app paints its own navigation bar background */
            window.isNavigationBarContrastEnforced = false
        }
        AppComponent.buildOrGet(this).inject(this)
        /** A restored app already handled the intent that first launched it */
        if (savedInstanceState == null) {
            viewModel.onNewIntent(intent)
        }
        setContent {
            MainScreen(
                savedInstanceState = savedInstanceState,
                navigator = navigator,
                entryProviders = entryProviders,
                viewModel = viewModel,
            )
        }
    }

    /** Handled here, not in the UI, so it isn't missed while the app restores after being closed in the background */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        this.intent = intent
        viewModel.onNewIntent(intent)
    }
}