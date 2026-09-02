package com.example.livraisonia.data.remote.api

import com.example.livraisonia.data.remote.dto.*
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Endpoints réels de mbolatiana00/resto_api (montés dans app.ts avec le
 * préfixe "/resto_api/..."). BASE_URL dans RetrofitClient doit se terminer
 * par "/" et NE PAS inclure "resto_api" (déjà présent dans chaque chemin ici).
 */
interface ApiService {

    // ===== USERS / AUTH (email + mot de passe + vérification par OTP email) =====

    @POST("resto_api/users/register")
    suspend fun register(@Body request: RegisterRequest): RegisterResponse

    @POST("resto_api/users/verify-email")
    suspend fun verifyEmail(@Body request: VerifyEmailRequest): MessageResponse

    @POST("resto_api/users/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @GET("resto_api/users/me")
    suspend fun getProfile(): UserDto

    @POST("resto_api/users/forgot-password")
    suspend fun forgotPassword(@Body request: ForgotPasswordRequest): MessageResponse

    @POST("resto_api/users/reset-password")
    suspend fun resetPassword(@Body request: ResetPasswordRequest): MessageResponse

    // ===== DRIVERS =====

    @GET("resto_api/drivers/me")
    suspend fun getMyDriverProfile(): DriverDto

    @PATCH("resto_api/drivers/availability")
    suspend fun updateDriverAvailability(@Body request: UpdateAvailabilityRequest): UpdateAvailabilityResponse

    // ===== ORDERS =====

    @POST("resto_api/orders")
    suspend fun createOrder(@Body request: CreateOrderRequest): CreateOrderResponse

    @GET("resto_api/orders/user/{userId}")
    suspend fun getUserOrders(@Path("userId") userId: Int): OrdersListResponse

    @GET("resto_api/orders/{id}")
    suspend fun getOrderById(@Path("id") orderId: Int): OrderDto

    @PATCH("resto_api/orders/{id}/cancel")
    suspend fun cancelOrder(@Path("id") orderId: Int): OrderActionResponse

    @PATCH("resto_api/orders/{id}/status")
    suspend fun updateOrderStatus(
        @Path("id") orderId: Int,
        @Body request: UpdateOrderStatusRequest
    ): OrderActionResponse

    // ===== DELIVERIES (côté livreur) =====

    @GET("resto_api/deliveries/my-deliveries")
    suspend fun getMyDeliveries(): DeliveriesListResponse

    @PATCH("resto_api/deliveries/{id}/start")
    suspend fun startDelivery(@Path("id") deliveryId: Int): DeliveryActionResponse

    @PATCH("resto_api/deliveries/{id}/complete")
    suspend fun completeDelivery(@Path("id") deliveryId: Int): DeliveryActionResponse

    @GET("resto_api/deliveries/{id}")
    suspend fun getDeliveryById(@Path("id") deliveryId: Int): DeliveryDto

    // ===== TRACKING =====

    /** Le livreur ajoute un point de position pour une livraison en cours. */
    @POST("resto_api/tracking")
    suspend fun addTrackingPoint(@Body request: AddTrackingPointRequest): TrackingActionResponse

    /** Historique complet des points de tracking d'une livraison. */
    @GET("resto_api/tracking/{deliveryId}")
    suspend fun getDeliveryTracking(@Path("deliveryId") deliveryId: Int): TrackingListResponse

    /** Dernière position connue pour une livraison (polling côté client, ~30s). */
    @GET("resto_api/tracking/{deliveryId}/latest")
    suspend fun getLatestTracking(@Path("deliveryId") deliveryId: Int): TrackingPointDto
}