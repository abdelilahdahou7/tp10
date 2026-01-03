package maa.enset.tp10;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import maa.enset.tp10.adapter.ComptesAdapter;
import maa.enset.tp10.api.BankAccountService;
import maa.enset.tp10.model.Compte;
import maa.enset.tp10.model.CompteList;
import maa.enset.tp10.model.CompteResponse;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.converter.simplexml.SimpleXmlConverterFactory;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";

    private RecyclerView recyclerView;
    private ComptesAdapter adapter;
    private BankAccountService bankAccountService;
    private List<Compte> compteList = new ArrayList<>();
    private boolean useJson = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        RadioGroup radioGroup = findViewById(R.id.radioGroup);
        radioGroup.setOnCheckedChangeListener((group, checkedId) -> {
            useJson = checkedId == R.id.jsonRadioButton;
            setupRetrofit();
            fetchComptes();
        });

        setupRetrofit();

        adapter = new ComptesAdapter(compteList, new ComptesAdapter.OnItemClickListener() {
            @Override
            public void onEditClick(Compte compte) {
                showAddEditDialog(compte);
            }

            @Override
            public void onDeleteClick(Compte compte) {
                deleteCompte(compte);
            }
        });
        recyclerView.setAdapter(adapter);

        Button addButton = findViewById(R.id.addButton);
        addButton.setOnClickListener(v -> showAddEditDialog(null));

        fetchComptes();
    }

    private void setupRetrofit() {
        okhttp3.logging.HttpLoggingInterceptor logging = new okhttp3.logging.HttpLoggingInterceptor();
        logging.setLevel(okhttp3.logging.HttpLoggingInterceptor.Level.BODY);
        okhttp3.OkHttpClient client = new okhttp3.OkHttpClient.Builder()
                .addInterceptor(logging)
                .build();

        Retrofit.Builder builder = new Retrofit.Builder()
                .baseUrl("http://10.0.2.2:8080/")
                .client(client);

        if (useJson) {
            builder.addConverterFactory(GsonConverterFactory.create());
        } else {
            builder.addConverterFactory(SimpleXmlConverterFactory.create());
        }

        Retrofit retrofit = builder.build();
        bankAccountService = retrofit.create(BankAccountService.class);
    }

    private void fetchComptes() {
        if (useJson) {
            bankAccountService.getAllComptesJson().enqueue(new Callback<List<Compte>>() {
                @Override
                public void onResponse(Call<List<Compte>> call, Response<List<Compte>> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        updateCompteList(response.body());
                    } else {
                        handleApiError(response, "Failed to load accounts");
                    }
                }

                @Override
                public void onFailure(Call<List<Compte>> call, Throwable t) {
                    handleNetworkError(t, "Error fetching accounts");
                }
            });
        } else {
            bankAccountService.getAllComptesXml().enqueue(new Callback<CompteList>() {
                @Override
                public void onResponse(Call<CompteList> call, Response<CompteList> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        updateCompteList(response.body().getComptes());
                    } else {
                        handleApiError(response, "Failed to load accounts");
                    }
                }

                @Override
                public void onFailure(Call<CompteList> call, Throwable t) {
                    handleNetworkError(t, "Error fetching accounts");
                }
            });
        }
    }

    private void updateCompteList(List<Compte> newComptes) {
        compteList.clear();
        if (newComptes != null) {
            compteList.addAll(newComptes);
        }
        adapter.notifyDataSetChanged();
    }

    private void showAddEditDialog(Compte compte) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_add_edit, null);
        builder.setView(dialogView);

        TextView dialogTitle = dialogView.findViewById(R.id.dialogTitle);
        EditText soldeEditText = dialogView.findViewById(R.id.soldeEditText);
        RadioGroup typeRadioGroup = dialogView.findViewById(R.id.typeRadioGroup);
        RadioButton courantRadioButton = dialogView.findViewById(R.id.courantRadioButton);
        RadioButton epargneRadioButton = dialogView.findViewById(R.id.epargneRadioButton);
        Button cancelButton = dialogView.findViewById(R.id.cancelButton);
        Button confirmButton = dialogView.findViewById(R.id.confirmButton);

        if (compte != null) {
            dialogTitle.setText("Modifier un compte");
            confirmButton.setText("Modifier");
            soldeEditText.setText(String.valueOf(compte.getSolde()));
            if ("COURANT".equals(compte.getType())) {
                courantRadioButton.setChecked(true);
            } else {
                epargneRadioButton.setChecked(true);
            }
        } else {
            dialogTitle.setText("Ajouter un compte");
            confirmButton.setText("Ajouter");
        }

        AlertDialog dialog = builder.create();

        cancelButton.setOnClickListener(v -> dialog.dismiss());
        confirmButton.setOnClickListener(v -> {
            String soldeStr = soldeEditText.getText().toString();
            if (soldeStr.isEmpty()) {
                Toast.makeText(this, "Solde is required", Toast.LENGTH_SHORT).show();
                return;
            }

            double solde = Double.parseDouble(soldeStr);
            String type = courantRadioButton.isChecked() ? "COURANT" : "EPARGNE";

            if (compte != null) {
                Compte updatedCompte = new Compte(compte.getId(), solde, type, compte.getCurrency(),
                        compte.getCreatedAt());
                updateCompte(updatedCompte);
            } else {
                Compte newCompte = new Compte(null, solde, type, "MAD", new Date());
                addCompte(newCompte);
            }
            dialog.dismiss();
        });

        dialog.show();
    }

    private void delayedFetch() {
        new Handler(Looper.getMainLooper()).postDelayed(this::fetchComptes, 500);
    }

    private void addCompte(Compte compte) {
        bankAccountService.addCompte(compte).enqueue(new Callback<Compte>() {
            @Override
            public void onResponse(Call<Compte> call, Response<Compte> response) {
                if (response.isSuccessful()) {
                    delayedFetch();
                    Toast.makeText(MainActivity.this, "Compte added", Toast.LENGTH_SHORT).show();
                } else {
                    handleApiError(response, "Failed to add account");
                }
            }

            @Override
            public void onFailure(Call<Compte> call, Throwable t) {
                handleNetworkError(t, "Error adding account");
            }
        });
    }

    private void updateCompte(Compte compte) {
        bankAccountService.updateCompte(compte.getId(), compte).enqueue(new Callback<Compte>() {
            @Override
            public void onResponse(Call<Compte> call, Response<Compte> response) {
                if (response.isSuccessful()) {
                    delayedFetch();
                    Toast.makeText(MainActivity.this, "Compte updated", Toast.LENGTH_SHORT).show();
                } else {
                    handleApiError(response, "Failed to update account");
                }
            }

            @Override
            public void onFailure(Call<Compte> call, Throwable t) {
                handleNetworkError(t, "Error updating account");
            }
        });
    }

    private void deleteCompte(Compte compte) {
        if (compte.getId() == null)
            return;

        bankAccountService.deleteCompte(compte.getId()).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    delayedFetch();
                    Toast.makeText(MainActivity.this, "Compte deleted", Toast.LENGTH_SHORT).show();
                } else {
                    handleApiError(response, "Failed to delete account");
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                handleNetworkError(t, "Error deleting account");
            }
        });
    }

    private void handleApiError(Response<?> response, String message) {
        String errorMessage = message;
        if (response.errorBody() != null) {
            try {
                errorMessage += "\nError: " + response.code() + " " + response.errorBody().string();
            } catch (IOException e) {
                Log.e(TAG, "Error parsing error body", e);
            }
        }
        Toast.makeText(this, errorMessage, Toast.LENGTH_LONG).show();
    }

    private void handleNetworkError(Throwable t, String message) {
        Log.e(TAG, message, t);
        Toast.makeText(this, message + ": " + t.getMessage(), Toast.LENGTH_LONG).show();
    }
}
