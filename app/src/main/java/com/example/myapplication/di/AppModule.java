package com.example.myapplication.di;

import android.content.Context;
import com.example.myapplication.data.CreditRepository;
import com.example.myapplication.data.CreditRepositoryImpl;
import com.example.myapplication.database.AppDatabase;
import dagger.Module;
import dagger.Provides;
import dagger.hilt.InstallIn;
import dagger.hilt.android.qualifiers.ApplicationContext;
import dagger.hilt.components.SingletonComponent;
import javax.inject.Singleton;

@Module
@InstallIn(SingletonComponent.class)
public class AppModule {

    @Provides
    @Singleton
    public AppDatabase provideDatabase(@ApplicationContext Context context) {
        return AppDatabase.getInstance(context);
    }

    @Provides
    @Singleton
    public CreditRepository provideCreditRepository(@ApplicationContext Context context, AppDatabase db) {
        return new CreditRepositoryImpl(context,db);
    }
}