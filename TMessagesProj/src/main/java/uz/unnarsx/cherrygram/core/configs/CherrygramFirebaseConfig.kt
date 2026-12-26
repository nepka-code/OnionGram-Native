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

package uz.unnarsx.cherrygram.core.configs

import android.app.Activity
import android.content.SharedPreferences
import androidx.annotation.Keep
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.analytics.analytics
import com.google.firebase.crashlytics.FirebaseCrashlytics
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.telegram.messenger.ApplicationLoader
import org.telegram.messenger.MessagesController
import org.telegram.messenger.UserConfig
import uz.unnarsx.cherrygram.core.firebase.remoteConfig.RemoteConfigHelper
import uz.unnarsx.cherrygram.core.helpers.CGResourcesHelper
import uz.unnarsx.cherrygram.preferences.boolean
import uz.unnarsx.cherrygram.preferences.int
import uz.unnarsx.cherrygram.preferences.long
import uz.unnarsx.cherrygram.preferences.string

@Keep
object CherrygramFirebaseConfig: CoroutineScope by CoroutineScope(
    context = SupervisorJob() + Dispatchers.Default
) {

    private val sharedPreferences: SharedPreferences = ApplicationLoader.applicationContext.getSharedPreferences("mainconfig", Activity.MODE_PRIVATE)

    /** SafeStars start */
    var allowSafeStars by sharedPreferences.boolean("CG_AllowSafeStarsUI1", false)
    var safe_stars_URL by sharedPreferences.string("CP_SafeStarsURL", "")
    var safe_stars_URL_RU by sharedPreferences.string("CP_SafeStarsURL_RU", "")
    /** SafeStars finish */

    /** SafeSurf start */
    var allowSafeSurf by sharedPreferences.boolean("CG_AllowSafeSurfUI", false)
    var safe_surf_URL by sharedPreferences.string("CP_SafeSurfURL", "")
    /** SafeSurf finish */

    /** SafePay start */
    var allowSafePay by sharedPreferences.boolean("CG_AllowSafePayUI", false)
    var safe_pay_URL by sharedPreferences.string("CP_SafePayURL", "")
    /** SafePay finish */

    /** Edify start */
    var allowEdify by sharedPreferences.boolean("CG_AllowEdify", false)
    var edify_URL by sharedPreferences.string("CP_EdifyURL", "")
    /** Edify finish */

    /** AdsGram start */
    var showAdsRandomly by sharedPreferences.boolean("CG_ShowAdsRandomly", false)
    var showAdsScreenInSettings by sharedPreferences.boolean("CG_ShowAdsScreenInSettings", false)
    var showAdsInPlayStoreBuilds by sharedPreferences.boolean("CG_ShowAdsInPlayStoreBuilds", false)
    var alwaysShowAdsGramInChats by sharedPreferences.boolean("CG_AlwaysShowAdsGramInChats", false)
    /** AdsGram finish */

    /** Misc start */
    var useBrailleSpoiler by sharedPreferences.boolean("CG_UseBrailleSpoiler", false)
    var allow_CommandsListener by sharedPreferences.boolean("CG_Allow_CommandsListener", true)

    var lastRemoteConfigCheckTime by sharedPreferences.long("CG_LastRemoteConfigCheckTime", 0)

    var showProxyInSettings by sharedPreferences.boolean("CG_ShowProxyInSettings", false)
    var proxyURL by sharedPreferences.string("CP_ProxyURL", "")
    /** Misc finish */

    /** Deleted Gifts start */
    var showDeletedGifts by sharedPreferences.boolean("CG_ShowDeletedGifts", false)
    var deletedGiftsConfigURL by sharedPreferences.string("CG_DeletedGiftsConfigURL", "")
    var deletedGiftsStickerPackName by sharedPreferences.string("CG_DeletedGiftsStickerPackLink", "")
    var deletedGiftsStickerPackOffset by sharedPreferences.int("CG_DeletedGiftsStickerpackOffset", 0)
    /** Deleted Gifts finish */

    fun init() {
        // Disabled Cherrygram Firebase / Crashlytics / RemoteConfig / partner banners in onionGram
    }

}
