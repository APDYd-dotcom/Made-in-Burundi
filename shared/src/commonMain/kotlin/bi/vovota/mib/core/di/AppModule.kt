package bi.vovota.mib.core.di

import bi.vovota.mib.core.i18n.LanguageManager
import bi.vovota.mib.core.network.HttpClientFactory
import bi.vovota.mib.core.storage.StorageManager
import org.koin.dsl.module

val coreModule = module {
    single { StorageManager() }
    single { LanguageManager(get()) }
    single { HttpClientFactory.create(get()) }
}

val appModules = listOf(
    coreModule
)
