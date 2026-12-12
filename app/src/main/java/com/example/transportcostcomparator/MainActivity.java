package com.example.transportcostcomparator;

import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

public class MainActivity extends BaseActivity {

    private Button btnStartCalculation;
    private Button btnListenToMe;
    private Button btnExit;
    private MediaPlayer mediaPlayer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnStartCalculation = findViewById(R.id.btnStartCalculation);
        btnListenToMe = findViewById(R.id.btnListenToMe);
        btnExit = findViewById(R.id.btnExit);

        btnStartCalculation.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, InputActivity.class)));

        btnListenToMe.setOnClickListener(v -> toggleAudio());
        btnExit.setOnClickListener(v -> finishAffinity());
    }

    /** First tap plays the recording, second tap stops it. */
    private void toggleAudio() {
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            stopAudio();
            return;
        }

        mediaPlayer = MediaPlayer.create(this, R.raw.transport_audio);
        if (mediaPlayer == null) {
            Toast.makeText(this, "Audio file not found.", Toast.LENGTH_SHORT).show();
            return;
        }
        mediaPlayer.setOnCompletionListener(mp -> stopAudio());
        mediaPlayer.start();
        btnListenToMe.setText("Stop Audio");
    }

    private void stopAudio() {
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
        btnListenToMe.setText("Listen to Me");
    }

    @Override
    protected void onStop() {
        super.onStop();
        stopAudio();   // don't keep playing when the screen is left
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }
}
