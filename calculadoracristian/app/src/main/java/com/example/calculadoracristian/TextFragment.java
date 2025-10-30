package com.example.calculadoracristian;

import android.os.Bundle;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

public class TextFragment extends Fragment {

    private TextView textView;
    private ImageView image_;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        // Inflar el layout del fragmento
        View v = inflater.inflate(R.layout.fragment_text, container, false);

        // Vincular vistas
        textView = v.findViewById(R.id.FragmentTextView);
        image_ = v.findViewById(R.id.image_Fragment);

        return v;
    }

    // Cambiar propiedades del texto
    public void ChangeTextProperties(int fontsize, String text) {
        if (textView != null) {
            textView.setTextSize(fontsize);
            textView.setText(text);
        }
    }

    // Cambiar opacidad de la imagen
    public void ChangeImageAlpha(int alpha) {
        if (textView != null) {
            // SeekBar: 0–100, Image alpha: 0–255
            int t_value = alpha * 255 / 100;
            image_.setImageAlpha(t_value);
        }
    }
}
