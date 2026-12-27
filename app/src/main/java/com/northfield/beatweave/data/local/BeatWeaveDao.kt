package com.northfield.beatweave.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface BeatWeaveDao {

    @Query("SELECT * FROM novels ORDER BY updatedAtEpochMs DESC")
    fun observeNovels(): Flow<List<NovelEntity>>

    @Query("SELECT * FROM novels ORDER BY updatedAtEpochMs DESC")
    suspend fun getAllNovels(): List<NovelEntity>

    @Query("SELECT COUNT(*) FROM novels")
    suspend fun countNovels(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNovel(novel: NovelEntity)

    @Query("DELETE FROM novels WHERE id = :novelId")
    suspend fun deleteNovel(novelId: String)

    @Query("SELECT * FROM beat_cards WHERE novelId = :novelId ORDER BY orderIndex ASC")
    fun observeBeatsForNovel(novelId: String): Flow<List<BeatCardEntity>>

    @Query("SELECT * FROM beat_cards WHERE novelId = :novelId ORDER BY orderIndex ASC")
    suspend fun getBeatsForNovel(novelId: String): List<BeatCardEntity>

    @Query("SELECT * FROM beat_cards ORDER BY novelId ASC, orderIndex ASC")
    suspend fun getAllBeats(): List<BeatCardEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBeat(beat: BeatCardEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBeats(beats: List<BeatCardEntity>)

    @Query("DELETE FROM beat_cards WHERE id = :beatId")
    suspend fun deleteBeat(beatId: String)

    @Query("DELETE FROM beat_cards WHERE novelId = :novelId")
    suspend fun deleteBeatsForNovel(novelId: String)

    @Query("SELECT * FROM character_nodes WHERE novelId = :novelId ORDER BY name ASC")
    fun observeCharactersForNovel(novelId: String): Flow<List<CharacterNodeEntity>>

    @Query("SELECT * FROM character_nodes WHERE novelId = :novelId ORDER BY name ASC")
    suspend fun getCharactersForNovel(novelId: String): List<CharacterNodeEntity>

    @Query("SELECT * FROM character_nodes")
    suspend fun getAllCharacters(): List<CharacterNodeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCharacter(character: CharacterNodeEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCharacters(characters: List<CharacterNodeEntity>)

    @Query("DELETE FROM character_nodes WHERE id = :characterId")
    suspend fun deleteCharacter(characterId: String)

    @Query("DELETE FROM character_nodes WHERE novelId = :novelId")
    suspend fun deleteCharactersForNovel(novelId: String)

    @Query("SELECT * FROM character_edges WHERE novelId = :novelId ORDER BY updatedAtEpochMs DESC")
    fun observeEdgesForNovel(novelId: String): Flow<List<CharacterEdgeEntity>>

    @Query("SELECT * FROM character_edges WHERE novelId = :novelId ORDER BY updatedAtEpochMs DESC")
    suspend fun getEdgesForNovel(novelId: String): List<CharacterEdgeEntity>

    @Query("SELECT * FROM character_edges")
    suspend fun getAllEdges(): List<CharacterEdgeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEdge(edge: CharacterEdgeEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEdges(edges: List<CharacterEdgeEntity>)

    @Query("DELETE FROM character_edges WHERE id = :edgeId")
    suspend fun deleteEdge(edgeId: String)

    @Query("DELETE FROM character_edges WHERE fromCharacterId = :characterId OR toCharacterId = :characterId")
    suspend fun deleteEdgesForCharacter(characterId: String)

    @Query("DELETE FROM character_edges WHERE novelId = :novelId")
    suspend fun deleteEdgesForNovel(novelId: String)

    @Query("SELECT * FROM word_sprints WHERE novelId = :novelId ORDER BY createdAtEpochMs DESC")
    fun observeSprintsForNovel(novelId: String): Flow<List<WordSprintEntity>>

    @Query("SELECT * FROM word_sprints ORDER BY createdAtEpochMs DESC")
    fun observeAllSprints(): Flow<List<WordSprintEntity>>

    @Query("SELECT * FROM word_sprints ORDER BY createdAtEpochMs DESC")
    suspend fun getAllSprints(): List<WordSprintEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSprint(sprint: WordSprintEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSprints(sprints: List<WordSprintEntity>)

    @Query("DELETE FROM word_sprints WHERE novelId = :novelId")
    suspend fun deleteSprintsForNovel(novelId: String)

    @Query("SELECT * FROM project_snapshots WHERE novelId = :novelId ORDER BY createdAtEpochMs DESC")
    fun observeSnapshotsForNovel(novelId: String): Flow<List<ProjectSnapshotEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSnapshot(snapshot: ProjectSnapshotEntity)

    @Query("DELETE FROM project_snapshots WHERE novelId = :novelId")
    suspend fun deleteSnapshotsForNovel(novelId: String)

    @Transaction
    suspend fun deleteNovelCascade(novelId: String) {
        deleteBeatsForNovel(novelId)
        deleteEdgesForNovel(novelId)
        deleteCharactersForNovel(novelId)
        deleteSprintsForNovel(novelId)
        deleteSnapshotsForNovel(novelId)
        deleteNovel(novelId)
    }

    @Transaction
    suspend fun importNovelBundle(
        novel: NovelEntity,
        beats: List<BeatCardEntity>,
        characters: List<CharacterNodeEntity>,
        edges: List<CharacterEdgeEntity>,
        sprints: List<WordSprintEntity>,
    ) {
        upsertNovel(novel)
        deleteBeatsForNovel(novel.id)
        deleteEdgesForNovel(novel.id)
        deleteCharactersForNovel(novel.id)
        deleteSprintsForNovel(novel.id)
        upsertBeats(beats)
        upsertCharacters(characters)
        upsertEdges(edges)
        upsertSprints(sprints)
    }
}
