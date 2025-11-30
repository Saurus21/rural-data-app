package com.ruraldata.recoleccion.api;

import com.ruraldata.recoleccion.modelos.Lectura;
import com.ruraldata.recoleccion.modelos.Medidor;
import com.ruraldata.recoleccion.modelos.MedidoresResponse;
import com.ruraldata.recoleccion.modelos.Usuario;
import com.ruraldata.recoleccion.modelos.LoginRequest;
import com.ruraldata.recoleccion.modelos.SincronizacionRequest;

import java.util.List;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;

public interface AguaRuralApi {

    // POST /api/auth/login
    @POST("auth/login")
    Call<Usuario> login(@Body LoginRequest loginRequest);

    @GET("medidores")
    Call <MedidoresResponse> getMedidoresAsignados(
        @Header("Authorization") String token
    );

    @POST("lecturas/sincronizar")
    Call<Void> enviarLecturas(
        @Header("Authorization") String token,
        @Body SincronizacionRequest request
    );
}
