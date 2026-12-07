package dev.brgr.outspoke.settings.model

import dev.brgr.outspoke.settings.model.ModelId.Companion.DEFAULT


/**
 * Type-safe identifier for every supported on-device speech recognition model.
 *
 * [storageDirName] is the name of the sub-directory under `<filesDir>/models/` where all
 * files for that model are stored. Changing it will break existing installs - treat as stable.
 */
enum class ModelId(val storageDirName: String) {
    PARAKEET_V3("parakeet-v3"),
    PARAKEET_ULTRA("parakeet-ultra"),
    ORUKEET("orukeet"),
    VOXTRAL_MINI("voxtral-mini-4b"),
    WHISPER_SMALL("whisper-small-int8"),
    TINY_ASR_ARABIC("tinyasr-arabic"),
    TINY_ASR_EN_RU_UK("tinyasr-en-ru-uk"),
    TINY_ASR_EN_ES_IT_PT("tinyasr-en-es-it-pt"),
    TINY_ASR_UZBEK("tinyasr-uzbek"),
    TINY_ASR_EN_FA("tinyasr-en-fa"),
    TINY_ASR_EN_KM("tinyasr-en-km"),
    TINY_ASR_ID_MS("tinyasr-id-ms"),
    TINY_ASR_FR_DE("tinyasr-fr-de"),
    TINY_ASR_CHINESE("tinyasr-chinese"),
    TINY_ASR_TR_AZ("tinyasr-tr-az"),
    TINY_ASR_HI_MR_UR("tinyasr-hi-mr-ur"),
    TINY_ASR_PL_CS_SK("tinyasr-pl-cs-sk"),
    TINY_ASR_BG_SR_HR_BS_SL_MK("tinyasr-bg-sr-hr-bs-sl-mk"),
    TINY_ASR_KOREAN("tinyasr-korean"),
    TINY_ASR_VIETNAMESE("tinyasr-vietnamese"),
    ;

    companion object {
        /** The model used when no preference has been saved yet. */
        val DEFAULT: ModelId = PARAKEET_ULTRA

        /** Returns the [ModelId] whose [storageDirName] matches [name], or [DEFAULT] if none found. */
        fun fromName(name: String): ModelId =
            entries.firstOrNull { it.name == name } ?: DEFAULT
    }
}

