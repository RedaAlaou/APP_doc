package com.example.docmystere.injection;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.example.docmystere.viewmodel.AccueilViewModel;
import com.example.docmystere.viewmodel.ConfigurationViewModel;
import com.example.docmystere.viewmodel.JeuViewModel;
import com.example.docmystere.viewmodel.QCMViewModel;
import com.example.docmystere.viewmodel.SaisieJoueursViewModel;


/**
 * ViewModelFactory — style SuperQuiz.
 * Permet d'injecter des dépendances dans les ViewModels
 * qui nécessitent un Application context.
 *
 * Utilisation dans un Fragment :
 *   ViewModelFactory factory = ViewModelFactory.getInstance(requireActivity().getApplication());
 *   AccueilViewModel vm = new ViewModelProvider(this, factory).get(AccueilViewModel.class);
 *
 * Utilisation partagée entre Fragments (SharedViewModel) :
 *   JeuViewModel vm = new ViewModelProvider(requireActivity(), factory).get(JeuViewModel.class);
 */
public class ViewModelFactory implements ViewModelProvider.Factory {

    private final Application application;

    // Singleton
    private static ViewModelFactory factory;

    public static ViewModelFactory getInstance(Application application) {
        if (factory == null) {
            synchronized (ViewModelFactory.class) {
                if (factory == null) {
                    factory = new ViewModelFactory(application);
                }
            }
        }
        return factory;
    }

    private ViewModelFactory(Application application) {
        this.application = application;
    }

    @NonNull
    @Override
    @SuppressWarnings("unchecked")
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {

        if (modelClass.isAssignableFrom(AccueilViewModel.class)) {
            return (T) new AccueilViewModel(application);
        }
        if (modelClass.isAssignableFrom(ConfigurationViewModel.class)) {
            return (T) new ConfigurationViewModel(application);
        }
        if (modelClass.isAssignableFrom(SaisieJoueursViewModel.class)) {
            return (T) new SaisieJoueursViewModel(application);
        }
        if (modelClass.isAssignableFrom(JeuViewModel.class)) {
            return (T) new JeuViewModel(application);
        }
        if (modelClass.isAssignableFrom(QCMViewModel.class)) {
            return (T) new QCMViewModel(application);
        }

        throw new IllegalArgumentException("ViewModel inconnu : " + modelClass.getName());
    }
}
