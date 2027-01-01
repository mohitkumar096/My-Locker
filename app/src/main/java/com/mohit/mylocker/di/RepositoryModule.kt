package com.mohit.mylocker.di

import com.mohit.mylocker.data.repository.CredentialRepositoryImpl
import com.mohit.mylocker.data.repository.LinkRepositoryImpl
import com.mohit.mylocker.data.repository.NoteRepositoryImpl
import com.mohit.mylocker.domain.repository.CredentialRepository
import com.mohit.mylocker.domain.repository.LinkRepository
import com.mohit.mylocker.domain.repository.NoteRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindNoteRepository(
        impl: NoteRepositoryImpl
    ): NoteRepository

    @Binds
    @Singleton
    abstract fun bindLinkRepository(
        impl: LinkRepositoryImpl
    ): LinkRepository

    @Binds
    @Singleton
    abstract fun bindCredentialRepository(
        impl: CredentialRepositoryImpl
    ): CredentialRepository
}