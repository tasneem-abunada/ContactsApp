package com.example.contactsapp.data;

import android.content.Context;
import android.graphics.Color;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(entities = {Contact.class}, version = 1, exportSchema = false)
public abstract class ContactDatabase extends RoomDatabase {

    public abstract ContactDao contactDao();

    private static volatile ContactDatabase INSTANCE;
    private static final int NUMBER_OF_THREADS = 4;

    public static final ExecutorService databaseWriteExecutor =
            Executors.newFixedThreadPool(NUMBER_OF_THREADS);

    public static ContactDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (ContactDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    ContactDatabase.class,
                                    "contacts_database"
                            )
                            .addCallback(sRoomDatabaseCallback)
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }

    private static final RoomDatabase.Callback sRoomDatabaseCallback = new RoomDatabase.Callback() {
        @Override
        public void onCreate(@NonNull SupportSQLiteDatabase db) {
            super.onCreate(db);
            databaseWriteExecutor.execute(() -> {
                ContactDao dao = INSTANCE.contactDao();
                dao.insert(new Contact("Ahmad Hassan", "0599123456", "ahmad.h@email.com", "Work", "Software Engineer at local tech hub.", Color.parseColor("#3F51B5")));
                dao.insert(new Contact("Sara Ali", "0598765432", "sara.ali@email.com", "Study", "Mobile Dev 1 project partner.", Color.parseColor("#009688")));
                dao.insert(new Contact("Omar Khalil", "0597112233", "omar.k@email.com", "Family", "Brother - call in the evenings.", Color.parseColor("#FF5722")));
                dao.insert(new Contact("Lina Mansour", "0596445566", "lina.m@email.com", "Friends", "University study group friend.", Color.parseColor("#9C27B0")));
                dao.insert(new Contact("Dr. Ibrahim Kaware", "0595001122", "ibrahim@university.edu", "Study", "Mobile App Development 1 Instructor.", Color.parseColor("#607D8B")));
            });
        }
    };
}