package com.example.docmystere.ui.historique;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.docmystere.R;
import com.docmystere.databinding.FragmentHistoriqueBinding;
import com.example.docmystere.data.local.AppDatabase;
import com.example.docmystere.data.local.entity.PartieHistoriqueEntity;
import com.example.docmystere.data.repository.HistoriqueRepository;
import com.example.docmystere.ui.common.Anim;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Données des tests de thèse :
 *   - liste des parties enregistrées automatiquement (plus récentes en haut) ;
 *   - réglage d'anonymisation (pseudos J1, J2… au lieu des vrais noms) ;
 *   - export CSV (Excel) : partage (mail, Drive…) ou enregistrement dans un dossier.
 */
public class HistoriqueFragment extends Fragment {

    private FragmentHistoriqueBinding binding;
    private HistoriqueRepository repository;
    private final Adapter adapter = new Adapter();

    /** « Enregistrer sous… » via le sélecteur de fichiers Android. */
    private final ActivityResultLauncher<String> creerFichier = registerForActivityResult(
            new ActivityResultContracts.CreateDocument("text/csv"), this::ecrireDans);

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentHistoriqueBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repository = new HistoriqueRepository(requireContext());

        binding.btnRetour.setOnClickListener(v -> requireActivity().onBackPressed());
        binding.rvParties.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvParties.setAdapter(adapter);
        Anim.demarrerAvd(binding.ivMascotte);
        Anim.effetAppui(binding.btnPartager, binding.btnEnregistrer);

        binding.switchAnonyme.setChecked(HistoriqueRepository.isAnonymise(requireContext()));
        binding.switchAnonyme.setOnCheckedChangeListener((b, actif) ->
                HistoriqueRepository.setAnonymise(requireContext(), actif));

        repository.getAll().observe(getViewLifecycleOwner(), parties -> {
            List<PartieHistoriqueEntity> liste = parties != null ? parties : new ArrayList<>();
            adapter.setParties(liste);
            boolean vide = liste.isEmpty();
            binding.rvParties.setVisibility(vide ? View.GONE : View.VISIBLE);
            binding.layoutVide.setVisibility(vide ? View.VISIBLE : View.GONE);
            binding.btnPartager.setEnabled(!vide);
            binding.btnEnregistrer.setEnabled(!vide);
            binding.btnPartager.setAlpha(vide ? 0.45f : 1f);
            binding.btnEnregistrer.setAlpha(vide ? 0.45f : 1f);
            binding.tvResume.setText(resume(liste));
        });

        binding.btnPartager.setOnClickListener(v -> partager());
        binding.btnEnregistrer.setOnClickListener(v -> creerFichier.launch(nomFichier()));
    }

    private static String resume(List<PartieHistoriqueEntity> parties) {
        if (parties.isEmpty()) return "Aucune partie enregistrée";
        int participations = 0;
        long duree = 0;
        for (PartieHistoriqueEntity p : parties) {
            participations += p.nbJoueurs;
            duree += p.dureeSecondes;
        }
        long moyenne = Math.round(duree / 60.0 / parties.size());
        return parties.size() + (parties.size() > 1 ? " parties · " : " partie · ")
                + participations + " participations · " + moyenne + " min en moyenne";
    }

    private static String nomFichier() {
        return "docmystere_parties_"
                + new SimpleDateFormat("yyyyMMdd_HHmm", Locale.FRANCE).format(new Date()) + ".csv";
    }

    // =========================================================
    // EXPORT
    // =========================================================

    /** Écrit le CSV dans le cache puis ouvre le menu de partage Android. */
    private void partager() {
        AppDatabase.dbExecutor.execute(() -> {
            try {
                String csv = repository.construireCsv();
                File dossier = new File(requireContext().getCacheDir(), "exports");
                if (!dossier.exists() && !dossier.mkdirs()) throw new IllegalStateException("dossier");
                File fichier = new File(dossier, nomFichier());
                try (OutputStream out = new FileOutputStream(fichier)) {
                    out.write(csv.getBytes(StandardCharsets.UTF_8));
                }
                Uri uri = FileProvider.getUriForFile(requireContext(),
                        requireContext().getPackageName() + ".fileprovider", fichier);
                Intent envoi = new Intent(Intent.ACTION_SEND)
                        .setType("text/csv")
                        .putExtra(Intent.EXTRA_STREAM, uri)
                        .putExtra(Intent.EXTRA_SUBJECT, "DocMystère — données des parties")
                        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                requireActivity().runOnUiThread(() ->
                        startActivity(Intent.createChooser(envoi, "Exporter les parties")));
            } catch (Exception e) {
                toast("Export impossible : " + e.getMessage());
            }
        });
    }

    /** Écrit le CSV à l'emplacement choisi par l'utilisateur (Téléchargements, Drive…). */
    private void ecrireDans(@Nullable Uri uri) {
        if (uri == null) return;
        AppDatabase.dbExecutor.execute(() -> {
            try (OutputStream out = requireContext().getContentResolver().openOutputStream(uri)) {
                if (out == null) throw new IllegalStateException("fichier inaccessible");
                out.write(repository.construireCsv().getBytes(StandardCharsets.UTF_8));
                toast("Fichier enregistré ✔");
            } catch (Exception e) {
                toast("Enregistrement impossible : " + e.getMessage());
            }
        });
    }

    private void toast(String msg) {
        if (getActivity() == null) return;
        getActivity().runOnUiThread(() ->
                Toast.makeText(getActivity(), msg, Toast.LENGTH_LONG).show());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    // =========================================================
    // LISTE
    // =========================================================
    private static class Adapter extends RecyclerView.Adapter<Adapter.VH> {
        private final List<PartieHistoriqueEntity> parties = new ArrayList<>();
        private final SimpleDateFormat format = new SimpleDateFormat("dd/MM · HH:mm", Locale.FRANCE);

        void setParties(List<PartieHistoriqueEntity> liste) {
            parties.clear();
            parties.addAll(liste);
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new VH(LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_historique, parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int position) {
            PartieHistoriqueEntity p = parties.get(position);
            h.date.setText(format.format(new Date(p.dateDebut)));
            h.manche.setText("Manche " + p.numeroManche + (p.anonymise ? " · anonymisée" : ""));
            h.duree.setText(Math.max(1, Math.round(p.dureeSecondes / 60.0)) + " min");
            h.diagnostic.setText(p.diagnostic != null ? p.diagnostic : "—");
            h.chapitre.setText((p.chapitre != null ? p.chapitre + " · " : "")
                    + p.mode + " · " + p.nbJoueurs + " joueurs");
            h.gagnant.setText("🏆 " + p.gagnant
                    + (p.campGagnant != null && !p.campGagnant.isEmpty() ? " · " + p.campGagnant : ""));
        }

        @Override
        public int getItemCount() { return parties.size(); }

        static class VH extends RecyclerView.ViewHolder {
            final TextView date, manche, duree, diagnostic, chapitre, gagnant;
            VH(View v) {
                super(v);
                date = v.findViewById(R.id.tv_date);
                manche = v.findViewById(R.id.tv_manche);
                duree = v.findViewById(R.id.tv_duree);
                diagnostic = v.findViewById(R.id.tv_diagnostic);
                chapitre = v.findViewById(R.id.tv_chapitre);
                gagnant = v.findViewById(R.id.tv_gagnant);
            }
        }
    }
}
