package tech.salroid.filmy.di

import org.koin.dsl.module

/**
 * What only the Android app can build for Koin, such as the Firebase crash reporter (it needs
 * BuildConfig and the Firebase SDK, which only androidApp has). Empty for now.
 *
 * Hilt's AppModule next to it still provides everything else until Milestone 3.
 */
val androidKoinModule = module { }
