package com.example.listadecompras;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.listadecompras.adapter.ShoppingItemAdapter;
import com.example.listadecompras.database.ShoppingItemDAO;
import com.example.listadecompras.model.ShoppingItem;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity implements ShoppingItemAdapter.OnItemClickListener {
    private ShoppingItemDAO dao;
    private RecyclerView recyclerView;
    private ShoppingItemAdapter adapter;
    private TextView textEmptyList;
    private FloatingActionButton fabAdd;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        initViews();
        setupToolbar();
        setupRecyclerView();
        setupClickListeners();
        setupWindowInsets();

        dao = new ShoppingItemDAO(this);
        loadAllItems();
    }

    private void initViews() {
        recyclerView = findViewById(R.id.recyclerView);
        textEmptyList = findViewById(R.id.textEmptyList);
        fabAdd = findViewById(R.id.fabAdd);
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        // Inicializar con lista vacía primero, se cargará después
        adapter = new ShoppingItemAdapter(new ArrayList<>());
        adapter.setOnItemClickListener(this);
        recyclerView.setAdapter(adapter);
    }

    private void setupClickListeners() {
        fabAdd.setOnClickListener(v -> showAddProductDialog());

        findViewById(R.id.btnFilterAll).setOnClickListener(v -> loadAllItems());
        findViewById(R.id.btnFilterPending).setOnClickListener(v -> loadItemsByStatus("pendiente"));
        findViewById(R.id.btnFilterPurchased).setOnClickListener(v -> loadItemsByStatus("comprado"));
        findViewById(R.id.btnFilterDate).setOnClickListener(v -> showDateFilterDialog());
    }

    private void setupWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void showAddProductDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_product, null);
        TextInputEditText editTextProductName = dialogView.findViewById(R.id.editTextProductName);

        new AlertDialog.Builder(this)
                .setView(dialogView)
                .setPositiveButton("Agregar", (dialog, which) -> {
                    String productName = editTextProductName.getText().toString().trim();
                    if (!productName.isEmpty()) {
                        ShoppingItem item = new ShoppingItem(productName);
                        dao.insertItem(item);
                        loadAllItems();
                        Toast.makeText(this, "Producto agregado", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Ingrese un nombre válido", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void showDateFilterDialog() {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    calendar.set(year, month, dayOfMonth);
                    String selectedDate = dateFormat.format(calendar.getTime());
                    loadItemsByDate(selectedDate);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        datePickerDialog.show();
    }

    private void loadAllItems() {
        List<ShoppingItem> items = dao.getAllItems();
        updateList(items);
    }

    private void loadItemsByStatus(String status) {
        List<ShoppingItem> items = dao.getItemsByStatus(status);
        updateList(items);
    }

    private void loadItemsByDate(String date) {
        List<ShoppingItem> items = dao.getItemsByDate(date);
        updateList(items);
    }

    private void updateList(List<ShoppingItem> items) {
        adapter.updateItems(items);
        if (items.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            textEmptyList.setVisibility(View.VISIBLE);
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            textEmptyList.setVisibility(View.GONE);
        }
    }

    @Override
    public void onItemClick(ShoppingItem item) {
        // Funcionalidad adicional si se necesita
    }

    @Override
    public void onItemStatusChanged(ShoppingItem item, boolean isChecked) {
        item.setStatus(isChecked ? "comprado" : "pendiente");
        dao.updateItem(item);
        Toast.makeText(this, isChecked ? "Producto comprado" : "Producto pendiente", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onItemLongClick(ShoppingItem item) {
        showDeleteConfirmationDialog(item);
    }

    private void showDeleteConfirmationDialog(ShoppingItem item) {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar producto")
                .setMessage("¿Está seguro que desea eliminar '" + item.getProductName() + "'?")
                .setIcon(android.R.drawable.ic_dialog_alert)
                .setPositiveButton("Eliminar", (dialog, which) -> {
                    dao.deleteItem(item.getId());
                    loadAllItems();
                    Toast.makeText(this, "Producto eliminado: " + item.getProductName(), Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancelar", null)
                .setCancelable(true)
                .show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_report) {
            startActivity(new Intent(this, ReportActivity.class));
            return true;
        } else if (item.getItemId() == R.id.action_clear_purchased) {
            showClearPurchasedDialog();
            return true;
        } else if (item.getItemId() == R.id.action_clear_all) {
            showClearAllDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showClearPurchasedDialog() {
        int purchasedCount = dao.getPurchasedItemsCount();
        if (purchasedCount == 0) {
            Toast.makeText(this, "No hay productos comprados para eliminar", Toast.LENGTH_SHORT).show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Eliminar productos comprados")
                .setMessage("¿Está seguro que desea eliminar todos los productos comprados? (" + purchasedCount + " productos)")
                .setIcon(android.R.drawable.ic_dialog_alert)
                .setPositiveButton("Eliminar", (dialog, which) -> {
                    dao.deleteAllPurchasedItems();
                    loadAllItems();
                    Toast.makeText(this, "Eliminados " + purchasedCount + " productos comprados", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancelar", null)
                .setCancelable(true)
                .show();
    }

    private void showClearAllDialog() {
        List<ShoppingItem> allItems = dao.getAllItems();
        if (allItems.isEmpty()) {
            Toast.makeText(this, "No hay productos para eliminar", Toast.LENGTH_SHORT).show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Eliminar toda la lista")
                .setMessage("¿Está seguro que desea eliminar TODOS los productos de la lista? (" + allItems.size() + " productos)\n\nEsta acción no se puede deshacer.")
                .setIcon(android.R.drawable.ic_dialog_alert)
                .setPositiveButton("Eliminar Todo", (dialog, which) -> {
                    int totalCount = allItems.size();
                    dao.deleteAllItems();
                    loadAllItems();
                    Toast.makeText(this, "Eliminados " + totalCount + " productos", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancelar", null)
                .setCancelable(true)
                .show();
    }
}