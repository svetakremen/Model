package com.example.model;

import android.content.Context;
import android.graphics.Bitmap;

import com.example.model.ml.ModelUnquant;

import org.tensorflow.lite.DataType;
import org.tensorflow.lite.support.tensorbuffer.TensorBuffer;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

public class ImageClassifier {

    private String[] classes = {"מגפיים", "סנדלים"};
    private Context context;
    private int imageSize = 224;
    private String[] result = new String[2];

    public ImageClassifier(Context context) {
        this.context = context;
    }

    public String[] classifyImage(Bitmap bitmap) {
        ModelUnquant model = null;
        try {
            // Convert to a fixed sized bitmap (224*224 pixels)
            Bitmap image = Bitmap.createScaledBitmap(bitmap, imageSize, imageSize, false);

            // Get the tf model
            model = ModelUnquant.newInstance(context);

            // Creates inputs for reference
            TensorBuffer inputFeature0 = TensorBuffer.createFixedSize(
                    new int[]{1, imageSize, imageSize, 3},
                    DataType.FLOAT32
            );
            ByteBuffer byteBuffer = ByteBuffer.allocateDirect(4 * imageSize * imageSize * 3);
            byteBuffer.order(ByteOrder.nativeOrder());

            int[] intValues = new int[imageSize * imageSize];
            // Read pixels values into the intValues array
            image.getPixels(intValues, 0, imageSize, 0, 0, imageSize, imageSize);

            // Convert the int values of colors to float values array
            int pixel = 0;
            for (int i = 0; i < imageSize; i++) {
                for (int j = 0; j < imageSize; j++) {
                    int val = intValues[pixel++]; // Get next pixel in RGB

                    byteBuffer.putFloat(((val >> 16) & 0xFF) * (1.f / 255.f)); // Red
                    byteBuffer.putFloat(((val >> 8) & 0xFF) * (1.f / 255.f));  // Green
                    byteBuffer.putFloat((val & 0xFF) * (1.f / 255.f));         // Blue
                }
            }
            inputFeature0.loadBuffer(byteBuffer);

            // Runs model inference and gets result
            ModelUnquant.Outputs outputs = model.process(inputFeature0);
            TensorBuffer outputFeature0 = outputs.getOutputFeature0AsTensorBuffer();

            float[] confidences = outputFeature0.getFloatArray();
            int maxPos = 0;
            float maxConfidence = 0;
            for (int i = 0; i < confidences.length; i++) {
                if (confidences[i] > maxConfidence) {
                    maxConfidence = confidences[i];
                    maxPos = i;
                }
            }

            // Get the most likely type of item
            result[0] = classes[maxPos];

            // Get confidence levels for all classification types
            String confLevels = "";
            for (int i = 0; i < classes.length; i++) {
                confLevels += String.format("%s: %.1f%%\n", classes[i], confidences[i] * 100);
            }
            result[1] = confLevels;

        } catch (IOException e) {
            result[0] = "Error";
            result[1] = e.getMessage();
        } finally {
            if (model != null) {
                // Releases model resources if no longer used
                model.close();
            }
        }

        return result;
    }
}
