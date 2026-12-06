package com.example.docmystere.ui.accueil;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.docmystere.R;
import com.example.docmystere.ui.MainActivity;

/**
 * Fragment splash — affiché ~3 secondes au démarrage.
 * Navigue vers AccueilFragment après le délai.
 * Le Handler est annulé si le fragment est détruit
 * pour éviter IllegalStateException.
 */
public class SplashFragment extends Fragment {

    private final Handler  handler  = new Handler(Looper.getMainLooper());
    private Runnable navigationRunnable;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_splash, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Animations : décor flottant, logo qui « pop », ECG, mascotte
        com.example.docmystere.ui.common.Anim.demarrerAvd(view.findViewById(R.id.iv_deco));
        com.example.docmystere.ui.common.Anim.popIn(view.findViewById(R.id.iv_logo), 100);
        com.example.docmystere.ui.common.Anim.slideUp(view.findViewById(R.id.tv_titre), 300);
        com.example.docmystere.ui.common.Anim.slideUp(view.findViewById(R.id.tv_sous_titre), 420);
        com.example.docmystere.ui.common.Anim.demarrerAvd(view.findViewById(R.id.iv_ecg));
        com.example.docmystere.ui.common.Anim.popIn(view.findViewById(R.id.iv_mascotte), 600);
        com.example.docmystere.ui.common.Anim.demarrerAvd(view.findViewById(R.id.iv_mascotte));

        navigationRunnable = () -> {
            // Vérifier que le fragment est encore attaché avant de naviguer
            if (isAdded() && !isDetached() && getActivity() != null) {
                ((MainActivity) requireActivity())
                        .replaceFragment(new AccueilFragment(), false);
            }
        };

        handler.postDelayed(navigationRunnable, 3200);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // Annuler le Handler pour éviter le crash
        if (navigationRunnable != null) {
            handler.removeCallbacks(navigationRunnable);
        }
    }
}