package com.example.contactsapp;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.contactsapp.data.Contact;
import com.example.contactsapp.viewmodel.ContactViewModel;
import com.google.android.material.button.MaterialButton;

public class DetailsActivity extends AppCompatActivity {

    private ContactViewModel contactViewModel;
    private Contact currentContact;

    private TextView tvAvatar, tvName, tvCategory, tvPhone, tvEmail, tvNotes;
    private final String[] categories = {"Work", "Family", "Friends", "Study", "Other"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_details);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.detailsMain), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();

        int contactId = getIntent().getIntExtra(MainActivity.EXTRA_CONTACT_ID, -1);
        if (contactId == -1) {
            Toast.makeText(this, "Contact not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        contactViewModel = new ViewModelProvider(this).get(ContactViewModel.class);
        contactViewModel.getContactById(contactId).observe(this, contact -> {
            if (contact != null) {
                currentContact = contact;
                displayContact(contact);
            }
        });

        setupListeners();
    }

    private void initViews() {
        tvAvatar = findViewById(R.id.tvDetailAvatar);
        tvName = findViewById(R.id.tvDetailName);
        tvCategory = findViewById(R.id.tvDetailCategory);
        tvPhone = findViewById(R.id.tvDetailPhone);
        tvEmail = findViewById(R.id.tvDetailEmail);
        tvNotes = findViewById(R.id.tvDetailNotes);
    }

    private void displayContact(Contact contact) {
        String name = contact.getName();
        String initial = (name != null && !name.trim().isEmpty())
                ? String.valueOf(name.trim().charAt(0)).toUpperCase()
                : "?";

        tvAvatar.setText(initial);
        tvAvatar.setBackgroundTintList(ColorStateList.valueOf(contact.getAvatarColor()));
        tvName.setText(name);
        tvCategory.setText(contact.getCategory());
        tvPhone.setText(contact.getPhone());

        String email = contact.getEmail();
        tvEmail.setText((email == null || email.trim().isEmpty()) ? "Not provided" : email);

        String notes = contact.getNotes();
        tvNotes.setText((notes == null || notes.trim().isEmpty()) ? "No notes added." : notes);
    }

    private void setupListeners() {
        MaterialButton btnBack = findViewById(R.id.btnBack);
        MaterialButton btnCall = findViewById(R.id.btnCall);
        MaterialButton btnEmail = findViewById(R.id.btnEmail);
        MaterialButton btnEdit = findViewById(R.id.btnEdit);
        MaterialButton btnDelete = findViewById(R.id.btnDelete);

        btnBack.setOnClickListener(v -> finish());

        btnCall.setOnClickListener(v -> {
            if (currentContact == null) return;
            Intent dialIntent = new Intent(Intent.ACTION_DIAL);
            dialIntent.setData(Uri.parse("tel:" + currentContact.getPhone()));
            startActivity(dialIntent);
        });

        btnEmail.setOnClickListener(v -> {
            if (currentContact == null) return;
            String email = currentContact.getEmail();
            if (email == null || email.trim().isEmpty()) {
                Toast.makeText(this, "No email address available", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent emailIntent = new Intent(Intent.ACTION_SENDTO);
            emailIntent.setData(Uri.parse("mailto:" + email));
            emailIntent.putExtra(Intent.EXTRA_SUBJECT, "Hello " + currentContact.getName());
            startActivity(emailIntent);
        });

        btnEdit.setOnClickListener(v -> {
            if (currentContact != null) {
                showEditContactDialog();
            }
        });

        btnDelete.setOnClickListener(v -> {
            if (currentContact != null) {
                confirmDelete();
            }
        });
    }

    private void showEditContactDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_contact, null);
        EditText etName = dialogView.findViewById(R.id.etDialogName);
        EditText etPhone = dialogView.findViewById(R.id.etDialogPhone);
        EditText etEmail = dialogView.findViewById(R.id.etDialogEmail);
        Spinner spinnerCategory = dialogView.findViewById(R.id.spinnerCategory);
        EditText etNotes = dialogView.findViewById(R.id.etDialogNotes);

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, categories);
        spinnerCategory.setAdapter(spinnerAdapter);

        etName.setText(currentContact.getName());
        etPhone.setText(currentContact.getPhone());
        etEmail.setText(currentContact.getEmail());
        etNotes.setText(currentContact.getNotes());

        for (int i = 0; i < categories.length; i++) {
            if (categories[i].equalsIgnoreCase(currentContact.getCategory())) {
                spinnerCategory.setSelection(i);
                break;
            }
        }

        new AlertDialog.Builder(this)
                .setTitle("Edit Contact")
                .setView(dialogView)
                .setPositiveButton("Update", (dialog, which) -> {
                    String name = etName.getText().toString().trim();
                    String phone = etPhone.getText().toString().trim();
                    String email = etEmail.getText().toString().trim();
                    String category = spinnerCategory.getSelectedItem().toString();
                    String notes = etNotes.getText().toString().trim();

                    if (name.isEmpty() || phone.isEmpty()) {
                        Toast.makeText(this, "Name and phone are required", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    currentContact.setName(name);
                    currentContact.setPhone(phone);
                    currentContact.setEmail(email);
                    currentContact.setCategory(category);
                    currentContact.setNotes(notes);

                    contactViewModel.update(currentContact);
                    Toast.makeText(this, "Contact updated", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Contact")
                .setMessage("Are you sure you want to delete " + currentContact.getName() + "?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    contactViewModel.delete(currentContact);
                    Toast.makeText(this, "Contact deleted", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}