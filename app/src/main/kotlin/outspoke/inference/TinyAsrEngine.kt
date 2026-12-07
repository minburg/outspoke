package dev.brgr.outspoke.inference

import android.os.Build
import android.os.Process
import dev.brgr.outspoke.audio.AudioChunk
import dev.brgr.outspoke.settings.model.TinyAsrPack
import dev.brgr.outspoke.settings.model.TINY_ASR_VAD_FILE
import org.json.JSONArray
import java.io.File
import java.util.zip.GZIPInputStream

/** Uses TinyASR's full-context decoder on Outspoke's rolling 16 kHz PCM window. */
internal class TinyAsrEngine(private val pack: TinyAsrPack) : SpeechEngine {
    @Volatile
    private var models = 0L

    @Volatile
    private var language = pack.defaultLanguage

    @Volatile
    private var detectedLanguage = pack.defaultLanguage

    override val isLoaded: Boolean get() = models != 0L

    override val currentLanguage: String
        get() = language.takeUnless { it == "auto" } ?: detectedLanguage

    override val lastTranscriptionLanguage: String get() = currentLanguage

    override val usesScriptHallucinationFilter = false

    override fun setLanguage(tag: String) {
        language = pack.languageOrDefault(tag)
    }

    @Synchronized
    override fun load(modelDir: File) {
        check(!isLoaded) { "TinyASR is already loaded" }
        check(isSupportedDevice()) { "TinyASR requires an ARM64 Android app" }
        val model = readCompressed(File(modelDir, pack.modelFilename))
        val vad = readCompressed(File(modelDir, TINY_ASR_VAD_FILE))
        models = try {
            TinyAsrNative.load(model, vad)
        } catch (error: LinkageError) {
            throw IllegalStateException("The TinyASR ARM64 library could not be loaded", error)
        }
        check(isLoaded) { "TinyASR did not load the model" }
    }

    @Synchronized
    override fun transcribe(chunk: AudioChunk): TranscriptResult {
        if (!isLoaded) return TranscriptResult.Failure(IllegalStateException("TinyASR is not loaded"))
        if (chunk.sampleRate != 16_000) {
            return TranscriptResult.Failure(IllegalArgumentException("TinyASR needs 16 kHz audio"))
        }
        if (chunk.samples.isEmpty()) return TranscriptResult.Partial("")
        return try {
            val pcm = FloatArray(chunk.samples.size) { chunk.samples[it] / 32768f }
            val file = TinyAsrNative.openFile(models, pcm, language.takeUnless { it == "auto" })
            check(file != 0L) { "TinyASR did not open the audio window" }
            try {
                val text = buildString {
                    while (true) {
                        val bytes = TinyAsrNative.next(file) ?: break
                        val words = JSONArray(bytes.toString(Charsets.UTF_8))
                        for (index in 0 until words.length()) {
                            val word = words.getJSONObject(index)
                            if (isNotEmpty() && !word.optBoolean("join")) append(' ')
                            append(word.getString("text"))
                        }
                    }
                }
                if (text.isNotBlank()) {
                    detectedLanguage = pack.languageOrDefault(TinyAsrNative.language(file))
                }
                TranscriptResult.Partial(text)
            } finally {
                TinyAsrNative.closeFile(file)
            }
        } catch (error: Exception) {
            TranscriptResult.Failure(error)
        }
    }

    @Synchronized
    override fun close() {
        if (models != 0L) {
            TinyAsrNative.free(models)
            models = 0L
        }
    }

    private fun readCompressed(file: File): ByteArray =
        file.inputStream().buffered().use { input ->
            GZIPInputStream(input).use { it.readBytes() }
        }

    companion object {
        fun isSupportedDevice(): Boolean =
            Process.is64Bit() && Build.SUPPORTED_64_BIT_ABIS.firstOrNull() == "arm64-v8a"
    }
}

internal object TinyAsrNative {
    init {
        System.loadLibrary("outspoke_tinyasr")
    }

    external fun load(model: ByteArray, vad: ByteArray): Long
    external fun free(models: Long)
    external fun openFile(models: Long, pcm: FloatArray, language: String?): Long
    external fun next(file: Long): ByteArray?
    external fun language(file: Long): String?
    external fun closeFile(file: Long)
}
