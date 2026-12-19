package com.webianks.filmy.shared.di

import androidx.test.core.app.ApplicationProvider
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.android.ext.koin.androidContext
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class KoinGraphAndroidTest {

    @Test
    fun everyCoreBindingResolves() = assertCoreGraphResolves {
        androidContext(ApplicationProvider.getApplicationContext())
    }
}
