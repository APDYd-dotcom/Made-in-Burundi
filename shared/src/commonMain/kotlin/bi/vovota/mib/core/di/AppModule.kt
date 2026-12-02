package bi.vovota.mib.core.di

import bi.vovota.mib.core.network.HttpClientFactory
import bi.vovota.mib.core.storage.StorageManager
import org.koin.dsl.module

val coreModule = module {
    single { HttpClientFactory.create() }
    single { StorageManager() }
}

val appModules = listOf(
    coreModule
)
