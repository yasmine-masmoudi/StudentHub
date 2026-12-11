
package com.example.studenthub;

import android.app.Application;

import com.example.studenthub.utils.AppPreferences;

public class StudentHubApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        AppPreferences.apply(this);
    }
}
