package com.smarthome.hume.core.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import com.smarthome.hume.core.datastore.AiSettingsStore
import com.smarthome.hume.core.datastore.SessionStore
import com.smarthome.hume.core.datastore.FabMenuStore
import com.smarthome.hume.core.datastore.ThemeStore

/**
 * Service locator don gian cho kien truc multi-module.
 * :app khoi tao 1 lan trong Application.onCreate(); cac feature lay qua get().
 * (Sau nay co the thay bang Hilt ma khong doi API cac feature.)
 */
class HumeGraph private constructor(context: Context) {
    private val appContext = context.applicationContext

    val sessionStore: SessionStore by lazy { SessionStore(appContext) }
    val authRepository: AuthRepository by lazy { AuthRepository(sessionStore, appContext) }
    val themeStore: ThemeStore by lazy { ThemeStore(appContext) }
    val fabMenuStore: FabMenuStore by lazy { FabMenuStore(appContext) }
    val aiSettingsStore: AiSettingsStore by lazy { AiSettingsStore(appContext) }
    val aiRepository: AiRepository by lazy { AiRepositoryImpl(aiSettingsStore) }

    /** Key avatar hien tai (user_id hoac ten), do AppHomeRepository publish khi co
     * person entity; tab Toi dung chung key voi header trang Nha. */
    val userKey: MutableStateFlow<String> = MutableStateFlow("")

    /** Do :app dang ky sau init (implementation nam o app module). */
    lateinit var homeRepository: HomeRepository
        private set

    fun registerHomeRepository(repo: HomeRepository) {
        homeRepository = repo
    }

    /** Do :app dang ky sau init (implementation nam o app module). */
    lateinit var energyRepository: EnergyRepository
        private set

    fun registerEnergyRepository(repo: EnergyRepository) {
        energyRepository = repo
    }

    /** Do :app dang ky sau init (implementation nam o app module). */
    lateinit var securityRepository: SecurityRepository
        private set

    fun registerSecurityRepository(repo: SecurityRepository) {
        securityRepository = repo
    }

    /** Do :app dang ky sau init (implementation nam o app module). */
    lateinit var syncRepository: SyncRepository
        private set

    fun registerSyncRepository(repo: SyncRepository) {
        syncRepository = repo
    }

    companion object {
        @Volatile
        private var instance: HumeGraph? = null

        fun init(context: Context): HumeGraph =
            instance ?: synchronized(this) {
                instance ?: HumeGraph(context).also { instance = it }
            }

        fun get(): HumeGraph =
            instance ?: error("HumeGraph.init() chua duoc goi trong Application.onCreate()")
    }
}
