/**
 * This is the source code of Cherrygram for Android.
 *
 * We do not and cannot prevent the use of our code,
 * but be respectful and credit the original author.
 *
 * Copyright github.com/arsLan4k1390, 2022-2026.
 *
 * Licensed under the GNU GPL v. 3 or later, with the additional terms
 * in ADDITIONAL_TERMS.md at the root of the repository.
 */

package uz.unnarsx.cherrygram.core.firebase.crashlytics

import android.content.Context
import android.content.pm.ApplicationInfo
import android.os.Build
import com.google.firebase.crashlytics.FirebaseCrashlytics
import org.telegram.messenger.NativeLoader
import org.telegram.tgnet.TLRPC
import uz.unnarsx.cherrygram.chats.helpers.ChatsHelper2
import uz.unnarsx.cherrygram.core.configs.CherrygramAppearanceConfig
import uz.unnarsx.cherrygram.core.configs.CherrygramMessagesConfig
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import uz.unnarsx.cherrygram.core.helpers.CGResourcesHelper

object FirebaseCrashlyticsHelper {

    private val crashlytics: FirebaseCrashlytics
        get() = FirebaseCrashlytics.getInstance()

    fun updateUser(user: TLRPC.User?) {
        // Disabled Cherrygram Firebase Crashlytics in onionGram
    }

    fun logAsNonFatal(e: Throwable) {
        // Disabled Cherrygram Firebase Crashlytics in onionGram
    }

    fun logNativeLoadFailure(context: Context, error: Throwable) {
        // Disabled Cherrygram Firebase Crashlytics in onionGram
    }

}