package com.example.docmystere.data.local;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.annotation.NonNull;

import com.example.docmystere.data.local.dao.AvatarDao;
import com.example.docmystere.data.local.dao.BaremeDao;
import com.example.docmystere.data.local.dao.BrancheDao;
import com.example.docmystere.data.local.dao.CarteDao;
import com.example.docmystere.data.local.dao.DifferentielDao;
import com.example.docmystere.data.local.dao.QuestionDao;
import com.example.docmystere.data.local.dao.SpecialiteDao;
import com.example.docmystere.data.local.entity.AvatarEntity;
import com.example.docmystere.data.local.entity.BaremeEntity;
import com.example.docmystere.data.local.entity.BrancheEntity;
import com.example.docmystere.data.local.entity.CarteEntity;
import com.example.docmystere.data.local.entity.ChoixReponseEntity;
import com.example.docmystere.data.local.entity.DifferentielEntity;
import com.example.docmystere.data.local.entity.QuestionEntity;
import com.example.docmystere.data.local.entity.SpecialiteEntity;
import com.example.docmystere.data.local.entity.PartieHistoriqueEntity;
import com.example.docmystere.data.local.dao.PartieHistoriqueDao;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(
        entities = {
                BrancheEntity.class,
                SpecialiteEntity.class,
                CarteEntity.class,
                QuestionEntity.class,
                ChoixReponseEntity.class,
                AvatarEntity.class,
                DifferentielEntity.class,
                BaremeEntity.class,      // ✅ ajouté
                PartieHistoriqueEntity.class // v7 : historique des parties (thèse)
        },
        version = 7,                     // ✅ 4→5→6→7
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    public abstract BrancheDao      brancheDao();
    public abstract SpecialiteDao   specialiteDao();
    public abstract CarteDao        carteDao();
    public abstract QuestionDao     questionDao();
    public abstract AvatarDao       avatarDao();
    public abstract DifferentielDao differentielDao();
    public abstract BaremeDao       baremeDao();  // ✅ ajouté
    public abstract PartieHistoriqueDao partieHistoriqueDao();

    public static final ExecutorService dbExecutor =
            Executors.newFixedThreadPool(6);

    private static volatile AppDatabase INSTANCE;

    // ===================================================
    // MIGRATIONS
    // ===================================================

    static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override public void migrate(@NonNull SupportSQLiteDatabase db) {}
    };

    static final Migration MIGRATION_2_3 = new Migration(2, 3) {
        @Override public void migrate(@NonNull SupportSQLiteDatabase db) {}
    };

    static final Migration MIGRATION_3_4 = new Migration(3, 4) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase db) {
            db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `differentiel` " +
                            "(`carteId` INTEGER NOT NULL, " +
                            "`differentielId` INTEGER NOT NULL, " +
                            "PRIMARY KEY(`carteId`, `differentielId`))"
            );
        }
    };

    // ✅ v4 → v5 : imagePath dans question
    static final Migration MIGRATION_4_5 = new Migration(4, 5) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase db) {
            db.execSQL(
                    "ALTER TABLE `question` ADD COLUMN `imagePath` TEXT"
            );
        }
    };

    // ✅ v5 → v6 : table bareme + scoreFinal dans specialite
    static final Migration MIGRATION_5_6 = new Migration(5, 6) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase db) {

            // Nouvelle colonne scoreFinal dans specialite (défaut 20)
            db.execSQL(
                    "ALTER TABLE `specialite` ADD COLUMN `scoreFinal` REAL NOT NULL DEFAULT 20"
            );

            // Nouvelle table bareme
            db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `bareme` (" +
                            "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                            "`specialiteId` INTEGER NOT NULL, " +
                            "`nbBonnesReponses` INTEGER NOT NULL, " +
                            "`pointsBonneReponse` REAL NOT NULL, " +
                            "`pointsMauvaiseReponse` REAL NOT NULL, " +
                            "`pointsBonneNonCochee` REAL NOT NULL)"
            );
        }
    };

    // v6 → v7 : historique des parties pour les tests de thèse.
    // Migration explicite : les données déjà enregistrées ne sont jamais effacées.
    static final Migration MIGRATION_6_7 = new Migration(6, 7) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase db) {
            db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `partie_historique` (" +
                            "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                            "`sessionId` INTEGER NOT NULL, " +
                            "`numeroManche` INTEGER NOT NULL, " +
                            "`dateDebut` INTEGER NOT NULL, " +
                            "`dureeSecondes` INTEGER NOT NULL, " +
                            "`chapitre` TEXT, " +
                            "`diagnostic` TEXT, " +
                            "`mode` TEXT, " +
                            "`nbJoueurs` INTEGER NOT NULL, " +
                            "`joueurs` TEXT, " +
                            "`scores` TEXT, " +
                            "`gagnant` TEXT, " +
                            "`campGagnant` TEXT, " +
                            "`anonymise` INTEGER NOT NULL)"
            );
        }
    };

    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "docmystere.db"
                            )
                            .addMigrations(
                                    MIGRATION_1_2,
                                    MIGRATION_2_3,
                                    MIGRATION_3_4,
                                    MIGRATION_4_5, // ✅
                                    MIGRATION_5_6, // ✅
                                    MIGRATION_6_7
                            )
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}