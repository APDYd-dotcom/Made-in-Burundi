package bi.vovota.mib.core.di

import bi.vovota.mib.core.i18n.LanguageManager
import bi.vovota.mib.core.network.HttpClientFactory
import bi.vovota.mib.core.storage.StorageManager
import bi.vovota.mib.features.auth.data.AuthApi
import bi.vovota.mib.features.auth.data.AuthRepository
import bi.vovota.mib.features.auth.ui.AuthViewModel
import bi.vovota.mib.features.cart.data.CartRepository
import bi.vovota.mib.features.cart.ui.CartViewModel
import bi.vovota.mib.features.home.ui.HomeViewModel
import bi.vovota.mib.features.manufacturers.data.ManufacturerRepository
import bi.vovota.mib.features.manufacturers.ui.ManufacturerDetailViewModel
import bi.vovota.mib.features.manufacturers.ui.ManufacturersViewModel
import bi.vovota.mib.features.orders.data.AddressRepository
import bi.vovota.mib.features.orders.data.LocationRepository
import bi.vovota.mib.features.orders.data.OrderRepository
import bi.vovota.mib.features.orders.ui.OrderDetailViewModel
import bi.vovota.mib.features.orders.ui.OrdersViewModel
import bi.vovota.mib.features.products.data.ProductRepository
import bi.vovota.mib.features.products.ui.ProductDetailViewModel
import bi.vovota.mib.features.products.ui.ProductsViewModel
import bi.vovota.mib.features.profile.data.ProfileRepository
import bi.vovota.mib.features.profile.ui.ProfileViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val coreModule = module {
    single { StorageManager() }
    // Created at start so the saved language is applied before the first screen.
    single(createdAtStart = true) { LanguageManager(get()) }
    single { HttpClientFactory.create(get()) }
}

val authModule = module {
    single { AuthApi(get()) }
    single { AuthRepository(get(), get()) }
    viewModel { AuthViewModel(get()) }
}

val catalogModule = module {
    single { ProductRepository(get()) }
    single { ManufacturerRepository(get()) }

    viewModel { HomeViewModel(get(), get()) }
    viewModel { ProductsViewModel(get()) }
    viewModel { ProductDetailViewModel(get(), get(), get()) }
    viewModel { ManufacturersViewModel(get()) }
    viewModel { ManufacturerDetailViewModel(get(), get()) }
}

val cartModule = module {
    single { CartRepository(get()) }
    viewModel { CartViewModel(get(), get(), get(), get(), get()) }
}

val orderModule = module {
    single { AddressRepository(get()) }
    single { LocationRepository() }
    single { OrderRepository(get()) }
    viewModel { OrdersViewModel(get(), get()) }
    viewModel { OrderDetailViewModel(get()) }
}

val profileModule = module {
    single { ProfileRepository(get(), get()) }
    viewModel { ProfileViewModel(get(), get(), get()) }
}

val appModules = listOf(
    coreModule,
    authModule,
    catalogModule,
    cartModule,
    orderModule,
    profileModule
)
