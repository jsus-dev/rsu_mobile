package com.example.rsu_moviles;

import android.app.Application;
import android.content.Context;

public class RecolectaApp extends Application {
    private static RecolectaApp instance;

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
    }

    public static Context getContext() {
        return instance.getApplicationContext();
    }
}
