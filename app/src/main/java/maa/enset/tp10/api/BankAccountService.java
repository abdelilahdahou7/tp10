package maa.enset.tp10.api;

import maa.enset.tp10.model.Compte;
import maa.enset.tp10.model.CompteList;
import maa.enset.tp10.model.CompteResponse;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface BankAccountService {
    @GET("api/comptes")
    @Headers("Accept: application/json")
    Call<List<Compte>> getAllComptesJson();

    @GET("api/comptes")
    @Headers("Accept: application/xml")
    Call<CompteList> getAllComptesXml();

    @POST("api/comptes")
    Call<Compte> addCompte(@Body Compte compte);

    @PUT("api/comptes/{id}")
    Call<Compte> updateCompte(@Path("id") Long id, @Body Compte compte);

    @DELETE("api/comptes/{id}")
    Call<Void> deleteCompte(@Path("id") Long id);
}
