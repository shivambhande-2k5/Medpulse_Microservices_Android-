package com.shivam.medpulsespringboot;

import com.shivam.medpulsespringboot.Api.CaregiverApi;
import com.shivam.medpulsespringboot.Api.MedicineApi;
import com.shivam.medpulsespringboot.Api.PatientApi;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {

    private static final String BASE_URL_PATEINT = "http://10.218.169.250:8081/";
    private static final String BASE_URL_CAREGIVER =  "http://10.218.169.250:8082/" ;
    private static final String BASE_URL_MEDICINE = "http://10.218.169.250:8083/";

    private static MedicineApi medicineApi;
    private static PatientApi patientApi;
    private static CaregiverApi caregiverApi;

    private static OkHttpClient getClient() {
        HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
        logging.setLevel(HttpLoggingInterceptor.Level.BODY); // Isse pura JSON Logcat mein dikhega
        return new OkHttpClient.Builder()
                .addInterceptor(logging)
                .build();
    }

    public static MedicineApi getMedicineService(){
        if (medicineApi == null){
            medicineApi = new Retrofit.Builder()
                    .baseUrl(BASE_URL_MEDICINE)
                    .client(getClient())
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()
                    .create(MedicineApi.class);
        }
        return medicineApi;
    }

    public static PatientApi getPatientService(){
        if (patientApi == null){
            patientApi = new Retrofit.Builder()
                    .baseUrl(BASE_URL_PATEINT)
                    .client(getClient())
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()
                    .create(PatientApi.class);
        }
        return patientApi;
    }

    public static CaregiverApi getCaregiverService(){
        if (caregiverApi == null){
            caregiverApi = new Retrofit.Builder()
                    .baseUrl(BASE_URL_CAREGIVER)
                    .client(getClient())
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()
                    .create(CaregiverApi.class);
        }
        return caregiverApi;
    }}
