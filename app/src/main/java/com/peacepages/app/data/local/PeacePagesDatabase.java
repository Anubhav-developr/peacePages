package com.peacepages.app.data.local;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {JournalEntryEntity.class}, version = 1, exportSchema = false)
public abstract class PeacePagesDatabase extends RoomDatabase {
    private static volatile PeacePagesDatabase instance;

    public abstract JournalDao journalDao();

    public static PeacePagesDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (PeacePagesDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    PeacePagesDatabase.class,
                                    "peacepages.db"
                            )
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return instance;
    }
}
