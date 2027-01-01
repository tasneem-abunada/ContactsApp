package com.example.contactsapp;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.contactsapp.adapter.ContactAdapter;
import com.example.contactsapp.data.Contact;
import com.example.contactsapp.utils.PrefsManager;
import com.example.contactsapp.viewmodel.ContactViewModel;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class MainActivity extends AppCompatActivity {

    public static final String EXTRA_CONTACT_ID = "extra_contact_id";

    private ContactViewModel contactViewModel;
    private ContactAdapter adapter;
    private PrefsManager prefsManager;

    private RecyclerView recyclerView;
    private MaterialButton btnToggleLayout;
    private EditText etSearch;
    private TextView tvEmpty;

    private boolean isGridMode = false;
    private List<Contact> fullContactList = new ArrayList<>();

    private final int[] avatarColors = {
            Color.parseColor("#3F51B5"),
            Color.parseColor("#009688"),
            Color.parseColor("#FF5722"),
            Color.parseColor("#9C27B0"),
            Color.parseColor("#2196F3"),
            Color.parseColor("#E91E63"),
            Color.parseColor("#607D8B")
    };

    private final String[] categories = {"Work", "Family", "Friends", "Study", "Other"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        prefsManager = new PrefsManager(this);
        isGridMode = prefsManager.isGridLayout();

        initViews();
        setupRecyclerView();
        setupViewModel();
        setupListeners();
        setupSwipeToDelete();
    }

    private void initViews() {
        recyclerView = findViewById(R.id.recyclerView);
        btnToggleLayout = findViewById(R.id.btnToggleLayout);
        etSearch = findViewById(R.id.etSearch);
        tvEmpty = findViewById(R.id.tvEmpty);
    }

    private void setupRecyclerView() {
        adapter = new ContactAdapter(contact -> {
            // Explicit Intent للانتقال إلى شاشة التفاصيل مع تمرير الـ ID
            Intent intent = new Intent(MainActivity.this, DetailsActivity.class);
            intent.putExtra(EXTRA_CONTACT_ID, contact.getId());
            startActivity(intent);
        });

        recyclerView.setAdapter(adapter);
        applyLayoutManager();
    }

    private void applyLayoutManager() {
        if (isGridMode) {
            recyclerView.setLayoutManager(new GridLayoutManager(this, 2));
            btnToggleLayout.setText("Linear");
        } else {
            recyclerView.setLayoutManager(new LinearLayoutManager(this));
            btnToggleLayout.setText("Grid");
        }
        adapter.setGridMode(isGridMode);
    }

    private void setupViewModel() {
        contactViewModel = new ViewModelProvider(this).get(ContactViewModel.class);
        contactViewModel.getAllContacts().observe(this, contacts -> {
            fullContactList = contacts != null ? contacts : new ArrayList<>();
            filterContacts(etSearch.getText().toString());
        });
    }

    private void setupListeners() {
        btnToggleLayout.setOnClickListener(v -> {
            isGridMode = !isGridMode;
            prefsManager.setGridLayout(isGridMode);
            applyLayoutManager();
            Toast.makeText(this, isGridMode ? "Switched to Grid view" : "Switched to Linear view", Toast.LENGTH_SHORT).show();
        });

        FloatingActionButton fabAdd = findViewById(R.id.fabAdd);
        fabAdd.setOnClickListener(v -> showAddContactDialog());

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterContacts(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void filterContacts(String query) {
        String lowerQuery = query.trim().toLowerCase();
        List<Contact> filtered = new ArrayList<>();

        if (lowerQuery.isEmpty()) {
            filtered.addAll(fullContactList);
        } else {
            for (Contact contact : fullContactList) {
                if (contact.getName().toLowerCase().contains(lowerQuery)
                        || contact.getPhone().toLowerCase().contains(lowerQuery)) {
                    filtered.add(contact);
                }
            }
        }

        adapter.setContacts(filtered);
        tvEmpty.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void setupSwipeToDelete() {
        new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0,
                ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView,
                                  @NonNull RecyclerView.ViewHolder viewHolder,
                                  @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getAdapterPosition();
                Contact deleted = adapter.getContactAt(position);
                contactViewModel.delete(deleted);
                Toast.makeText(MainActivity.this, "Deleted: " + deleted.getName(), Toast.LENGTH_SHORT).show();
            }
        }).attachToRecyclerView(recyclerView);
    }

    private void showAddContactDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_contact, null);
        EditText etName = dialogView.findViewById(R.id.etDialogName);
        EditText etPhone = dialogView.findViewById(R.id.etDialogPhone);
        EditText etEmail = dialogView.findViewById(R.id.etDialogEmail);
        Spinner spinnerCategory = dialogView.findViewById(R.id.spinnerCategory);
        EditText etNotes = dialogView.findViewById(R.id.etDialogNotes);

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, categories);
        spinnerCategory.setAdapter(spinnerAdapter);

        new AlertDialog.Builder(this)
                .setTitle("Add New Contact")
                .setView(dialogView)
                .setPositiveButton("Save", (dialog, which) -> {
                    String name = etName.getText().toString().trim();
                    String phone = etPhone.getText().toString().trim();
                    String email = etEmail.getText().toString().trim();
                    String category = spinnerCategory.getSelectedItem().toString();
                    String notes = etNotes.getText().toString().trim();

                    if (name.isEmpty() || phone.isEmpty()) {
                        Toast.makeText(this, "Name and phone are required", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    int color = avatarColors[new Random().nextInt(avatarColors.length)];
                    Contact contact = new Contact(name, phone, email, category, notes, color);
                    contactViewModel.insert(contact);
                    Toast.makeText(this, "Contact added", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}