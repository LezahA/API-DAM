package edu.sv.ues.dam235.apirestdemo.data.api;

import java.util.List;

import edu.sv.ues.dam235.apirestdemo.data.model.LoginRequest;
import edu.sv.ues.dam235.apirestdemo.data.model.Product;
import edu.sv.ues.dam235.apirestdemo.data.model.RegisterRequest;
import edu.sv.ues.dam235.apirestdemo.data.model.TokenResponse;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Headers;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface ApiService {
    @Headers("Content-Type: application/json")
    @POST("auth/login")
    Call<TokenResponse> login(@Body LoginRequest request);

    @POST("auth/logout")
    Call<TokenResponse> logout(@Header("Authorization") String authHeader);

    @POST("auth/register")
    Call<ApiResponse> register(@Body RegisterRequest request);

    // Productos
    @GET("products")
    Call<List<Product>> getProducts(@Header("Authorization") String token);

    @POST("products")
    Call<ApiResponse> createProduct(@Header("Authorization") String token, @Body Product product);

    @PUT("products/{id}")
    Call<ApiResponse> updateProduct(@Header("Authorization") String token, @Path("id") int id, @Body Product product);

    @DELETE("products/{id}")
    Call<ApiResponse> deleteProduct(@Header("Authorization") String token, @Path("id") int id);
}
