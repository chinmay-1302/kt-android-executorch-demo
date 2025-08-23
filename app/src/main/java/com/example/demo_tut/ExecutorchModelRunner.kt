package com.example.demo_tut

import android.content.Context
import android.util.Log
import org.pytorch.executorch.EValue
import org.pytorch.executorch.Module
import org.pytorch.executorch.Tensor
import java.io.File
import java.io.FileOutputStream

class ExecutorchModelRunner(private val context: Context) {

    private var module: Module? = null

    private val modelFileName = "mobilenet_v2.pte"
    // private val modelFileName = "alexnet.pte"

    companion object {
        private const val TAG = "ExecutorchModelRunner"
        private const val INPUT_SIZE = 224
        private const val NUM_CLASSES = 1000
    }

    fun loadModel(): Boolean {
        return try {
            val modelFile = assetFilePath(modelFileName)
            module = Module.load(modelFile)
            Log.d(TAG, "Model loaded successfully from: $modelFile")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Error loading model: ${e.message}", e)
            false
        }
    }

    fun runInference(inputData: FloatArray): FloatArray? {
        return try {
            val module = this.module ?: run {
                Log.e(TAG, "Model not loaded")
                return null
            }

            val expectedSize = 3 * INPUT_SIZE * INPUT_SIZE
            if (inputData.size != expectedSize) {
                Log.e(TAG, "Invalid input size: ${inputData.size}, expected: $expectedSize")
                return null
            }

            // Create input tensor with shape [1, 3, 224, 224] for AlexNet
            val inputTensor = Tensor.fromBlob(
                inputData,
                longArrayOf(1, 3, INPUT_SIZE.toLong(), INPUT_SIZE.toLong())
            )

            // Wrap tensor in EValue for Executorch 0.7.0 API
            val inputEValue = EValue.from(inputTensor)

            val outputEValues = try {
                module.execute("forward", inputEValue)
            } catch (e: Throwable) {
                Log.e(TAG, "execute(\"forward\") failed: ${e.message}", e)
                logRuntimeInfo()
                try {
                    val out = module.forward(inputEValue)
                    out
                } catch (e2: Throwable) {
                    Log.e(TAG, "forward(input) failed: ${e2.message}", e2)
                    logRuntimeInfo()
                    try {
                        module.execute("run", inputEValue)
                    } catch (e3: Throwable) {
                        Log.e(TAG, "execute(\"run\") also failed: ${e3.message}", e3)
                        logRuntimeInfo()
                        return null
                    }
                }
            }

            val outputTensor = outputEValues[0].toTensor()
            val outputData = outputTensor.dataAsFloatArray

            Log.d(TAG, "Inference completed. Output size: ${outputData.size}")

            outputData
        } catch (e: Exception) {
            Log.e(TAG, "Error during inference: ${e.message}", e)
            logRuntimeInfo()
            null
        }
    }

    private fun logRuntimeInfo() {
        try {
            val abis = android.os.Build.SUPPORTED_ABIS?.joinToString()
            Log.e(TAG, "SUPPORTED_ABIS=$abis")
        } catch (_: Throwable) { /* ignore */
        }
    }

    fun getTopPrediction(output: FloatArray): Pair<Int, Float> {
        var maxIndex = 0
        var maxValue = output[0]

        for (i in output.indices) {
            if (output[i] > maxValue) {
                maxValue = output[i]
                maxIndex = i
            }
        }

        return Pair(maxIndex, maxValue)
    }

    fun createDummyInput(): FloatArray {
        val inputSize = 3 * INPUT_SIZE * INPUT_SIZE
        return FloatArray(inputSize) {
            Math.random().toFloat()
        }
    }

    private fun assetFilePath(assetName: String): String {
        val file = File(context.filesDir, assetName)

        if (file.exists() && file.length() > 0) {
            return file.absolutePath
        }

        try {
            context.assets.open(assetName).use { inputStream ->
                FileOutputStream(file).use { outputStream ->
                    val buffer = ByteArray(4 * 1024)
                    var read: Int
                    while (inputStream.read(buffer).also { read = it } != -1) {
                        outputStream.write(buffer, 0, read)
                    }
                    outputStream.flush()
                }
            }
            Log.d(TAG, "Asset file copied to: ${file.absolutePath}")
        } catch (e: Exception) {
            Log.e(TAG, "Error copying asset file: ${e.message}", e)
            throw e
        }

        return file.absolutePath
    }

    fun cleanup() {
        try {
            module?.destroy()
            module = null
            Log.d(TAG, "Model resources cleaned up")
        } catch (e: Exception) {
            Log.e(TAG, "Error during cleanup: ${e.message}", e)
        }
    }
}
