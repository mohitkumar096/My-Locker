package com.mohit.mylocker.di

import android.content.Context
import androidx.room.Room
import com.mohit.mylocker.data.local.AppDatabase
import com.mohit.mylocker.data.local.ProfileDataStore
import com.mohit.mylocker.data.local.dao.CredentialDao
import com.mohit.mylocker.data.local.dao.LinkDao
import com.mohit.mylocker.data.local.dao.NoteDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "mylocker_db"
        )
            .fallbackToDestructiveMigrationFrom(1, 2)
            .build()

    @Provides
    fun provideNoteDao(db: AppDatabase): NoteDao = db.noteDao()

    @Provides
    fun provideLinkDao(db: AppDatabase): LinkDao = db.linkDao()

    @Provides
    fun provideCredentialDao(db: AppDatabase): CredentialDao = db.credentialDao()

    @Provides
    @Singleton
    fun provideProfileDataStore(
        @ApplicationContext context: Context
    ): ProfileDataStore = ProfileDataStore(context)
}