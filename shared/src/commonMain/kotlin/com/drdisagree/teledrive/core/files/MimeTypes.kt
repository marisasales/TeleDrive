package com.drdisagree.teledrive.core.files

object MimeTypes {

    const val GENERIC = "application/octet-stream"

    /**
     * Extensions the viewer opens as text even when the platform cannot name their MIME type.
     * Without this a code file would fall through to [GENERIC] and offer only a download.
     */
    private val CODE_EXTENSIONS = setOf(
        "txt", "text", "log", "csv", "tsv", "ini", "cfg", "conf", "properties", "env",
        "py", "pyw", "js", "mjs", "cjs", "jsx", "ts", "tsx", "kt", "kts", "java",
        "c", "h", "cpp", "cc", "cxx", "hpp", "hxx", "cs", "go", "rs", "swift", "dart",
        "php", "rb", "pl", "lua", "r", "m", "mm", "scala", "groovy", "gradle",
        "sh", "bash", "zsh", "fish", "ps1", "bat", "cmd",
        "sql", "css", "scss", "sass", "less", "html", "htm", "xhtml", "xml", "svg",
        "json", "jsonc", "json5", "yml", "yaml", "toml", "md", "markdown", "rst",
        "tex", "diff", "patch", "gitignore", "dockerfile", "makefile"
    )

    /** Media extensions whose platform MIME lookup is missing or unreliable. */
    val byExtension: Map<String, String> = mapOf(
        "ts" to "video/mp2t",
        "m2ts" to "video/mp2t",
        "mts" to "video/mp2t",
        "m2t" to "video/mp2t",
        "avi" to "video/x-msvideo",
        "wmv" to "video/x-ms-wmv",
        "flv" to "video/x-flv",
        "f4v" to "video/x-f4v",
        "asf" to "video/x-ms-asf",
        "vob" to "video/mpeg",
        "3gp" to "video/3gpp",
        "3g2" to "video/3gpp2",
        "mkv" to "video/x-matroska",
        "mka" to "audio/x-matroska",
        "wma" to "audio/x-ms-wma",
        "amr" to "audio/amr",
        "mid" to "audio/midi",
        "midi" to "audio/midi",
        "aif" to "audio/aiff",
        "aiff" to "audio/aiff",
        "m4b" to "audio/mp4",
        "flac" to "audio/flac",
        "opus" to "audio/opus",
        "7z" to "application/x-7z-compressed",
        "rar" to "application/vnd.rar",
        "md" to "text/markdown",
        "json" to "application/json",
        "yml" to "application/yaml",
        "yaml" to "application/yaml",
        "heic" to "image/heic",
        "heif" to "image/heif",
        "apk" to "application/vnd.android.package-archive"
    )

    fun fromFileName(fileName: String): String {
        val extension = fileName.substringAfterLast('.', "").lowercase()
        if (extension.isEmpty()) {
            // A few dotfiles carry their whole name as the extension.
            val name = fileName.lowercase()
            return if (name in setOf("dockerfile", "makefile", ".gitignore", ".env")) {
                "text/plain"
            } else {
                GENERIC
            }
        }
        byExtension[extension]?.let { return it }
        val platform = platformMimeTypeFromExtension(extension)
        if (platform != null && platform != GENERIC) return platform
        return when {
            extension in CODE_EXTENSIONS -> when (extension) {
                "md", "markdown" -> "text/markdown"
                "json", "jsonc", "json5" -> "application/json"
                "yml", "yaml" -> "application/yaml"
                "xml", "svg", "xhtml" -> "application/xml"
                else -> "text/plain"
            }

            else -> GENERIC
        }
    }

    fun effective(mimeType: String?, fileName: String): String =
        mimeType?.takeIf { it.isNotBlank() && it != GENERIC } ?: fromFileName(fileName)

    fun isImage(mimeType: String): Boolean = mimeType.startsWith("image/")

    fun isVideo(mimeType: String): Boolean = mimeType.startsWith("video/")

    fun isAudio(mimeType: String): Boolean = mimeType.startsWith("audio/")

    fun isPdf(mimeType: String): Boolean = mimeType == "application/pdf"

    fun isMarkdown(mimeType: String): Boolean = mimeType == "text/markdown"

    fun isApk(mimeType: String, fileName: String? = null): Boolean =
        mimeType == "application/vnd.android.package-archive" ||
                fileName?.lowercase()?.endsWith(".apk") == true

    fun isText(mimeType: String, fileName: String? = null): Boolean =
        mimeType.startsWith("text/") ||
                mimeType == "application/json" ||
                mimeType == "application/xml" ||
                mimeType == "application/yaml" ||
                mimeType == "application/javascript" ||
                mimeType == "application/x-sh" ||
                isCodeFile(fileName)

    fun isCodeFile(fileName: String?): Boolean {
        if (fileName == null) return false
        val lower = fileName.lowercase()
        val extension = lower.substringAfterLast('.', "")
        if (extension.isNotEmpty()) return extension in CODE_EXTENSIONS
        return lower in setOf("dockerfile", "makefile", ".gitignore", ".env")
    }

    private val textExtensions = setOf(
        "txt", "text", "md", "markdown", "log", "ini", "conf", "cfg", "toml", "env", "properties",
        "json", "jsonc", "xml", "yaml", "yml", "html", "htm", "css", "scss", "less", "js", "mjs",
        "cjs", "jsx", "tsx", "dart", "py", "java", "kt", "kts", "swift", "c", "h", "cpp", "hpp",
        "cc", "cs", "go", "rs", "rb", "php", "sh", "bash", "zsh", "fish", "bat", "cmd", "ps1",
        "sql", "srt", "vtt", "ass", "gradle", "lua", "r", "tex", "pl", "scala", "groovy", "vue",
        "svelte", "proto", "graphql", "gql", "dockerfile", "makefile", "cmake", "nfo", "diff", "patch"
    )

    fun isTextName(fileName: String): Boolean =
        fileName.substringAfterLast('.', "").lowercase() in textExtensions ||
                fileName.lowercase() in setOf("dockerfile", "makefile", "license", "readme")

    fun isArchive(mimeType: String): Boolean = mimeType in setOf(
        "application/zip",
        "application/x-7z-compressed",
        "application/vnd.rar",
        "application/x-tar",
        "application/gzip"
    )
}
