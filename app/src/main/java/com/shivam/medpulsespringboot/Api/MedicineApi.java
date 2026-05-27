package com.shivam.medpulsespringboot.Api;

import com.shivam.medpulsespringboot.Models.DailyReport;
import com.shivam.medpulsespringboot.Models.Medicine;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface MedicineApi {
    @POST("medicine/add")
    Call<Medicine> addMedicine(@Body Medicine medicine);

    @GET("medicine/get/{patientId}")
    Call<List<Medicine>> getMedicinesByPatientId(@Path("patientId") String patientId);

    @DELETE("medicine/delete/{patientId}/{medicineId}")
    Call<Void> deleteMedicine(
            @Path("patientId") String patientId,
            @Path("medicineId") String medicineId
    );

    @PUT("medicine/status/{patientId}/{medicineId}/{status}")
    Call<Medicine> updateMedicineStatus(
            @Path("patientId") String patientId,
            @Path("medicineId") String medicineId,
            @Path("status") String status
    );

    @GET("medicine/report/last7/{patientId}")
    Call<List<DailyReport>> getLast7DaysReport(@Path("patientId") String patientId);
}
