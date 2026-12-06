package com.example.docmystere.ui.configuration;

import android.graphics.Rect;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.docmystere.databinding.FragmentChoixBrancheBinding;
import com.example.docmystere.injection.ViewModelFactory;
import com.example.docmystere.ui.MainActivity;
import com.example.docmystere.viewmodel.AccueilViewModel;
import com.example.docmystere.viewmodel.ConfigurationViewModel;

public class ChoixBrancheFragment extends Fragment {

    private FragmentChoixBrancheBinding binding;
    private AccueilViewModel accueilViewModel;
    private ConfigurationViewModel configViewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentChoixBrancheBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ViewModelFactory factory = ViewModelFactory.getInstance(
                requireActivity().getApplication()
        );
        accueilViewModel = new ViewModelProvider(requireActivity(), factory).get(AccueilViewModel.class);
        configViewModel  = new ViewModelProvider(requireActivity(), factory).get(ConfigurationViewModel.class);

        // RecyclerView grille 2 colonnes
        binding.rvBranches.setLayoutManager(new GridLayoutManager(requireContext(), 2));

        // Espacement entre les cards
        binding.rvBranches.addItemDecoration(new RecyclerView.ItemDecoration() {
            @Override
            public void getItemOffsets(@NonNull Rect outRect, @NonNull View view,
                                       @NonNull RecyclerView parent,
                                       @NonNull RecyclerView.State state) {
                outRect.left   = 10;
                outRect.right  = 10;
                outRect.top    = 10;
                outRect.bottom = 10;
            }
        });

        // Observer les branches depuis Room
        accueilViewModel.branches.observe(getViewLifecycleOwner(), branches -> {
            if (branches == null || branches.isEmpty()) return;

            BrancheAdapter adapter = new BrancheAdapter(branches, branche -> {
                configViewModel.chargerSpecialites(branche.id);
                ChoixSpecialiteFragment fragment = ChoixSpecialiteFragment.newInstance(
                        branche.id, branche.nom
                );
                ((MainActivity) requireActivity())
                        .replaceFragment(fragment, true);
            });
            binding.rvBranches.setAdapter(adapter);
        });

        //binding.btnRetour.setOnClickListener(v -> requireActivity().onBackPressed());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}