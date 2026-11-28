package com.example.model;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.IOException;
import java.io.InputStream;

public class MainActivity extends AppCompatActivity  implements ActivityResultCallback<Uri> {


    private Button btnGallery;
    private ImageView imageView;
    private TextView tvResult;
    private TextView tvConfidence;

    private ActivityResultLauncher<String> contentLauncher;
    private ImageClassifier imageClassifier;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        btnGallery = findViewById(R.id.btnPickImage);
        imageView = findViewById(R.id.ivSelectedImage);
        tvResult = findViewById(R.id.tvPredictionResult);
        tvConfidence = findViewById(R.id.tvProbabilities);

        btnGallery.setOnClickListener(this::getGalleryPhoto);
        contentLauncher = registerForActivityResult(new ActivityResultContracts.GetContent(), this);
        imageClassifier = new ImageClassifier(this);


    }


    private void getGalleryPhoto(View view) {
        contentLauncher.launch("image/*");
    }

    @Override
    public void onActivityResult(Uri uri) {
        if (uri == null) {
            Toast.makeText(this, "לא נבחרה תמונה", Toast.LENGTH_SHORT).show();
            return;
        }

        imageView.setImageURI(uri);

        try (InputStream inputStream = getContentResolver().openInputStream(uri)) {
            Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
            if (bitmap != null) {
                String[] result = imageClassifier.classifyImage(bitmap);
                tvResult.setText(result[0]);
                tvConfidence.setText(result[1]);
            }
        } catch (IOException e) {
            Toast.makeText(this, "שגיאה בטעינת התמונה", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

    }

}

