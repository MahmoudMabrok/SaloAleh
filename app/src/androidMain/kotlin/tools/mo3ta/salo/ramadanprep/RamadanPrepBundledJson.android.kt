package tools.mo3ta.salo.ramadanprep

import org.jetbrains.compose.resources.ExperimentalResourceApi
import tools.mo3ta.salo.generated.resources.Res

@OptIn(ExperimentalResourceApi::class)
actual suspend fun readRamadanPrepBundledJson(): String =
    Res.readBytes("files/ramadan_prep_videos_default.json").decodeToString()