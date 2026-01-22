import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import com.neko.camera_gps_map.BuildConfig
import java.util.Locale
import javax.inject.Singleton

sealed class LocalKey<T>(val key: String, val default: T) {
    // ---------- Boolean ----------
    object IsFirstRun : LocalKey<Boolean>("is_first_run", true)
    object UserRated : LocalKey<Boolean>("user_rated", false)
    object IsPurchase : LocalKey<Boolean>("is_purchase", false)

    // ---------- Int ----------
    object ThemeIndex : LocalKey<Int>("theme_index", 0)


    // ---------- String ----------
    object AppLanguage : LocalKey<String>("app_language", Locale.getDefault().language)


    // ---------- Set<String> ----------
    object ItemsUnlocked : LocalKey<Set<String>>("items_unlocked", emptySet())
}


// ---------------- LocalStorage Manager ----------------

@Singleton
class LocalStorageManager(context: Context) {
    private val pref: SharedPreferences = context.getSharedPreferences(
        BuildConfig.APPLICATION_ID,
        Context.MODE_PRIVATE
    )

    fun <T> get(key: LocalKey<T>): T = with(key) {
        when (default) {
            is Boolean -> pref.getBoolean(this.key, default) as T
            is Int -> pref.getInt(this.key, default) as T
            is Long -> pref.getLong(this.key, default) as T
            is Float -> pref.getFloat(this.key, default) as T
            is String -> pref.getString(this.key, default) as T
            is Set<*> -> pref.getStringSet(this.key, default as Set<String>) as T
            else -> error("Unsupported type")
        }
    }


    fun <T> put(key: LocalKey<T>, value: T) {
        pref.edit {
            when (value) {
                is Boolean -> putBoolean(key.key, value)
                is Int -> putInt(key.key, value)
                is Long -> putLong(key.key, value)
                is Float -> putFloat(key.key, value)
                is String -> putString(key.key, value)
                is Set<*> -> putStringSet(key.key, value as Set<String>)
                else -> error("Unsupported type")
            }
        }
    }


    fun clear() = pref.edit().clear().apply()
}