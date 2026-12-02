package bi.vovota.mib.core.di

import bi.vovota.mib.core.i18n.LanguageManager
import bi.vovota.mib.core.network.HttpClientFactory
import bi.vovota.mib.core.storage.StorageManager
import bi.vovota.mib.features.auth.data.AuthApi
import bi.vovota.mib.features.auth.data.AuthRepository
import bi.vovota.mib.features.auth.ui.AuthViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val coreModule = module {
    single { StorageManager() }
    single { LanguageManager(get()) }
    single { HttpClientFactory.create(get()) }
}

val authModule = module {
    single { AuthApi(get()) }
    single { AuthRepository(get(), get()) }
    viewModel { AuthViewModel(get()) }
}

val appModules = listOf(
    coreModule,
    authModule
)
