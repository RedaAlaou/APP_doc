package com.example.docmystere.data.repository;

import android.content.Context;
import androidx.lifecycle.LiveData;

import com.example.docmystere.data.local.AppDatabase;
import com.example.docmystere.data.local.dao.AvatarDao;
import com.example.docmystere.data.local.entity.AvatarEntity;

import java.util.Arrays;
import java.util.List;

/**
 * Repository Avatars — 100% local, jamais synchronisé avec l'API.
 * Vérifie au démarrage si les avatars existent dans Room.
 * Si la table est vide, insère les 60 avatars initiaux.
 */
public class AvatarRepository {

    private final AvatarDao avatarDao;

    public AvatarRepository(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        this.avatarDao = db.avatarDao();

        // Insérer les avatars si la table est vide
        AppDatabase.dbExecutor.execute(() -> {
            if (avatarDao.count() < 60) {
                avatarDao.deleteAll();
                avatarDao.insertAll(getAvatarInitiaux());
            }
        });
    }

    /** Tous les avatars disponibles (pour la grille de sélection) */
    public LiveData<List<AvatarEntity>> getAll() {
        return avatarDao.getAll();
    }

    /** Un avatar par id (pour afficher pendant la partie) */
    public AvatarEntity getById(int id) {
        return avatarDao.getById(id);
    }

    // ===================================================
    // 60 AVATARS INITIAUX
    // ===================================================
    private static List<AvatarEntity> getAvatarInitiaux() {
        return Arrays.asList(
                new AvatarEntity(1,  "Dr. Adam",     "avatar_1"),
                new AvatarEntity(2,  "Dr. Sara",     "avatar_2"),
                new AvatarEntity(3,  "Dr. Moulay",   "avatar_3"),
                new AvatarEntity(4,  "Dr. Fatou",    "avatar_4"),
                new AvatarEntity(5,  "Dr. Hassen",   "avatar_5"),
                new AvatarEntity(6,  "Dr. Mariem",   "avatar_6"),
                new AvatarEntity(7,  "Dr. Khaled",   "avatar_7"),
                new AvatarEntity(8,  "Dr. Nadia",    "avatar_8"),
                new AvatarEntity(9,  "Dr. Youssef",  "avatar_9"),
                new AvatarEntity(10, "Dr. Amina",    "avatar_10"),
                new AvatarEntity(11, "Dr. Karim",    "avatar_11"),
                new AvatarEntity(12, "Dr. Leila",    "avatar_12"),
                new AvatarEntity(13, "Dr. Omar",     "avatar_13"),
                new AvatarEntity(14, "Dr. Ines",     "avatar_14"),
                new AvatarEntity(15, "Dr. Bilal",    "avatar_15"),
                new AvatarEntity(16, "Dr. Rania",    "avatar_16"),
                new AvatarEntity(17, "Dr. Tarek",    "avatar_17"),
                new AvatarEntity(18, "Dr. Salma",    "avatar_18"),
                new AvatarEntity(19, "Dr. Mehdi",    "avatar_19"),
                new AvatarEntity(20, "Dr. Dounia",   "avatar_20"),
                new AvatarEntity(21, "Dr. Amine",    "avatar_21"),
                new AvatarEntity(22, "Dr. Yasmine",  "avatar_22"),
                new AvatarEntity(23, "Dr. Rachid",   "avatar_23"),
                new AvatarEntity(24, "Dr. Hafsa",    "avatar_24"),
                new AvatarEntity(25, "Dr. Sami",     "avatar_25"),
                new AvatarEntity(26, "Dr. Loubna",   "avatar_26"),
                new AvatarEntity(27, "Dr. Hamza",    "avatar_27"),
                new AvatarEntity(28, "Dr. Zineb",    "avatar_28"),
                new AvatarEntity(29, "Dr. Nassim",   "avatar_29"),
                new AvatarEntity(30, "Dr. Hiba",     "avatar_30"),
                new AvatarEntity(31, "Dr. Walid",    "avatar_31"),
                new AvatarEntity(32, "Dr. Chaima",   "avatar_32"),
                new AvatarEntity(33, "Dr. Adil",     "avatar_33"),
                new AvatarEntity(34, "Dr. Samira",   "avatar_34"),
                new AvatarEntity(35, "Dr. Ilias",    "avatar_35"),
                new AvatarEntity(36, "Dr. Kenza",    "avatar_36"),
                new AvatarEntity(37, "Dr. Soufiane", "avatar_37"),
                new AvatarEntity(38, "Dr. Meriem",   "avatar_38"),
                new AvatarEntity(39, "Dr. Ayoub",    "avatar_39"),
                new AvatarEntity(40, "Dr. Safae",    "avatar_40"),
                new AvatarEntity(41, "Dr. Zakaria",  "avatar_41"),
                new AvatarEntity(42, "Dr. Ghita",    "avatar_42"),
                new AvatarEntity(43, "Dr. Othmane",  "avatar_43"),
                new AvatarEntity(44, "Dr. Widad",    "avatar_44"),
                new AvatarEntity(45, "Dr. Ismail",   "avatar_45"),
                new AvatarEntity(46, "Dr. Nihal",    "avatar_46"),
                new AvatarEntity(47, "Dr. Yacine",   "avatar_47"),
                new AvatarEntity(48, "Dr. Manal",    "avatar_48"),
                new AvatarEntity(49, "Dr. Fares",    "avatar_49"),
                new AvatarEntity(50, "Dr. Houda",    "avatar_50"),
                new AvatarEntity(51, "Dr. Saber",    "avatar_51"),
                new AvatarEntity(52, "Dr. Imane",    "avatar_52"),
                new AvatarEntity(53, "Dr. Ryad",     "avatar_53"),
                new AvatarEntity(54, "Dr. Assia",    "avatar_54"),
                new AvatarEntity(55, "Dr. Hicham",   "avatar_55"),
                new AvatarEntity(56, "Dr. Nour",     "avatar_56"),
                new AvatarEntity(57, "Dr. Mourad",   "avatar_57"),
                new AvatarEntity(58, "Dr. Dalila",   "avatar_58"),
                new AvatarEntity(59, "Dr. Anis",     "avatar_59"),
                new AvatarEntity(60, "Dr. Sabrina",  "avatar_60")
        );
    }
}