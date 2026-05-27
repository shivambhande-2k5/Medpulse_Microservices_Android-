package com.shivam.medpulsespringboot.Api;

import com.shivam.medpulsespringboot.Models.Patient;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;

public interface PatientApi {

    @POST("patient/create")
    Call<Patient> registerPatient(@Body Patient patient);

    @GET("patient/getByEmail/{email}")
    Call<Patient> getPatientByEmail(@Path("email") String email);

    @GET("patient/{patientId}/validate")
    Call<Boolean> validatePatient(@Path("patientId") String patientId);
}