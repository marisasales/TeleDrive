package com.drdisagree.teledrive.presentation.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import com.sun.jna.platform.win32.Advapi32
import com.sun.jna.platform.win32.Advapi32Util
import com.sun.jna.platform.win32.Kernel32
import com.sun.jna.platform.win32.W32Errors
import com.sun.jna.platform.win32.WinBase
import com.sun.jna.platform.win32.WinNT
import com.sun.jna.platform.win32.WinReg
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.concurrent.thread

/**
 * Reads the Windows 11 app theme and accent color from the registry and keeps
 * them up to date while the app is running.
 */
internal object WindowsColorScheme {

    data class Appearance(val prefersDark: Boolean?, val accent: Int?)

    val isWindows: Boolean =
        System.getProperty("os.name").orEmpty().startsWith("Windows")

    private val state = MutableStateFlow<Appearance?>(null)

    val appearance: StateFlow<Appearance?> by lazy {
        if (isWindows) start()
        state.asStateFlow()
    }

    fun colorScheme(darkTheme: Boolean, accent: Int?): ColorScheme {
        val base = if (darkTheme) Windows11DarkColorScheme else Windows11LightColorScheme
        return accent?.let { base.withWindowsAccent(it, darkTheme) } ?: base
    }

    private fun start() {
        state.value = read()
        watch(PersonalizeKey) { state.value = read() }
        watch(DwmKey) { state.value = read() }
        watch(AccentKey) { state.value = read() }
    }

    private fun read(): Appearance =
        Appearance(prefersDark = readPrefersDark(), accent = readAccent())

    private fun readPrefersDark(): Boolean? = runCatching {
        Advapi32Util.registryGetIntValue(
            WinReg.HKEY_CURRENT_USER,
            PersonalizeKey,
            "AppsUseLightTheme"
        ) == 0
    }.getOrNull()

    private fun readAccent(): Int? {
        val dwm = runCatching {
            Advapi32Util.registryGetIntValue(WinReg.HKEY_CURRENT_USER, DwmKey, "AccentColor")
        }.getOrNull()
        if (dwm != null && dwm != 0 && dwm != -1) {
            // AccentColor is stored as ABGR.
            return ((dwm and 0xFF) shl 16) or
                ((dwm shr 8 and 0xFF) shl 8) or
                (dwm shr 16 and 0xFF)
        }
        return runCatching {
            val palette = Advapi32Util.registryGetBinaryValue(
                WinReg.HKEY_CURRENT_USER,
                AccentKey,
                "AccentPalette"
            )
            // The fourth palette entry is the accent Windows applies to controls.
            if (palette.size < 15) return null
            ((palette[12].toInt() and 0xFF) shl 16) or
                ((palette[13].toInt() and 0xFF) shl 8) or
                (palette[14].toInt() and 0xFF)
        }.getOrNull()
    }

    private fun watch(keyPath: String, onChange: () -> Unit) {
        thread(name = "windows-theme-watch-$keyPath", isDaemon = true) {
            runCatching {
                val key = WinReg.HKEYByReference()
                val opened = Advapi32.INSTANCE.RegOpenKeyEx(
                    WinReg.HKEY_CURRENT_USER,
                    keyPath,
                    0,
                    WinNT.KEY_NOTIFY or WinNT.KEY_READ,
                    key
                )
                if (opened != W32Errors.ERROR_SUCCESS) return@runCatching
                val event = Kernel32.INSTANCE.CreateEvent(null, false, false, null)
                    ?: return@runCatching
                try {
                    while (!Thread.currentThread().isInterrupted) {
                        val watching = Advapi32.INSTANCE.RegNotifyChangeKeyValue(
                            key.value,
                            false,
                            WinNT.REG_NOTIFY_CHANGE_LAST_SET,
                            event,
                            true
                        )
                        if (watching != W32Errors.ERROR_SUCCESS) break
                        val waited = Kernel32.INSTANCE.WaitForSingleObject(event, WinBase.INFINITE)
                        if (waited != WinBase.WAIT_OBJECT_0) break
                        Kernel32.INSTANCE.ResetEvent(event)
                        runCatching(onChange)
                    }
                } finally {
                    Kernel32.INSTANCE.CloseHandle(event)
                    Advapi32.INSTANCE.RegCloseKey(key.value)
                }
            }
        }
    }

    private fun ColorScheme.withWindowsAccent(accent: Int, darkTheme: Boolean): ColorScheme {
        val requested = Color(0xFF000000.toInt() or accent)
        // Very dark accents disappear on a dark background, as they would in Windows.
        val primary = if (darkTheme && requested.luminance() < 0.08f) {
            lerp(requested, Color.White, 0.35f)
        } else {
            requested
        }
        val onPrimary = if (primary.luminance() > 0.5f) Color(0xFF101010) else Color.White
        val container = lerp(surfaceContainer, primary, if (darkTheme) 0.35f else 0.22f)
        val onContainer = if (darkTheme) Color.White else Color(0xFF101010)
        return copy(
            primary = primary,
            onPrimary = onPrimary,
            primaryContainer = container,
            onPrimaryContainer = onContainer,
            secondary = primary,
            onSecondary = onPrimary,
            secondaryContainer = container,
            onSecondaryContainer = onContainer,
            inversePrimary = primary,
            surfaceTint = primary
        )
    }

    private const val PersonalizeKey = "Software\\Microsoft\\Windows\\CurrentVersion\\Themes\\Personalize"
    private const val DwmKey = "Software\\Microsoft\\Windows\\DWM"
    private const val AccentKey = "Software\\Microsoft\\Windows\\CurrentVersion\\Explorer\\Accent"

    private val Windows11DarkColorScheme = BlueDarkColorScheme.copy(
        background = Color(0xFF202020),
        onBackground = Color(0xFFFFFFFF),
        surface = Color(0xFF202020),
        onSurface = Color(0xFFFFFFFF),
        surfaceVariant = Color(0xFF2D2D2D),
        onSurfaceVariant = Color(0xFFC8C8C8),
        outline = Color(0xFF909090),
        outlineVariant = Color(0xFF3A3A3A),
        inverseSurface = Color(0xFFF2F2F2),
        inverseOnSurface = Color(0xFF202020),
        surfaceDim = Color(0xFF1A1A1A),
        surfaceBright = Color(0xFF383838),
        surfaceContainerLowest = Color(0xFF1B1B1B),
        surfaceContainerLow = Color(0xFF242424),
        surfaceContainer = Color(0xFF2B2B2B),
        surfaceContainerHigh = Color(0xFF323232),
        surfaceContainerHighest = Color(0xFF3A3A3A)
    )

    private val Windows11LightColorScheme = BlueLightColorScheme.copy(
        background = Color(0xFFF3F3F3),
        onBackground = Color(0xFF1A1A1A),
        surface = Color(0xFFF3F3F3),
        onSurface = Color(0xFF1A1A1A),
        surfaceVariant = Color(0xFFEDEDED),
        onSurfaceVariant = Color(0xFF5E5E5E),
        outline = Color(0xFF8A8A8A),
        outlineVariant = Color(0xFFD9D9D9),
        inverseSurface = Color(0xFF2B2B2B),
        inverseOnSurface = Color(0xFFF5F5F5),
        surfaceDim = Color(0xFFE5E5E5),
        surfaceBright = Color(0xFFFFFFFF),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFFBFBFB),
        surfaceContainer = Color(0xFFF3F3F3),
        surfaceContainerHigh = Color(0xFFEDEDED),
        surfaceContainerHighest = Color(0xFFE5E5E5)
    )
}
