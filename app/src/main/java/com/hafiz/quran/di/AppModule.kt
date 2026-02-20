package com.hafiz.quran.di

import com.hafiz.quran.data.local.ProgressDataStore
import com.hafiz.quran.data.local.QuranDataSource
import com.hafiz.quran.data.player.AudioPlayerManager
import com.hafiz.quran.data.repository.QuranRepositoryImpl
import com.hafiz.quran.domain.repository.QuranRepository
import com.hafiz.quran.domain.usecase.GetAllSurahsUseCase
import com.hafiz.quran.domain.usecase.GetSectionsForSurahUseCase
import com.hafiz.quran.domain.usecase.GetSurahByIdUseCase
import com.hafiz.quran.domain.usecase.ObserveLastPlayedUseCase
import com.hafiz.quran.domain.usecase.ObserveMemorizationStatusUseCase
import com.hafiz.quran.domain.usecase.SetLastPlayedUseCase
import com.hafiz.quran.domain.usecase.SetMemorizationStatusUseCase
import com.hafiz.quran.presentation.home.HomeViewModel
import com.hafiz.quran.presentation.player.PlayerViewModel
import com.hafiz.quran.presentation.section.SectionListViewModel
import com.hafiz.quran.presentation.settings.SettingsViewModel
import com.hafiz.quran.presentation.surah.JuzListViewModel
import com.hafiz.quran.presentation.surah.SurahListViewModel
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val appModule = module {
    // Data
    singleOf(::QuranDataSource)
    singleOf(::ProgressDataStore)
    singleOf(::QuranRepositoryImpl) bind QuranRepository::class
    singleOf(::AudioPlayerManager)

    // Use Cases
    singleOf(::GetAllSurahsUseCase)
    singleOf(::GetSurahByIdUseCase)
    singleOf(::GetSectionsForSurahUseCase)
    singleOf(::ObserveMemorizationStatusUseCase)
    singleOf(::SetMemorizationStatusUseCase)
    singleOf(::ObserveLastPlayedUseCase)
    singleOf(::SetLastPlayedUseCase)

    // ViewModels
    viewModel { HomeViewModel(get(), get(), get(), get(), get()) }
    viewModel { JuzListViewModel(get(), get()) }
    viewModel { SurahListViewModel(get(), get()) }
    viewModel { params -> SectionListViewModel(params.get(), get(), get(), get(), get(), get(), get()) }
    viewModelOf(::PlayerViewModel)
    viewModelOf(::SettingsViewModel)
}
