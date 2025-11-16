package edu.sv.ues.dam235.apirestdemo.ui.login;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import edu.sv.ues.dam235.apirestdemo.R;
import edu.sv.ues.dam235.apirestdemo.data.api.ApiClient;
import edu.sv.ues.dam235.apirestdemo.data.api.ApiService;
import edu.sv.ues.dam235.apirestdemo.data.local.PreferencesHelper;
import edu.sv.ues.dam235.apirestdemo.data.model.LoginRequest;
import edu.sv.ues.dam235.apirestdemo.data.model.TokenResponse;
import edu.sv.ues.dam235.apirestdemo.ui.products.ProductsActivity;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {
    // Elementos
    private EditText inputEmail, inputPassword;
    private CheckBox checkRememberMe;
    private Button btnLogin;
    private TextView textGoRegister;
    private ApiService apiService;
    private PreferencesHelper preferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        preferences = new PreferencesHelper(this);
        initUI();
        initRetrofit();
        // Autocompletar si hay datos en sharedpreferences
        checkSavedLogin();

        initListeners();
    }

    // Inicializa los componentes
    private void initUI() {
        inputEmail = findViewById(R.id.inputEmail);
        inputPassword = findViewById(R.id.inputPassword);
        checkRememberMe = findViewById(R.id.checkRememberMe);
        btnLogin = findViewById(R.id.btnLogin);
        textGoRegister = findViewById(R.id.textGoRegister);
    }

    //  Cliente de retrofit
    private void initRetrofit() {
        apiService = ApiClient.getClient().create(ApiService.class);
    }

    // Configura eventos o listeners
    private void initListeners() {
        btnLogin.setOnClickListener(v -> attemptLogin());

        textGoRegister.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, edu.sv.ues.dam235.apirestdemo.ui.register.RegisterActivity.class);
            startActivity(intent);
        });
    }

    // Completar datos si hay shared preferences
    private void checkSavedLogin() {
        if (preferences != null && preferences.isRemembered()) {
            inputEmail.setText(preferences.getEmail());
            inputPassword.setText(preferences.getPassword());
            checkRememberMe.setChecked(true);
        }
    }

    private void attemptLogin() {
        String email = inputEmail.getText().toString().trim();
        String password = inputPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Rellena todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        LoginRequest request = new LoginRequest(email, password);
        Call<TokenResponse> call = apiService.login(request);

        call.enqueue(new Callback<TokenResponse>() {
            @Override
            public void onResponse(Call<TokenResponse> call, Response<TokenResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    // Se guarda el token
                    String token = response.body().getToken();

                    if (preferences == null) {
                        preferences = new PreferencesHelper(MainActivity.this);
                    }

                    // Guardar token y datos si Recordarme está true
                    if (checkRememberMe.isChecked()) {
                        preferences.saveLoginData(email, password, true);
                        preferences.saveToken(token);
                    } else {
                        preferences.clearAll();
                    }

                    Toast.makeText(MainActivity.this, "Inicio de sesión exitoso", Toast.LENGTH_SHORT).show();
                    goToProducts(token);
                } else {
                    Toast.makeText(MainActivity.this, "las Credenciales son incorrectas", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<TokenResponse> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Error en la conexión: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void goToProducts(String token) {
        Intent intent = new Intent(MainActivity.this, ProductsActivity.class);
        intent.putExtra("token", token);
        startActivity(intent);
        finish();
    }
}