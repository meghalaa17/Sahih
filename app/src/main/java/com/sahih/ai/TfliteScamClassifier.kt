package com.sahih.ai

import android.content.Context
import com.sahih.engine.DemoScamClassifier
import com.sahih.engine.ScamClassifier
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.tensorflow.lite.Interpreter
import java.io.FileInputStream
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel

/**
 * FR04.6: on-device TensorFlow Lite (LiteRT) scam classifier.
 *
 * Model contract (keep the training notebook in step with this):
 *  - assets/scam_classifier.tflite, under 10 MB (NFR14)
 *  - assets/scam_vocab.txt, one token per line; line index = token id.
 *    Id 0 is padding, id 1 is out-of-vocabulary.
 *  - Input: int32 [1, MAX_LEN] token ids (lower-case, split on non-letters/digits, padded with 0).
 *  - Output: float32 [1, 1] scam probability 0..1 (sigmoid).
 *
 * TODO(MEGS): train the model (e.g. Keras in Colab on labelled BM/English scam and
 *  normal messages), export to .tflite and drop both files into app/src/main/assets/.
 *  Until then [create] returns the clearly-labelled [DemoScamClassifier].
 */
class TfliteScamClassifier private constructor(
    private val interpreter: Interpreter,
    private val vocab: Map<String, Int>,
) : ScamClassifier {
    override val isDemo = false

    override suspend fun score(text: String): Float? = withContext(Dispatchers.Default) {
        if (text.isBlank()) return@withContext null
        val ids = IntArray(MAX_LEN)
        text.lowercase().split(Regex("[^\\p{L}\\p{N}]+")).filter { it.isNotEmpty() }.take(MAX_LEN)
            .forEachIndexed { i, w -> ids[i] = vocab[w] ?: 1 }
        val output = Array(1) { FloatArray(1) }
        synchronized(interpreter) { interpreter.run(arrayOf(ids), output) }
        output[0][0]
    }

    companion object {
        const val MAX_LEN = 64
        private const val MODEL = "scam_classifier.tflite"
        private const val VOCAB = "scam_vocab.txt"

        fun create(context: Context): ScamClassifier {
            val assets = context.assets.list("").orEmpty()
            if (MODEL !in assets || VOCAB !in assets) return DemoScamClassifier()
            return runCatching {
                val fd = context.assets.openFd(MODEL)
                val buffer: MappedByteBuffer = FileInputStream(fd.fileDescriptor).channel
                    .map(FileChannel.MapMode.READ_ONLY, fd.startOffset, fd.declaredLength)
                val vocab = context.assets.open(VOCAB).bufferedReader().readLines()
                    .withIndex().associate { it.value.trim() to it.index }
                TfliteScamClassifier(Interpreter(buffer), vocab) as ScamClassifier
            }.getOrElse { DemoScamClassifier() }
        }
    }
}
