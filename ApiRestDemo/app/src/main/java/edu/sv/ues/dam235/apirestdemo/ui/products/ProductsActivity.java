package edu.sv.ues.dam235.apirestdemo.ui.products;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import edu.sv.ues.dam235.apirestdemo.R;
import edu.sv.ues.dam235.apirestdemo.data.api.ApiClient;
import edu.sv.ues.dam235.apirestdemo.data.api.ApiResponse;
import edu.sv.ues.dam235.apirestdemo.data.api.ApiService;
import edu.sv.ues.dam235.apirestdemo.data.local.PreferencesHelper;
import edu.sv.ues.dam235.apirestdemo.data.model.Product;
import edu.sv.ues.dam235.apirestdemo.data.model.TokenResponse;
import edu.sv.ues.dam235.apirestdemo.ui.login.MainActivity;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProductsActivity extends AppCompatActivity implements ProductAdapter.OnProductActionListener {
    // Elementos UI
    private Button btnCerrarSesion, btnAddProduct;
    private EditText inputName;
    private CheckBox checkStatus;
    private RecyclerView recyclerView;
    Button btnSalir;

    // Adaptador y lista
    private ProductAdapter adapter;
    private List<Product> productList = new ArrayList<>();

    // Servicios y sesión
    private ApiService apiService;
    private PreferencesHelper preferences;
    private String token;

    // Estado de edición
    private Integer selectedId = null;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_products);

        initUI();
        initRetrofit();
        initPreferences();
        loadToken();
        loadProducts();
        initListeners();
    }

    private void initUI() {
        btnCerrarSesion = findViewById(R.id.btnCerrarSesion);
        inputName = findViewById(R.id.inputProductName);
        checkStatus = findViewById(R.id.checkProductStatus);
        btnAddProduct = findViewById(R.id.btnAddProduct);
        recyclerView = findViewById(R.id.recyclerProducts);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ProductAdapter(productList, this);
        recyclerView.setAdapter(adapter);
        btnSalir = findViewById(R.id.btnSAlir);
    }

    private void initRetrofit() {
        apiService = ApiClient.getClient().create(ApiService.class);
    }

    private void initPreferences() {
        preferences = new PreferencesHelper(this);
    }

    private void loadToken() {
        token = getIntent().getStringExtra("token");

        // Si no viene desde el intent, buscar en SharedPreferences
        if (token == null || token.isEmpty()) {
            token = preferences.getToken();
        }
    }

    private void initListeners() {
        btnCerrarSesion.setOnClickListener(v -> cerrarSesion());
        btnSalir.setOnClickListener(v -> salirSinCerrarSesion());
        btnAddProduct.setOnClickListener(v -> {
            if (selectedId == null) {
                createProduct();
            } else {
                updateProduct();
            }
        });
    }

    // CRUD de productos
    private void loadProducts() {
        Call<List<Product>> call = apiService.getProducts("Bearer " + token);
        call.enqueue(new Callback<List<Product>>() {
            @Override
            public void onResponse(Call<List<Product>> call, Response<List<Product>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    productList = response.body();
                    adapter.updateData(productList);
                } else {
                    Toast.makeText(ProductsActivity.this, "Error al cargar productos", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Product>> call, Throwable t) {
                Toast.makeText(ProductsActivity.this, "Error de conexión: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void createProduct() {
        String name = inputName.getText().toString().trim();
        boolean status = checkStatus.isChecked();

        if (name.isEmpty()) {
            inputName.setError("Ingrese un nombre válido");
            return;
        }

        Product product = new Product(0, name, status);
        Call<ApiResponse> call = apiService.createProduct("Bearer " + token, product);

        call.enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Toast.makeText(ProductsActivity.this, response.body().getMessage(), Toast.LENGTH_SHORT).show();
                    clearFields();
                    loadProducts();
                } else {
                    Toast.makeText(ProductsActivity.this, "Error al crear producto", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                Toast.makeText(ProductsActivity.this, "Error de conexión: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void updateProduct() {
        String name = inputName.getText().toString().trim();
        boolean status = checkStatus.isChecked();

        if (name.isEmpty()) {
            inputName.setError("Ingrese un nombre válido");
            return;
        }

        Product product = new Product(selectedId, name, status);
        Call<ApiResponse> call = apiService.updateProduct("Bearer " + token, selectedId, product);

        call.enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Toast.makeText(ProductsActivity.this, response.body().getMessage(), Toast.LENGTH_SHORT).show();
                    clearFields();
                    loadProducts();
                    selectedId = null;
                    btnAddProduct.setText("Agregar Producto");
                } else {
                    Toast.makeText(ProductsActivity.this, "Error al actualizar producto", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                Toast.makeText(ProductsActivity.this, "Error de conexión: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void deleteProduct(Product product) {
        new AlertDialog.Builder(this)
                .setTitle("Confirmar eliminación")
                .setMessage("¿Deseas eliminar el producto \"" + product.getName() + "\"?")
                .setPositiveButton("Sí", (dialog, which) -> {
                    Call<ApiResponse> call = apiService.deleteProduct("Bearer " + token, product.getCode());
                    call.enqueue(new Callback<ApiResponse>() {
                        @Override
                        public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                            if (response.isSuccessful() && response.body() != null) {
                                Toast.makeText(ProductsActivity.this, response.body().getMessage(), Toast.LENGTH_SHORT).show();
                                loadProducts();
                            } else {
                                Toast.makeText(ProductsActivity.this, "Error al eliminar producto", Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<ApiResponse> call, Throwable t) {
                            Toast.makeText(ProductsActivity.this, "Error de conexión: " + t.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    });
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    // Helpers
    private void clearFields() {
        inputName.setText("");
        checkStatus.setChecked(true);
    }

    @Override
    public void onEdit(Product product) {
        selectedId = product.getCode();
        inputName.setText(product.getName());
        checkStatus.setChecked(product.isStatus());
        btnAddProduct.setText("Actualizar Producto");
    }

    @Override
    public void onDelete(Product product) {
        deleteProduct(product);
    }



    private void cerrarSesion() {
        if (token == null || token.isEmpty()) {
            Toast.makeText(this, "No hay sesión activa", Toast.LENGTH_SHORT).show();
            return;
        }

        // Petición al endpoint logout
        String authHeader = "Bearer " + token;
        Call<TokenResponse> call = apiService.logout(authHeader);

        call.enqueue(new Callback<TokenResponse>() {
            @Override
            public void onResponse(Call<TokenResponse> call, Response<TokenResponse> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(ProductsActivity.this, "Sesión cerrada correctamente", Toast.LENGTH_SHORT).show();

                    // Limpia preferencias
                    preferences.clearAll();

                    // Regresa al login
                    Intent intent = new Intent(ProductsActivity.this, MainActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(ProductsActivity.this, "Error en cerrar sesión", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<TokenResponse> call, Throwable t) {
                Toast.makeText(ProductsActivity.this, "Error en conexión: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void salirSinCerrarSesion() {
        Intent intent = new Intent(ProductsActivity.this, MainActivity.class);
        // conserva el token
        intent.putExtra("token", token);
        startActivity(intent);
        finish();
    }
}
