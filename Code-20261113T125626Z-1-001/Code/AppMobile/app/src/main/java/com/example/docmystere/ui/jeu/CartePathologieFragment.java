package com.example.docmystere.ui.jeu;

import android.app.Dialog;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.speech.tts.Voice;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.docmystere.R;
import com.docmystere.databinding.FragmentCartePathologieBinding;
import com.docmystere.databinding.ItemCarteSectionBinding;
import com.example.docmystere.model.CartePathologie;
import com.example.docmystere.model.PartieEnCours;
import com.example.docmystere.ui.MainActivity;
import com.example.docmystere.ui.common.Anim;
import com.example.docmystere.ui.configuration.SaisieJoueursFragment;

import java.util.Locale;
import java.util.Set;

/**
 * Fragment d'affichage de la carte pathologie complète.
 * Bouton audio en haut à droite → dialog choix langue → lecture orale.
 * TTS pré-initialisé au chargement pour une réponse immédiate au clic.
 */
public class CartePathologieFragment extends Fragment {

    private FragmentCartePathologieBinding binding;

    // Moteur Text-to-Speech
    private TextToSpeech tts;
    private boolean      ttsInitialise = false; // TTS prêt ou non
    private boolean      lectureEnAttente = false; // lecture en attente du TTS
    private String       texteALire    = "";
    private Locale       langueChoisie = null; // null = pas encore choisi

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentCartePathologieBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        CartePathologie carte = PartieEnCours.getInstance().getCarte();

        if (carte != null) {
            // Spécialité
            String chapitre = carte.getSpecialiteNom() != null
                    ? carte.getSpecialiteNom() : PartieEnCours.getInstance().getSpecialiteNom();
            binding.tvSpecialiteNom.setText(nullSafe(chapitre));
            binding.tvSpecialiteNom.setVisibility(
                    nullSafe(chapitre).isEmpty() ? View.GONE : View.VISIBLE);

            // Nom de la pathologie
            binding.tvNom.setText(carte.getNom());

            // Catégorie et Appareil
            binding.tvCategorie.setText(nullSafe(carte.getCategorie()));
            binding.tvAppareil.setText(nullSafe(carte.getAppareil()));

            // Sections détaillées avec icônes SVG
            remplirSection(binding.sectionLocalisation,
                    "Localisation", carte.getLocalisation(), R.drawable.ic_localisation);
            remplirSection(binding.sectionFonction,
                    "Fonction", carte.getFonction(), R.drawable.ic_fonction);
            remplirSection(binding.sectionContexte,
                    "Contexte", carte.getContexte(), R.drawable.ic_contexte);
            remplirSection(binding.sectionDefinition,
                    "Définition", carte.getDefinition(), R.drawable.ic_definition);
            remplirSection(binding.sectionSignes,
                    "Signes cliniques", carte.getSignesCliniques(), R.drawable.ic_signes);
            remplirSection(binding.sectionPieges,
                    "Pièges", carte.getPieges(), R.drawable.ic_pieges);

            // Résumé
            binding.tvResume.setText(nullSafe(carte.getResume()));
            boolean sansCategorie = nullSafe(carte.getCategorie()).trim().isEmpty();
            boolean sansAppareil  = nullSafe(carte.getAppareil()).trim().isEmpty();
            binding.layoutCategorie.setVisibility(sansCategorie ? View.GONE : View.VISIBLE);
            binding.layoutAppareil.setVisibility(sansAppareil ? View.GONE : View.VISIBLE);
            binding.layoutResume.setVisibility(
                    nullSafe(carte.getResume()).trim().isEmpty() ? View.GONE : View.VISIBLE);

            // Construire le texte à lire
            texteALire = construireTexteOral(carte);
        }

        // Pré-initialiser le TTS en arrière-plan dès le chargement
        // → moteur déjà chaud quand l'utilisateur clique sur audio
        tts = new TextToSpeech(requireContext(), status -> {
            if (status == TextToSpeech.SUCCESS) {
                ttsInitialise = true;

                // Si une lecture est en attente → la lancer maintenant
                if (lectureEnAttente && langueChoisie != null) {
                    lancerLecture();
                }
            }
        });

        // Bouton audio → ouvre le dialog
        binding.btnAudio.setOnClickListener(v -> afficherDialogLectureVocale());

        // Nouvelle manche avec les mêmes joueurs (même chapitre)
        binding.btnNouvellePartie.setOnClickListener(v -> {
            arreterLecture();
            PartieEnCours partie = PartieEnCours.getInstance();
            int specialiteId = partie.getSpecialiteId();
            String specialiteNom = partie.getSpecialiteNom();
            partie.preparerNouvelleManche();
            MainActivity.get(this).retourAccueilPuis(
                    SaisieJoueursFragment.newInstance(specialiteId, specialiteNom));
        });

        // Retour à l'accueil (la session reste active)
        binding.btnAccueil.setOnClickListener(v -> {
            arreterLecture();
            PartieEnCours.getInstance().reset();
            MainActivity.get(this).retourAccueilPuis(null);
        });

        Anim.demarrerAvd(binding.ivMascotte);
        Anim.cascade(binding.llCarte, 60, 50);
        Anim.effetAppui(binding.btnNouvellePartie, binding.btnAccueil, binding.btnAudio);
    }

    /**
     * Affiche le dialog de choix de langue.
     */
    private void afficherDialogLectureVocale() {
        // Arrêter une lecture en cours
        arreterLecture();

        Dialog dialog = new Dialog(requireContext());
        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_lecture_vocale, null);
        dialog.setContentView(dialogView);
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

        // Bouton Français
        dialogView.findViewById(R.id.btn_langue_fr).setOnClickListener(v -> {
            langueChoisie = new Locale("fr", "FR");
            dialog.dismiss();
            // TTS déjà prêt → lancer immédiatement
            // sinon mettre en attente
            if (ttsInitialise) {
                lancerLecture();
            } else {
                lectureEnAttente = true;
            }
        });

        // Bouton Anglais
        dialogView.findViewById(R.id.btn_langue_en).setOnClickListener(v -> {
            langueChoisie = Locale.ENGLISH;
            dialog.dismiss();
            if (ttsInitialise) {
                lancerLecture();
            } else {
                lectureEnAttente = true;
            }
        });

        // Bouton Annuler
        dialogView.findViewById(R.id.btn_annuler_audio).setOnClickListener(v ->
                dialog.dismiss()
        );

        dialog.show();
    }

    /**
     * Lance la lecture avec la langue choisie.
     * Appelée quand TTS est prêt ET langue choisie.
     */
    private void lancerLecture() {
        if (tts == null || langueChoisie == null) return;

        lectureEnAttente = false;

        // Appliquer la langue choisie
        int result = tts.setLanguage(langueChoisie);
        if (result == TextToSpeech.LANG_MISSING_DATA
                || result == TextToSpeech.LANG_NOT_SUPPORTED) {
            tts.setLanguage(new Locale("fr", "FR"));
        }

        // Chercher la meilleure voix Google disponible
        try {
            Set<Voice> voices = tts.getVoices();
            Voice meilleureVoix = null;
            String langueCode = langueChoisie.getLanguage();

            if (voices != null) {
                for (Voice voice : voices) {
                    if (voice.getLocale().getLanguage().equals(langueCode)) {
                        if (voice.getName().toLowerCase().contains("google")) {
                            meilleureVoix = voice;
                            break;
                        }
                        if (meilleureVoix == null) meilleureVoix = voice;
                    }
                }
            }
            if (meilleureVoix != null) tts.setVoice(meilleureVoix);

        } catch (Exception e) {
            android.util.Log.e("TTS", "Erreur voix : " + e.getMessage());
        }

        // Paramètres voix
        tts.setSpeechRate(0.85f);
        tts.setPitch(0.9f);

        // Lancer la lecture immédiatement
        if (!texteALire.isEmpty()) {
            tts.speak(texteALire, TextToSpeech.QUEUE_FLUSH, null, "carte_pathologie");
        }
    }

    /**
     * Construit le texte complet à lire oralement.
     */
    private String construireTexteOral(CartePathologie carte) {
        StringBuilder sb = new StringBuilder();
        sb.append("Carte pathologie : ").append(carte.getNom()).append(". ");
        if (carte.getCategorie()       != null && !carte.getCategorie().isEmpty())
            sb.append("Catégorie : ").append(carte.getCategorie()).append(". ");
        if (carte.getAppareil()        != null && !carte.getAppareil().isEmpty())
            sb.append("Appareil : ").append(carte.getAppareil()).append(". ");
        if (carte.getLocalisation()    != null && !carte.getLocalisation().isEmpty())
            sb.append("Localisation : ").append(carte.getLocalisation()).append(". ");
        if (carte.getFonction()        != null && !carte.getFonction().isEmpty())
            sb.append("Fonction : ").append(carte.getFonction()).append(". ");
        if (carte.getContexte()        != null && !carte.getContexte().isEmpty())
            sb.append("Contexte : ").append(carte.getContexte()).append(". ");
        if (carte.getDefinition()      != null && !carte.getDefinition().isEmpty())
            sb.append("Définition : ").append(carte.getDefinition()).append(". ");
        if (carte.getSignesCliniques() != null && !carte.getSignesCliniques().isEmpty())
            sb.append("Signes cliniques : ").append(carte.getSignesCliniques()).append(". ");
        if (carte.getPieges()          != null && !carte.getPieges().isEmpty())
            sb.append("Pièges : ").append(carte.getPieges()).append(". ");
        if (carte.getResume()          != null && !carte.getResume().isEmpty())
            sb.append("Résumé : ").append(carte.getResume()).append(". ");
        return sb.toString();
    }

    /** Arrête la lecture orale */
    private void arreterLecture() {
        if (tts != null) tts.stop();
    }

    /**
     * Remplit une section avec icône SVG + titre + contenu.
     */
    private void remplirSection(ItemCarteSectionBinding section,
                                String titre, String contenu, int iconeRes) {
        if (contenu == null || contenu.trim().isEmpty()) {
            section.getRoot().setVisibility(View.GONE);
            return;
        }
        section.getRoot().setVisibility(View.VISIBLE);
        section.ivSectionIcone.setImageResource(iconeRes);
        section.tvSectionTitre.setText(titre);
        section.tvSectionContenu.setText(contenu);
    }

    private String nullSafe(String s) { return s != null ? s : ""; }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (tts != null) {
            tts.stop();
            tts.shutdown();
            tts = null;
        }
        binding = null;
    }
}