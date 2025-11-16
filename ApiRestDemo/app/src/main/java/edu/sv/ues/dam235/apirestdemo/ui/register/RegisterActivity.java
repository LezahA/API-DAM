package edu.sv.ues.dam235.apirestdemo.ui.register;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.gson.Gson;

import edu.sv.ues.dam235.apirestdemo.R;
import edu.sv.ues.dam235.apirestdemo.data.api.ApiClient;
import edu.sv.ues.dam235.apirestdemo.data.api.ApiResponse;
import edu.sv.ues.dam235.apirestdemo.data.api.ApiService;
import edu.sv.ues.dam235.apirestdemo.data.model.RegisterRequest;
import edu.sv.ues.dam235.apirestdemo.ui.login.MainActivity;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterActivity extends AppCompatActivity {
    // Elementos
    private EditText inputName, inputLastName, inputEmail, inputPassword, inputConfirmPassword;
    private Button btnCreateAccount;
    private ImageButton btnBack;
    private TextView textGoLogin;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        initUI();
        initRetrofit();
        initListeners();
    }

    private void initUI() {
        inputName = findViewById(R.id.inputNombre);
        inputLastName = findViewById(R.id.inputApellido);
        inputEmail = findViewById(R.id.inputEmail);
        inputPassword = findViewById(R.id.inputPassword);
        inputConfirmPassword = findViewById(R.id.inputConfirmPassword);
        btnCreateAccount = findViewById(R.id.btnCreateAccount);
        btnBack = findViewById(R.id.btnBack);
        textGoLogin = findViewById(R.id.textGoLogin);
    }

    private void initRetrofit() {
        apiService = ApiClient.getClient().create(ApiService.class);
    }

    private void initListeners() {
        btnCreateAccount.setOnClickListener(v -> attemptRegister());
        btnBack.setOnClickListener(v -> finish());
        textGoLogin.setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            startActivity(intent);
            finish();
        });
    }

    private void attemptRegister() {
        String name = inputName.getText().toString().trim();
        String lastName = inputLastName.getText().toString().trim();
        String email = inputEmail.getText().toString().trim();
        String password = inputPassword.getText().toString().trim();
        String confirmPassword = inputConfirmPassword.getText().toString().trim();

        // Validaciones
        if (name.length() < 3) {
            inputName.setError("El nombre debe tener al menos 3 letras");
            inputName.requestFocus();
            return;
        }

        if (lastName.length() < 3) {
            inputLastName.setError("El apellido debe tener al menos 3 letras");
            inputLastName.requestFocus();
            return;
        }

        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            inputEmail.setError("Correo electrónico inválido");
            inputEmail.requestFocus();
            return;
        }

        if (password.length() < 6) {
            inputPassword.setError("La contraseña debe tener al menos 6 caracteres");
            inputPassword.requestFocus();
            return;
        }

        if (!password.equals(confirmPassword)) {
            inputConfirmPassword.setError("Las contraseñas no coinciden");
            inputConfirmPassword.requestFocus();
            return;
        }

        // Envia la solicitud
        sendRegisterRequest(name, lastName, email, password);
    }

    // Solicitud de registro
    private void sendRegisterRequest(String name, String lastName, String email, String password) {
        RegisterRequest request = new RegisterRequest(name, lastName, email, password);

        Gson gson = new Gson();
        System.out.println("➡ JSON enviado: " + gson.toJson(request));

        Call<ApiResponse> call = apiService.register(request);

        call.enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    String message = response.body().getMessage();
                    Toast.makeText(RegisterActivity.this, message, Toast.LENGTH_SHORT).show();

                    if (message.toLowerCase().contains("exitos")) {
                        startActivity(new Intent(RegisterActivity.this, MainActivity.class));
                        finish();
                    }
                } else {
                    try {
                        // Leer el cuerpo de error como texto
                        String errorJson = response.errorBody() != null ? response.errorBody().string() : "{}";
                        System.out.println("➡ Error JSON recibido: " + errorJson);

                        // Convertir el JSON de error a objeto
                        Gson gson = new Gson();
                        ApiResponse errorResponse = gson.fromJson(errorJson, ApiResponse.class);
                        String errorMsg = errorResponse != null ? errorResponse.getMessage() : "Error desconocido";

                        // Manejo según el mensaje
                        if (errorMsg.equalsIgnoreCase("El usuario ya está registrado con ese correo.")) {
                            Toast.makeText(RegisterActivity.this, "Este correo ya existe, intenta con otro.", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(RegisterActivity.this, errorMsg, Toast.LENGTH_SHORT).show();
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(RegisterActivity.this, "Error al procesar la respuesta.", Toast.LENGTH_SHORT).show();
                    }
                }
            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                Toast.makeText(RegisterActivity.this, "Error de conexión: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}
