package com.example.demo_tut

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.demo_tut.ui.theme.DemotutTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {

    companion object {
        private const val TAG = "MainActivity"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DemotutTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    ExecutorchDemoScreen(
                        context = this@MainActivity,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun ExecutorchDemoScreen(
    context: ComponentActivity,
    modifier: Modifier = Modifier
) {
    var isModelLoaded by remember { mutableStateOf(false) }
    var isInferenceRunning by remember { mutableStateOf(false) }
    var inferenceResult by remember { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var modelRunner by remember { mutableStateOf<ExecutorchModelRunner?>(null) }

    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        modelRunner = ExecutorchModelRunner(context)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Executorch AlexNet/MobileNet Demo",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Proof-of-concept for running AlexNet/MobileNet with Executorch",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                )
            }
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = if (isModelLoaded)
                    MaterialTheme.colorScheme.tertiaryContainer
                else
                    MaterialTheme.colorScheme.errorContainer
            )
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Model Status: ",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = if (isModelLoaded) "Loaded ✓" else "Not Loaded ✗",
                    style = MaterialTheme.typography.titleMedium,
                    color = if (isModelLoaded)
                        MaterialTheme.colorScheme.onTertiaryContainer
                    else
                        MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }
        Button(
            onClick = {
                coroutineScope.launch {
                    try {
                        withContext(Dispatchers.IO) {
                            val success = modelRunner?.loadModel() ?: false
                            withContext(Dispatchers.Main) {
                                isModelLoaded = success
                                if (!success) {
                                    errorMessage = "Failed to load model"
                                } else {
                                    errorMessage = null
                                }
                            }
                        }
                    } catch (e: Exception) {
                        Log.e("MainActivity", "Error loading model: ${e.message}", e)
                        errorMessage = "Error loading model: ${e.message}"
                    }
                }
            },
            enabled = !isModelLoaded && !isInferenceRunning,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Load Model")
        }
        Button(
            onClick = {
                coroutineScope.launch {
                    isInferenceRunning = true
                    try {
                        withContext(Dispatchers.IO) {
                            val inputData = modelRunner?.createDummyInput()
                            val output = inputData?.let { modelRunner?.runInference(it) }

                            withContext(Dispatchers.Main) {
                                if (output != null) {
                                    val (topClass, confidence) = modelRunner?.getTopPrediction(
                                        output
                                    ) ?: Pair(0, 0f)
                                    inferenceResult =
                                        "Top prediction: Class $topClass\nConfidence: ${
                                            String.format(
                                                "%.4f",
                                                confidence
                                            )
                                        }\nOutput size: ${output.size}"
                                    errorMessage = null
                                } else {
                                    errorMessage = "Inference failed"
                                }
                            }
                        }
                    } catch (e: Exception) {
                        Log.e("MainActivity", "Error during inference: ${e.message}", e)
                        errorMessage = "Inference error: ${e.message}"
                    } finally {
                        isInferenceRunning = false
                    }
                }
            },
            enabled = isModelLoaded && !isInferenceRunning,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (isInferenceRunning) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(if (isInferenceRunning) "Running..." else "Run Inference")
        }
        inferenceResult?.let { result ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Inference Results",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = result,
                        style = MaterialTheme.typography.bodyMedium,
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                    )
                }
            }
        }
        errorMessage?.let { error ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Error",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = error,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Instructions",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "1. Tap 'Load Model' to load the model from assets\n" +
                            "2. Once loaded, tap 'Run Inference' to run a test with dummy data\n" +
                            "3. View the results below",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }
        }
    }
    DisposableEffect(Unit) {
        onDispose {
            modelRunner?.cleanup()
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ExecutorchDemoScreenPreview() {
    DemotutTheme {
        Column {
            Text("Executorch AlexNet Demo Preview")
        }
    }
}