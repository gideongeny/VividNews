package com.gideongeny.scrollable.di

import android.content.Context
import androidx.room.Room
import com.gideongeny.scrollable.data.local.AppDatabase
import com.gideongeny.scrollable.data.local.ArticleDao
import com.gideongeny.scrollable.data.remote.NewsApi
import com.gideongeny.scrollable.data.remote.WeatherApi
import com.gideongeny.scrollable.data.remote.DailymotionApi
import com.gideongeny.scrollable.data.remote.GNewsApi
import com.gideongeny.scrollable.data.remote.NewsDataApi
import com.gideongeny.scrollable.data.remote.MediaStackApi
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            AppDatabase.DATABASE_NAME
        ).fallbackToDestructiveMigration().build()
    }

    @Provides
    @Singleton
    fun provideArticleDao(db: AppDatabase): ArticleDao = db.articleDao

    @Provides
    @Singleton
    fun provideMoshi(): Moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        return OkHttpClient.Builder()
            .addInterceptor(logging)
            .connectTimeout(10, java.util.concurrent.TimeUnit.SECONDS)
            .readTimeout(10, java.util.concurrent.TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    fun provideNewsApi(moshi: Moshi, client: OkHttpClient): NewsApi {
        return Retrofit.Builder()
            .baseUrl(NewsApi.BASE_URL)
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(NewsApi::class.java)
    }

    @Provides
    @Singleton
    fun provideDailymotionApi(moshi: Moshi, client: OkHttpClient): DailymotionApi {
        return Retrofit.Builder()
            .baseUrl(DailymotionApi.BASE_URL)
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(DailymotionApi::class.java)
    }

    @Provides
    @Singleton
    fun provideWeatherApi(moshi: Moshi, client: OkHttpClient): WeatherApi {
        return Retrofit.Builder()
            .baseUrl(WeatherApi.BASE_URL)
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(WeatherApi::class.java)
    }

    @Provides
    @Singleton
    fun provideGNewsApi(moshi: Moshi, client: OkHttpClient): GNewsApi {
        return Retrofit.Builder()
            .baseUrl("https://gnews.io/api/v4/")
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(GNewsApi::class.java)
    }

    @Provides
    @Singleton
    fun provideNewsDataApi(moshi: Moshi, client: OkHttpClient): NewsDataApi {
        return Retrofit.Builder()
            .baseUrl("https://newsdata.io/api/1/")
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(NewsDataApi::class.java)
    }

    @Provides
    @Singleton
    fun provideMediaStackApi(moshi: Moshi, client: OkHttpClient): MediaStackApi {
        return Retrofit.Builder()
            .baseUrl("http://api.mediastack.com/v1/")
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(MediaStackApi::class.java)
    }

    @Provides
    @Singleton
    fun provideFirebaseAuth(): com.google.firebase.auth.FirebaseAuth {
        return com.google.firebase.auth.FirebaseAuth.getInstance()
    }

    @Provides
    @Singleton
    fun provideFirebaseFirestore(): com.google.firebase.firestore.FirebaseFirestore {
        return com.google.firebase.firestore.FirebaseFirestore.getInstance()
    }
}
