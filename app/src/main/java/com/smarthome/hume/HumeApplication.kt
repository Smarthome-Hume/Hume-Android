package com.smarthome.hume

import android.app.Application
import android.net.Uri
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import com.smarthome.hume.brief.BriefWorker
import com.smarthome.hume.core.data.HumeGraph
import com.smarthome.hume.core.frigate.FrigateStore
import com.smarthome.hume.core.ha.HomeAssistantRepository
import com.smarthome.hume.core.model.FrigateRemoteConfig
import com.smarthome.hume.core.storage.SensorDatabase
import com.smarthome.hume.core.storage.SettingsStore
import com.smarthome.hume.data.AppEnergyRepository
import com.smarthome.hume.data.AppHomeRepository
import com.smarthome.hume.data.AppSecurityRepository
import com.smarthome.hume.data.AppSyncRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient

class HumeApplication : Application(), SingletonImageLoader.Factory {
    lateinit var settingsStore: SettingsStore
        private set
    lateinit var sensorDatabase: SensorDatabase
        private set
    lateinit var roomStore: com.smarthome.hume.data.RoomStore
        private set
    val haRepository = HomeAssistantRepository(this)
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    /**
     * Cau hinh Frigate remote hien tai (de Coil interceptor gan CF-Access headers).
     * Cap nhat tu SessionStore.frigateRemote trong onCreate().
     */
    @Volatile
    var frigateCf: FrigateRemoteConfig = FrigateRemoteConfig()
        private set

    /**
     * Coil global: tu dong gan Cloudflare Access Service Token khi tai anh
     * tu hostname Frigate tren tunnel. Nho vay CameraFeedCard khong can
     * truyen headers thu cong.
     */
    // Coil 3: ImageLoaderFactory -> SingletonImageLoader.Factory; client tuy
    // chinh gan qua OkHttpNetworkFetcherFactory (artifact coil-network-okhttp).
    override fun newImageLoader(context: PlatformContext): ImageLoader =
        ImageLoader.Builder(context)
            .components {
                add(
                    OkHttpNetworkFetcherFactory(
                        callFactory = {
                            OkHttpClient.Builder()
                                .addInterceptor { chain ->
                                    val req = chain.request()
                                    val cfg = frigateCf
                                    val remoteHost = runCatching {
                                        Uri.parse(cfg.remoteUrl).host
                                    }.getOrNull()
                                    val builder = req.newBuilder()
                                    if (cfg.hasAccess && remoteHost != null && req.url.host == remoteHost) {
                                        builder.header("CF-Access-Client-Id", cfg.cfClientId)
                                        builder.header("CF-Access-Client-Secret", cfg.cfClientSecret)
                                    }
                                    chain.proceed(builder.build())
                                }
                                .build()
                        },
                    ),
                )
            }
            .build()

    override fun onCreate() {
        super.onCreate()
        // Graph moi (multi-module M3E): khoi tao 1 lan, cac feature lay qua HumeGraph.get().
        HumeGraph.init(this)
        // Brief sang: hen worker 6:00 hang ngay (KEEP neu da hen).
        BriefWorker.schedule(this)
        // Nap cau hinh Frigate remote: FrigateStore + Coil interceptor dung chung.
        appScope.launch {
            HumeGraph.get().sessionStore.frigateRemote.collect { cfg ->
                frigateCf = cfg
                FrigateStore.get(this@HumeApplication).configureRemote(cfg)
            }
        }
        // Dang ky HomeRepository that (adapter tren HomeAssistantRepository cu).
        val homeRepo = AppHomeRepository(haRepository, appScope, this)
        HumeGraph.get().registerHomeRepository(homeRepo)
        // Wire RoomStore -> AppHomeRepository (port iOS RoomStore).
        // Shared store: persisted rooms; seed only when the DataStore key is absent.
        roomStore = com.smarthome.hume.data.RoomStore(this)
        appScope.launch {
            // Seed chi khi DataStore chua co key; giu nguyen danh sach rong hop le.
            roomStore.loadRooms()
            roomStore.roomsFlow.collect { rooms ->
                val configs = rooms.sortedBy { it.sortOrder }.map { it.toRoomBubbleConfig() }
                homeRepo.setRoomConfigs(configs)
            }
        }
        // Dang ky EnergyRepository that (adapter tren HomeAssistantRepository cu).
        HumeGraph.get().registerEnergyRepository(AppEnergyRepository(haRepository, appScope))
        settingsStore = SettingsStore(this)
        // Dang ky SecurityRepository that (camera Frigate + sensor HA that).
        HumeGraph.get().registerSecurityRepository(
            AppSecurityRepository(this, haRepository, settingsStore, appScope),
        )
        // Dang ky SyncRepository (trang thai ket noi cho tab Toi).
        HumeGraph.get().registerSyncRepository(AppSyncRepository(haRepository))
        sensorDatabase = SensorDatabase(this)
        // Watched numeric sensors are cached locally so charts still work offline.
        haRepository.sensorSink = { entityId, value, timeMs ->
            sensorDatabase.record(entityId, value, timeMs)
        }
        // (GAP-39) Thu muc file noi bo cho states_snapshot.json (seed khi mo app).
        haRepository.snapshotDir = filesDir
        // Kich ban da bi go khoi giao dien: khong con re-arm alarm luc cold start,
        // nen onCreate() khong con cham vao DataStore tren main thread.
    }
}
