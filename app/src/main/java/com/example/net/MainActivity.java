package com.example.net;

import android.os.Bundle;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.widget.Toast;
import com.example.net.data.repository.ProductRepositoryImpl;
import com.example.net.domain.repository.ProductRepository;
import com.example.net.domain.usecase.GetProductsUseCase;
import com.example.net.domain.usecase.SearchProductsUseCase;
import com.example.net.ui.adapter.ProductAdapter;
import java.util.ArrayList;
import java.util.List;
import android.app.AlertDialog;
import android.app.Dialog;
import android.view.LayoutInflater;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import com.example.net.domain.model.Producto;
import com.example.net.domain.usecase.AddProductUseCase;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import android.text.Editable;
import android.text.TextWatcher;
import com.example.net.domain.usecase.UpdateProductUseCase;
import com.example.net.domain.usecase.DeleteProductUseCase;
import android.view.Menu;
import android.view.MenuItem;

public class MainActivity extends AppCompatActivity implements ProductAdapter.OnProductClickListener {

    private RecyclerView recyclerViewProductos;
    private ProductAdapter adapter;
    private FloatingActionButton fabAgregar;
    private TextInputEditText editTextSearch;
    
    private GetProductsUseCase getProductsUseCase;
    private AddProductUseCase addProductUseCase;
    private UpdateProductUseCase updateProductUseCase;
    private DeleteProductUseCase deleteProductUseCase;
    private SearchProductsUseCase searchProductsUseCase;
    
    private List<Producto> todosLosProductos;
    
    private Producto productoEditando;
    private Dialog dialogActual;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        
        inicializarComponentes();
        inicializarUseCases();
        configurarRecyclerView();
        configurarBuscador();
        configurarFAB();
        
        cargarProductos();

    }

    private void inicializarComponentes() {
        recyclerViewProductos = findViewById(R.id.recyclerViewProductos);
        fabAgregar = findViewById(R.id.fabAgregar);
        editTextSearch = findViewById(R.id.editTextSearch);
        todosLosProductos = new ArrayList<>();
    }

    private void inicializarUseCases() {
        ProductRepository repository = new ProductRepositoryImpl();
        
        getProductsUseCase = new GetProductsUseCase(repository);
        
        addProductUseCase = new AddProductUseCase(repository);
        
        updateProductUseCase = new UpdateProductUseCase(repository);
        
        deleteProductUseCase = new DeleteProductUseCase(repository);
        
        searchProductsUseCase = new SearchProductsUseCase(repository);
    }

    private void configurarRecyclerView() {
        adapter = new ProductAdapter(this);
        recyclerViewProductos.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewProductos.setAdapter(adapter);
    }

    private void configurarBuscador() {
        editTextSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.filtrar(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void configurarFAB() {
        fabAgregar.setOnClickListener(v -> {
            mostrarDialogoProducto(null);
        });
    }

    private void cargarProductos() {
        getProductsUseCase.execute()
                .addOnSuccessListener(productos -> {
                    todosLosProductos = productos;
                    adapter.setProductos(productos);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error al cargar productos: " + e.getMessage(), 
                            Toast.LENGTH_SHORT).show();
                });
    }


    private void mostrarDialogoProducto(Producto producto) {
        productoEditando = producto;
        
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        android.view.View view = LayoutInflater.from(this).inflate(R.layout.dialog_producto, null);
        builder.setView(view);
        
        TextInputEditText editTextNombre = view.findViewById(R.id.editTextNombre);
        AutoCompleteTextView autoCompleteCategoria = view.findViewById(R.id.autoCompleteCategoria);
        TextInputEditText editTextCantidad = view.findViewById(R.id.editTextCantidad);
        Button buttonGuardar = view.findViewById(R.id.buttonGuardar);
        Button buttonCancelar = view.findViewById(R.id.buttonCancelar);
        
        String[] categorias = {

                Producto.Categoria.ROUTER.getDisplayName(),
                Producto.Categoria.SWITCH.getDisplayName(),
                Producto.Categoria.SERVIDOR.getDisplayName()
        };
        ArrayAdapter<String> categoriaAdapter = new ArrayAdapter<>(this, 
                android.R.layout.simple_dropdown_item_1line, categorias);
        autoCompleteCategoria.setAdapter(categoriaAdapter);
        
        if (producto != null) {
            builder.setTitle(getString(R.string.editar_producto));
            editTextNombre.setText(producto.getNombre());
            autoCompleteCategoria.setText(producto.getCategoria().getDisplayName(), false);
            editTextCantidad.setText(String.valueOf(producto.getCantidad()));
        } else {
            builder.setTitle(getString(R.string.agregar_producto));
        }
        
        dialogActual = builder.create();
        
        buttonGuardar.setOnClickListener(v -> {
            String nombre = editTextNombre.getText().toString().trim();
            String categoriaStr = autoCompleteCategoria.getText().toString().trim();
            String cantidadStr = editTextCantidad.getText().toString().trim();
            
            if (nombre.isEmpty() || categoriaStr.isEmpty() || cantidadStr.isEmpty()) {
                Toast.makeText(this, getString(R.string.campos_requeridos), Toast.LENGTH_SHORT).show();
                return;
            }
            
            try {
                Producto.Categoria categoria = Producto.Categoria.fromString(categoriaStr);
                int cantidad = Integer.parseInt(cantidadStr);
                
                guardarProducto(nombre, categoria, cantidad, dialogActual);
                
            } catch (NumberFormatException e) {
                Toast.makeText(this, "La cantidad debe ser un número válido", Toast.LENGTH_SHORT).show();
            } catch (IllegalArgumentException e) {
                Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
        
        buttonCancelar.setOnClickListener(v -> dialogActual.dismiss());
        
        dialogActual.show();
    }

    private void guardarProducto(String nombre, Producto.Categoria categoria, int cantidad, Dialog dialog) {
        if (productoEditando != null) {
            productoEditando.setNombre(nombre);
            productoEditando.setCategoria(categoria);
            productoEditando.setCantidad(cantidad);
            
            updateProductUseCase.execute(productoEditando)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, getString(R.string.producto_actualizado), 
                                Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                        cargarProductos();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Error al actualizar: " + e.getMessage(), 
                                Toast.LENGTH_SHORT).show();
                    });
        } else {
            Producto nuevoProducto = new Producto(nombre, categoria, cantidad);
            addProductUseCase.execute(nuevoProducto)
                    .addOnSuccessListener(id -> {
                        Toast.makeText(this, getString(R.string.producto_agregado), 
                                Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                        cargarProductos();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Error al agregar: " + e.getMessage(), 
                                Toast.LENGTH_SHORT).show();
                    });
        }
    }

    @Override
    public void onEditClick(Producto producto) {
        mostrarDialogoProducto(producto);
    }

    @Override
    public void onDeleteClick(Producto producto) {
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.eliminar))
                .setMessage(getString(R.string.confirmar_eliminacion))
                .setPositiveButton(getString(R.string.si), (dialog, which) -> {
                    deleteProductUseCase.execute(producto.getId())
                            .addOnSuccessListener(aVoid -> {
                                Toast.makeText(this, getString(R.string.producto_eliminado), 
                                        Toast.LENGTH_SHORT).show();
                                cargarProductos();
                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(this, "Error al eliminar: " + e.getMessage(), 
                                        Toast.LENGTH_SHORT).show();
                            });
                })
                .setNegativeButton(getString(R.string.no), null)
                .show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_refresh) {
            cargarProductos();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
