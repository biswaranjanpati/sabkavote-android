package com.sabkavote.app

import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import androidx.lifecycle.lifecycleScope
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.sabkavote.app.ui.SabkaVoteApp
import com.sabkavote.app.ui.SabkaVoteViewModel
import com.sabkavote.app.ui.theme.SabkaVoteTheme
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class MainActivity : ComponentActivity() {
    private val viewModel: SabkaVoteViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )

        setContent {
            SabkaVoteTheme(darkTheme = true) {
                SabkaVoteApp(
                    viewModel = viewModel,
                    onSignInClick = { startGoogleSignIn() },
                    onSharePage = { pageId, title -> sharePage(pageId, title) },
                    onOpenUrl = { url -> openExternalUrl(url) },
                )
            }
        }
    }

    private fun startGoogleSignIn() {
        val webClientId = BuildConfig.WEB_CLIENT_ID
        if (webClientId.isBlank()) {
            viewModel.showMessage("Google Sign-In config missing.")
            return
        }
        val credentialManager = CredentialManager.create(this)
        val googleIdOption = GetGoogleIdOption.Builder()
            .setServerClientId(webClientId)
            .setFilterByAuthorizedAccounts(false)
            .build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        lifecycleScope.launch {
            try {
                val result = credentialManager.getCredential(this@MainActivity, request)
                val googleCred = GoogleIdTokenCredential.createFrom(result.credential.data)
                val firebaseCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)
                FirebaseAuth.getInstance().signInWithCredential(firebaseCred).await()
                viewModel.showMessage("Signed in! Vote karo — aapka apna page auto-ban jayega.")
            } catch (e: GetCredentialException) {
                viewModel.showMessage("Sign-In cancel ya fail hua.")
            } catch (_: Exception) {
                viewModel.showMessage("Sign-In error. Dobara try karo.")
            }
        }
    }

    private fun openExternalUrl(url: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            startActivity(intent)
        } catch (_: Exception) {
            viewModel.showMessage("Browser open nahi ho paya.")
        }
    }

    private fun sharePage(pageId: String, title: String) {
        val url = viewModel.repository.shareUrlFor(pageId)
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(
                Intent.EXTRA_TEXT,
                "SabkaVote pe \"$title\" ki pehchaan dekho aur Pasand/Na Pasand vote do! Vote dalte hi aapka apna page auto-ban jayega: $url"
            )
        }
        startActivity(Intent.createChooser(sendIntent, "Share Pehchaan Card"))
    }
}
