package com.example.myapplication.ui.fragment;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.myapplication.R;

public class WelcomeFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_welcome, container, false);

        // Персонализированное приветствие (можно брать имя из SharedPreferences)
        TextView tvGreeting = view.findViewById(R.id.tvGreeting);
        String name = requireContext().getSharedPreferences("user", 0)
                .getString("first_name", "Ольга");
        tvGreeting.setText("Добрый вечер, " + name + "!");

        // Через 2 секунды переходим на Калькулятор
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (isAdded()) { // проверка, что Fragment ещё прикреплён
                requireActivity().getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragmentContainer, new CalculatorFragment())
                        .commit();
            }
        }, 4000); // 2 секунды

        return view;
    }
}