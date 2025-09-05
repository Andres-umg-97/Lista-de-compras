package com.example.listadecompras;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.listadecompras.adapter.ShoppingItemAdapter;
import com.example.listadecompras.database.ShoppingItemDAO;
import com.example.listadecompras.model.ShoppingItem;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class ReportActivity extends AppCompatActivity {
    private ShoppingItemDAO dao;
    private RecyclerView recyclerView;
    private ShoppingItemAdapter adapter;
    private TextView textTotalItems, textPendingItems, textPurchasedItems;
    private Button btnSelectDate;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
    private String selectedDate = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report);

        initViews();
        setupToolbar();
        setupRecyclerView();
        setupDatePicker();

        dao = new ShoppingItemDAO(this);
        loadAllData();
    }

    private void initViews() {
        recyclerView = findViewById(R.id.recyclerViewReport);
        textTotalItems = findViewById(R.id.textTotalItems);
        textPendingItems = findViewById(R.id.textPendingItems);
        textPurchasedItems = findViewById(R.id.textPurchasedItems);
        btnSelectDate = findViewById(R.id.btnSelectDate);
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Reporte de Compras");
        }
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        // Inicializar con lista vacía primero, se cargará después
        adapter = new ShoppingItemAdapter(new ArrayList<>());
        recyclerView.setAdapter(adapter);
    }

    private void setupDatePicker() {
        btnSelectDate.setOnClickListener(v -> showDatePicker());
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    calendar.set(year, month, dayOfMonth);
                    selectedDate = dateFormat.format(calendar.getTime());
                    btnSelectDate.setText("Fecha: " + selectedDate);
                    loadDataByDate();
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        datePickerDialog.show();
    }

    private void loadAllData() {
        List<ShoppingItem> items = dao.getAllItems();
        updateReport(items);
        adapter.updateItems(items);
        btnSelectDate.setText("Seleccionar Fecha");
        selectedDate = "";
    }

    private void loadDataByDate() {
        if (!selectedDate.isEmpty()) {
            List<ShoppingItem> items = dao.getItemsByDate(selectedDate);
            updateReport(items);
            adapter.updateItems(items);
        }
    }

    private void updateReport(List<ShoppingItem> items) {
        int total = items.size();
        int pending = 0;
        int purchased = 0;

        for (ShoppingItem item : items) {
            if (item.isPurchased()) {
                purchased++;
            } else {
                pending++;
            }
        }

        textTotalItems.setText("Total de productos: " + total);
        textPendingItems.setText("Pendientes: " + pending);
        textPurchasedItems.setText("Comprados: " + purchased);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
