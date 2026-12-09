package tools.mo3ta.salo.data.opens

/** When false, cold-start recording and live GETs to the visits endpoint are skipped. */
internal expect fun isOpensCounterFetchEnabled(): Boolean