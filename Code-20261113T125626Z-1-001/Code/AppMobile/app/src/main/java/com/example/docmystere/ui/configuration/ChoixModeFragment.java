package com.example.docmystere.ui.configuration;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.docmystere.databinding.FragmentChoixModeBinding;
import com.example.docmystere.injection.ViewModelFactory;
import com.example.docmystere.ui.MainActivity;
import com.example.docmystere.viewmodel.AccueilViewModel;

public class ChoixModeFragment extends Fragment {

    private FragmentChoixModeBinding binding;
    private AccueilViewModel viewModel;
    private String modeChoisi = null;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentChoixModeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ViewModelFactory factory = ViewModelFactory.getInstance(
                requireActivity().getApplication()
        );
        viewModel = new ViewModelProvider(requireActivity(), factory)
                .get(AccueilViewModel.class);

        // Clic sur la carte Mystère
        com.example.docmystere.ui.common.Anim.demarrerAvd(binding.ivMascotte);
        com.example.docmystere.ui.common.Anim.popIn(binding.ivMascotte, 0);
        com.example.docmystere.ui.common.Anim.slideUp(binding.btnMystere, 120);
        com.example.docmystere.ui.common.Anim.slideUp(binding.btnMauvaisDoc, 200);
        com.example.docmystere.ui.common.Anim.effetAppui(binding.btnMystere, binding.btnMauvaisDoc, binding.btnSuivant);
        binding.btnRetour.setOnClickListener(v -> requireActivity().onBackPressed());

        binding.btnMystere.setOnClickListener(v -> {
            modeChoisi = "ModeMystere";
            binding.rbMystere.setChecked(true);
            binding.rbMauvaisDoc.setChecked(false);
            binding.btnMystere.setBackgroundResource(com.docmystere.R.drawable.bg_dm_card_selected);
            binding.btnMauvaisDoc.setBackgroundResource(com.docmystere.R.drawable.bg_dm_card_pressable);
        });

        // Clic sur la carte Mystère & Mauvais Docteur
        binding.btnMauvaisDoc.setOnClickListener(v -> {
            modeChoisi = "ModeMystereEtMauvaisDoc";
            binding.rbMauvaisDoc.setChecked(true);
            binding.rbMystere.setChecked(false);
            binding.btnMauvaisDoc.setBackgroundResource(com.docmystere.R.drawable.bg_dm_card_selected);
            binding.btnMystere.setBackgroundResource(com.docmystere.R.drawable.bg_dm_card_pressable);
        });

        // Bouton Suivant
        binding.btnSuivant.setOnClickListener(v -> {
            if (modeChoisi == null) {
                Toast.makeText(
                        requireContext(),
                        "Veuillez choisir un mode",
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }
            viewModel.choisirMode(modeChoisi);
            ((MainActivity) requireActivity())
                    .replaceFragment(new ChoixBrancheFragment(), true);
        });

       /* // Bouton retour
        binding.btnRetour.setOnClickListener(v ->
                requireActivity().onBackPressed()
        );*/
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}