package com.peacepages.app.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface JournalDao {
    @Query("SELECT * FROM journal_entries WHERE userId = :userId ORDER BY createdAt DESC")
    LiveData<List<JournalEntryEntity>> observeEntries(String userId);

    @Query("SELECT * FROM journal_entries WHERE userId = :userId AND favorite = 1 ORDER BY createdAt DESC")
    LiveData<List<JournalEntryEntity>> observeFavorites(String userId);

    @Query("SELECT * FROM journal_entries WHERE userId = :userId AND id = :entryId LIMIT 1")
    LiveData<JournalEntryEntity> observeEntry(String userId, String entryId);

    @Query("SELECT * FROM journal_entries WHERE userId = :userId AND createdAt BETWEEN :startMillis AND :endMillis ORDER BY createdAt DESC")
    LiveData<List<JournalEntryEntity>> observeEntriesBetween(String userId, long startMillis, long endMillis);

    @Query("SELECT * FROM journal_entries WHERE userId = :userId AND (title LIKE '%' || :query || '%' OR plainText LIKE '%' || :query || '%' OR tags LIKE '%' || :query || '%') ORDER BY createdAt DESC")
    LiveData<List<JournalEntryEntity>> searchEntries(String userId, String query);

    @Query("SELECT * FROM journal_entries WHERE userId = :userId ORDER BY createdAt DESC")
    List<JournalEntryEntity> getEntriesNow(String userId);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsert(JournalEntryEntity entry);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsertAll(List<JournalEntryEntity> entries);

    @Query("DELETE FROM journal_entries WHERE userId = :userId AND id = :entryId")
    void deleteById(String userId, String entryId);

    @Query("UPDATE journal_entries SET syncState = :syncState WHERE userId = :userId AND id = :entryId")
    void updateSyncState(String userId, String entryId, String syncState);

    @Query("UPDATE journal_entries SET favorite = :favorite, updatedAt = :updatedAt, syncState = :syncState WHERE userId = :userId AND id = :entryId")
    void updateFavorite(String userId, String entryId, boolean favorite, long updatedAt, String syncState);
}
