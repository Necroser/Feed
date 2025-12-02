package com.example.feed.data.source.remote

import com.example.feed.data.model.FeedItem
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.security.SecureRandom
import java.security.cert.X509Certificate
import java.util.UUID
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager

object RemoteProvider {

    private val gson: Gson = GsonBuilder().create()

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl("https://fakerapi.it/")
        .addConverterFactory(GsonConverterFactory.create(gson))
        .client(getUnsafeOkHttpClient())
        .build()

    private val api: FakerApiService = retrofit.create(FakerApiService::class.java)

    suspend fun getTextItems(itemCount: Int): List<FeedItem> {
        return api.getTexts(itemCount).data.map { fakerText ->
            FeedItem(
                id = UUID.randomUUID().toString(),
                type = FeedItem.TYPE_TEXT,
                spanSize = (1..2).random(),
                title = fakerText.title,
                content = fakerText.content,
                imageUrl = null
            )
        }
    }

    suspend fun getImageItems(itemCount: Int): List<FeedItem> {
        return api.getImages(itemCount).data.map { fakerImage ->
            FeedItem(
                id = UUID.randomUUID().toString(),
                type = FeedItem.TYPE_IMAGE,
                spanSize = (1..2).random(),
                title = fakerImage.title,
                content = null,
                imageUrl = "https://picsum.photos/id/${(0..100).random()}/640/300"
            )
        }
    }

    fun getUnsafeOkHttpClient(): OkHttpClient {
        return try {
            val trustAllCerts = arrayOf<TrustManager>(
                object : X509TrustManager {
                    override fun checkClientTrusted(chain: Array<out X509Certificate>?, authType: String?) {}
                    override fun checkServerTrusted(chain: Array<out X509Certificate>?, authType: String?) {}
                    override fun getAcceptedIssuers(): Array<X509Certificate> = arrayOf()
                }
            )

            val sslContext = SSLContext.getInstance("SSL")
            sslContext.init(null, trustAllCerts, SecureRandom())
            val sslSocketFactory = sslContext.socketFactory

            OkHttpClient.Builder()
                .sslSocketFactory(sslSocketFactory, trustAllCerts[0] as X509TrustManager)
                .hostnameVerifier { _, _ -> true }
                .build()

        } catch (e: Exception) {
            throw RuntimeException(e)
        }
    }
}