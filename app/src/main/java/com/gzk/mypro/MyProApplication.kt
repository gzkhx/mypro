package com.gzk.mypro

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import timber.log.Timber
import java.util.Timer

@HiltAndroidApp
class MyProApplication : Application(){

    override fun onCreate() {
        super.onCreate()

        //初始化DebugTimber
        if(BuildConfig.DEBUG){
            Timber.plant(Timber.DebugTree())
        }

    }


}