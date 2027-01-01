package com.example.contactsapp.repository;

import android.app.Application;
import androidx.lifecycle.LiveData;
import com.example.contactsapp.data.Contact;
import com.example.contactsapp.data.ContactDao;
import com.example.contactsapp.data.ContactDatabase;

import java.util.List;

public class ContactRepository {

    private final ContactDao contactDao;
    private final LiveData<List<Contact>> allContacts;

    public ContactRepository(Application application) {
        ContactDatabase database = ContactDatabase.getDatabase(application);
        contactDao = database.contactDao();
        allContacts = contactDao.getAllContacts();
    }

    public LiveData<List<Contact>> getAllContacts() {
        return allContacts;
    }

    public LiveData<Contact> getContactById(int id) {
        return contactDao.getContactById(id);
    }

    public LiveData<List<Contact>> searchContacts(String query) {
        return contactDao.searchContacts(query);
    }

    public void insert(Contact contact) {
        ContactDatabase.databaseWriteExecutor.execute(() -> contactDao.insert(contact));
    }

    public void update(Contact contact) {
        ContactDatabase.databaseWriteExecutor.execute(() -> contactDao.update(contact));
    }

    public void delete(Contact contact) {
        ContactDatabase.databaseWriteExecutor.execute(() -> contactDao.delete(contact));
    }
}