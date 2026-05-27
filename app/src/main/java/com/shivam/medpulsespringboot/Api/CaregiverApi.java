package com.shivam.medpulsespringboot.Api;

import com.shivam.medpulsespringboot.Models.Caregiver;
import com.shivam.medpulsespringboot.Models.ConnectPatientRequest;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface CaregiverApi {

    @POST("caregiver/create")
    Call<Caregiver> registerCaregiver(@Body Caregiver caregiver);

    @GET("caregiver/getByEmail/{email}")
    Call<Caregiver> getCaregiverByEmail(@Path("email") String email);

    @POST("caregiver/connect")
    Call<Caregiver> connectPatient(@Body ConnectPatientRequest request);

    @GET("caregiver/byPatient/{patientId}")
    Call<List<Caregiver>> getCaregiversByPatientId(@Path("patientId") String patientId);

    @POST("caregiver/notify")
    Call<Void> notifyCaregiver(
            @retrofit2.http.Query("patientId") String patientId,
            @retrofit2.http.Query("action") String action,
            @retrofit2.http.Query("medicineName") String medicineName
    );

    @PUT("caregiver/update-token")
    Call<Void> updateCaregiverToken(
            @retrofit2.http.Query("email") String email,
            @retrofit2.http.Query("token") String token
    );


}