package dev.brgr.outspoke.settings.model

import java.util.Locale

private const val TINY_ASR_MODEL_BASE =
    "https://raw.githubusercontent.com/dkaraush/tinyasr/e4faba513ab85def7327b09df39feb0edb06e3d6/models"

internal const val TINY_ASR_VAD_FILE = "silero_vad.onnx.gz"

/** Recognition packs and language tags read from the pinned upstream model files. */
internal enum class TinyAsrPack(
    val id: ModelId,
    filenameStem: String,
    private val languages: String,
    private val sizeMb: Int,
    private val sha256: String,
    val languageTags: List<String>,
) {
    ARABIC(
        ModelId.TINY_ASR_ARABIC, "ar", "Arabic", 33,
        "5fe1ead077de58c3ad899b9ca8f25bf64797872ca8f8a380d41a8ed927e8cbb4",
        listOf("ar", "ar-EG", "ar-Levantine", "ar-Gulf", "ar-IQ", "ar-MA", "ar-DZ", "ar-TN", "ar-LY", "ar-SD", "ar-YE", "ar-MR"),
    ),
    EN_RU_UK(
        ModelId.TINY_ASR_EN_RU_UK, "en-ru-uk", "English, Russian, Ukrainian", 35,
        "5215d4e6c90b9c119f1267862d83833ba5b6ea9c28c5df4ebefe4265e26f2f53",
        listOf("en", "ru", "uk"),
    ),
    EN_ES_IT_PT(
        ModelId.TINY_ASR_EN_ES_IT_PT, "en-es-it-pt", "English, Spanish, Italian, Portuguese", 34,
        "7f2dcfcf16abd076769291aff538afa48ae08697c1ec69b90c7b9896f28b2e20",
        listOf("en", "es", "it", "pt"),
    ),
    UZBEK(
        ModelId.TINY_ASR_UZBEK, "uz", "Uzbek, English", 36,
        "525696fb30a35ca5adb5615faec55553f451b9c2aa5401b33fa15bec2ae833b6",
        listOf("uz-Latn", "uz-Cyrl", "uz-Latin-Russian", "en"),
    ),
    EN_FA(
        ModelId.TINY_ASR_EN_FA, "en-fa", "English, Persian", 32,
        "026ec5da9f9eede7619f2c18e1fe2766a389dd6368f998572d2edc7cb9e36411",
        listOf("en", "fa"),
    ),
    EN_KM(
        ModelId.TINY_ASR_EN_KM, "en-km", "English, Khmer", 32,
        "3c967ecf85208ef859f8610084df306b844f01a82f072aeda1413f960774d590",
        listOf("en", "km"),
    ),
    ID_MS(
        ModelId.TINY_ASR_ID_MS, "id-ms", "Indonesian, Malay", 33,
        "6182c427226c7ac59e92690fb86cde8414eba8ecb41af1d048bfb19d0e552756",
        listOf("id", "ms"),
    ),
    FR_DE(
        ModelId.TINY_ASR_FR_DE, "fr-de", "French, German", 34,
        "bad824503ae2250abab9004e36e863746e540209e01200a2294314e185a6b226",
        listOf("fr", "de"),
    ),
    CHINESE(
        ModelId.TINY_ASR_CHINESE, "zh", "Chinese", 39,
        "5c381dab6ed388ac485c957835e3fe0d67edaebf00c98163b0666dabab478eea",
        listOf("zh-Hans", "zh-Hant"),
    ),
    TR_AZ(
        ModelId.TINY_ASR_TR_AZ, "tr-az", "Turkish, Azerbaijani", 33,
        "84120b4649fa4d0d44888ef149d03cac9e4cdfd895d3dd17739f07cc63c85f67",
        listOf("tr", "az"),
    ),
    HI_MR_UR(
        ModelId.TINY_ASR_HI_MR_UR, "hi-mr-ur", "Hindi, Marathi, Urdu", 34,
        "5f537351717b1770462a9d5b5c073e02a8f861b7610afcf517f7b7127cff3840",
        listOf("hi", "hi-Deva", "mr", "mr-Deva", "ur"),
    ),
    PL_CS_SK(
        ModelId.TINY_ASR_PL_CS_SK, "pl-cs-sk", "Polish, Czech, Slovak", 34,
        "571550b959e5214de3d8426db75cf108eda63bb532795200c32f0838fbb91849",
        listOf("pl", "cs", "sk"),
    ),
    BG_SR_HR_BS_SL_MK(
        ModelId.TINY_ASR_BG_SR_HR_BS_SL_MK, "bg-sr-hr-bs-sl-mk", "Bulgarian, Serbian, Croatian, Bosnian, Slovenian, Macedonian", 39,
        "633afa5ce0d5f8395bf340c40d74135e8c688e9039d7a29b2f3793ceb1fe55a9",
        listOf("bg", "sr", "sr_latn", "hr", "bs", "sl", "mk"),
    ),
    KOREAN(
        ModelId.TINY_ASR_KOREAN, "ko", "Korean", 40,
        "b2db5d24bef6277c480018d6b0465c095372a28b69bb0f099cd4ad121a09f31b",
        listOf("ko"),
    ),
    VIETNAMESE(
        ModelId.TINY_ASR_VIETNAMESE, "vi", "Vietnamese", 39,
        "83bb1d6f6e841e892313873f87fdf486a97cb097d1d09080ecc2bf186fce0a8f",
        listOf("vi"),
    );

    val modelFilename = "$filenameStem.tzf.gz"
    val defaultLanguage: String get() = languageTags.first()

    fun languageOrDefault(tag: String?): String =
        languageTags.firstOrNull { it.equals(tag, ignoreCase = true) }
            ?: if (tag == "auto" && languageTags.size > 1) tag else defaultLanguage

    fun modelInfo() = ModelInfo(
        id = id,
        displayName = "TinyASR · $languages",
        description = "Offline dictation after a one-time GitHub download.",
        approximateSizeMb = sizeMb,
        source = DownloadSource.Files(
            baseUrl = TINY_ASR_MODEL_BASE,
            files = listOf(
                RemoteFile(modelFilename, 0.94f, sha256),
                RemoteFile(
                    TINY_ASR_VAD_FILE,
                    0.06f,
                    "4f4fd094f7d05a852d037c5c190c91fd2c0b87047f4f788da63ad7322e7fbc13",
                ),
            ),
        ),
        requiredFiles = listOf(modelFilename, TINY_ASR_VAD_FILE),
    )

    companion object {
        private val byId = entries.associateBy { it.id }

        fun forModel(id: ModelId): TinyAsrPack? = byId[id]

        fun languageName(tag: String): String = when (tag) {
            "ar-Levantine" -> "Arabic (Levantine)"
            "ar-Gulf" -> "Arabic (Gulf)"
            "uz-Latin-Russian" -> "Uzbek (Latin and Russian)"
            else -> Locale.forLanguageTag(if (tag == "sr_latn") "sr-Latn" else tag).displayName
        }
    }
}
