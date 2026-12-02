package net.aucutt.icarus

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import net.aucutt.icarus.data.AIViewModel
import net.aucutt.icarus.ui.theme.IcarusTheme
import net.aucutt.icarus.ui.theme.UiState
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            IcarusTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Dialog(modifier = Modifier
                        .padding(innerPadding)
                        .padding(all = 16.dp,))
                }
            }
        }
    }
}

@Composable
fun Dialog(
    modifier: Modifier = Modifier,
    viewModel: AIViewModel = viewModel(),

    ) {
    var prompt by remember { mutableStateOf("") }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spokenText = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
            if (!spokenText.isNullOrBlank()) {
                prompt = spokenText
            }
        }
    }

    Column(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        TextField(
            value = prompt,
            onValueChange = { prompt = it },
            label = { Text("Ask ChatGPT : ${viewModel.getModel()}" ) },
            modifier = Modifier.fillMaxWidth(),
            trailingIcon = {
                // Mic button inside TextField
                Button(onClick = {
                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                    }
                    speechLauncher.launch(intent)
                }) {
                    Text("Mic")
                }
            }
        )

        Button(
            onClick = { viewModel.sendPrompt(prompt) },
            enabled = uiState !is UiState.Loading && prompt.isNotBlank(),
            modifier = Modifier.align(Alignment.End)
        ) {
            Text(if (uiState is UiState.Loading) "Sending..." else "Submit")
        }

        when (val state = uiState) {
            is UiState.Loading -> CircularProgressIndicator()
            is UiState.Success -> Text(text = state.response)
            is UiState.Error -> Text(text = "Error: ${state.message}", color = MaterialTheme.colorScheme.error)
            UiState.Idle -> Unit
        }
    }

}


@Preview
@Composable
fun DialogPreview() {
    IcarusTheme {
        Text("Dialog Preview")
    }
}