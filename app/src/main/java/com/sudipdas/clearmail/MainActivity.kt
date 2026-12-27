package com.sudipdas.clearmail

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import com.google.android.gms.auth.GoogleAuthUtil
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.Scope
import com.sudipdas.clearmail.core.icons.ClearMailIcons
import com.sudipdas.clearmail.core.theme.ClearMailTheme
import com.sudipdas.clearmail.core.theme.ObsidianColors
import com.sudipdas.clearmail.ui.components.ClearMailBottomNav
import com.sudipdas.clearmail.ui.components.NavTabItem
import com.sudipdas.clearmail.ui.screens.CampaignScreen
import com.sudipdas.clearmail.ui.screens.CleanScreen
import com.sudipdas.clearmail.ui.screens.HomeScreen
import com.sudipdas.clearmail.ui.screens.PoliciesScreen
import com.sudipdas.clearmail.ui.screens.RulesScreen
import com.sudipdas.clearmail.ui.screens.SettingsScreen
import com.sudipdas.clearmail.ui.viewmodel.ClearMailViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val vm: ClearMailViewModel by viewModels()

    private val gmailScope = "https://www.googleapis.com/auth/gmail.modify https://www.googleapis.com/auth/gmail.send"

    private val signInLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = task.result
            val email = account.email ?: return@registerForActivityResult
            val rawAccount = account.account ?: return@registerForActivityResult
            lifecycleScope.launch(Dispatchers.IO) {
                try {
                    val token = GoogleAuthUtil.getToken(
                        this@MainActivity,
                        rawAccount,
                        "oauth2:$gmailScope"
                    )
                    vm.updateSettings { it.copy(connectedEmail = email, oauthAccessToken = token) }
                    launch(Dispatchers.Main) {
                        vm.showToast("Connected: $email")
                        vm.triggerScan()
                    }
                } catch (e: Exception) {
                    launch(Dispatchers.Main) {
                        vm.showToast("Token pending: verify Google Cloud OAuth setup")
                    }
                }
            }
        } catch (_: Exception) {
            vm.showToast("Google Sign-In cancelled or needs OAuth Client ID")
        }
    }

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        if (results.values.any { it }) {
            vm.triggerScan()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Request notification permission on Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionLauncher.launch(arrayOf(Manifest.permission.POST_NOTIFICATIONS))
        }

        val initialTab = intent?.getStringExtra("open_tab") ?: "home"

        setContent {
            ClearMailTheme {
                val settings by vm.settings.collectAsState()
                var currentRoute by remember { mutableStateOf(initialTab) }
                var showPolicies by remember { mutableStateOf(false) }

                val tabs = listOf(
                    NavTabItem("home", "Home", ClearMailIcons.Home),
                    NavTabItem("clean", "Clean", ClearMailIcons.Clean),
                    NavTabItem("campaign", "Bulk", ClearMailIcons.Send),
                    NavTabItem("rules", "Rules", ClearMailIcons.Shield),
                    NavTabItem(
                        "settings",
                        "Settings",
                        ClearMailIcons.Settings,
                        showBadgeDot = settings.updateBadgeVisible
                    )
                )

                if (showPolicies) {
                    PoliciesScreen(onBack = { showPolicies = false })
                } else {
                    Scaffold(
                        containerColor = ObsidianColors.Background,
                        bottomBar = {
                            ClearMailBottomNav(
                                items = tabs,
                                currentRoute = currentRoute,
                                onSelect = { currentRoute = it }
                            )
                        }
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            when (currentRoute) {
                                "home" -> HomeScreen(vm = vm, onNavigate = { currentRoute = it })
                                "clean" -> CleanScreen(vm = vm)
                                "campaign" -> CampaignScreen(vm = vm)
                                "rules" -> RulesScreen(vm = vm)
                                "settings" -> SettingsScreen(
                                    vm = vm,
                                    onRequestGoogleSignIn = { launchGoogleSignIn() },
                                    onRequestSmsPermission = { requestSmsPermissions() },
                                    onOpenPolicies = { showPolicies = true }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    private fun launchGoogleSignIn() {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            .requestScopes(
                Scope("https://www.googleapis.com/auth/gmail.modify"),
                Scope("https://www.googleapis.com/auth/gmail.send")
            )
            .build()
        val client = GoogleSignIn.getClient(this, gso)
        signInLauncher.launch(client.signInIntent)
    }

    private fun requestSmsPermissions() {
        permissionLauncher.launch(
            arrayOf(
                Manifest.permission.READ_SMS,
                Manifest.permission.RECEIVE_SMS
            )
        )
    }
}
