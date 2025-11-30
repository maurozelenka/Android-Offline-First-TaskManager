package esei.uvigo.taskmanager.api

import com.squareup.moshi.FromJson
import com.squareup.moshi.Moshi
import com.squareup.moshi.ToJson
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.time.LocalDate

class LocalDateAdapter {
    @ToJson
    fun toJson(value: LocalDate): String {
        return value.toString()
    }

    @FromJson
    fun fromJson(value: String): LocalDate {
        return LocalDate.parse(value)
    }
}

object RetrofitClient {
    private const val BASE_URL = "https://crudcrud.com/api/2de95aeed31a4476a97bd1f1d356c68b/"

    private val moshi = Moshi.Builder()
        .add(LocalDateAdapter()) // <-- AÑADIMOS EL ADAPTADOR AQUÍ
        .add(KotlinJsonAdapterFactory())
        .build()

    val apiService: TaskApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(TaskApiService::class.java)
    }
}