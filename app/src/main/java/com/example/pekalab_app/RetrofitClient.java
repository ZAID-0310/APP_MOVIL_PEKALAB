package com.example.pekalab_app;

import android.content.Context;
import android.content.SharedPreferences;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.logging.HttpLoggingInterceptor; // Necesitas la dependencia que agregamos
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {
    private static Retrofit retrofit = null;
    private static final String BASE_URL = "http://192.168.18.7:9090/";

    public static ApiService getService(Context context) {
        // 1. Configuramos el LOG
        HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
        logging.setLevel(HttpLoggingInterceptor.Level.BODY);

        // 2. Configuramos el CLIENTE (Cambiamos el orden)
        OkHttpClient client = new OkHttpClient.Builder()
                // PRIMERO añadimos el token
                .addInterceptor(chain -> {
                    SharedPreferences pref = context.getSharedPreferences("PekalabPrefs", Context.MODE_PRIVATE);
                    String token = pref.getString("token", "");

                    Request.Builder builder = chain.request().newBuilder();

                    if (!token.isEmpty()) {
                        // Si el token ya empieza con "Bearer ", lo enviamos tal cual.
                        // Si no, se lo agregamos (pero según tu log, YA lo trae).
                        if (token.startsWith("Bearer ")) {
                            builder.addHeader("Authorization", token);
                        } else {
                            builder.addHeader("Authorization", "Bearer " + token);
                        }
                    }

                    return chain.proceed(builder.build());
                })
                // SEGUNDO el log (para que registre la petición YA con el header puesto)
                .addInterceptor(logging)
                .build();

        // 3. Re-instanciamos Retrofit para asegurar que use el nuevo cliente con el token fresco
        if (retrofit == null) {
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .client(client)
                    .build();
        }

        return retrofit.create(ApiService.class);
    }
}