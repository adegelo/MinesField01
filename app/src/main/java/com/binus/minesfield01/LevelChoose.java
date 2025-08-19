package com.binus.minesfield01;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;

import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.initialization.InitializationStatus;
import com.google.android.gms.ads.initialization.OnInitializationCompleteListener;
import com.google.android.gms.ads.InterstitialAd;

public class LevelChoose extends AppCompatActivity {
    public static final String EXTRA_MESSAGE = "com.binus.minesfield01.MESSAGE";
    public static final String EXTRA_WID = "0";
    private InterstitialAd mInterstitialAd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_level_choose);

        MobileAds.initialize(this, new OnInitializationCompleteListener() {
            @Override
            public void onInitializationComplete(InitializationStatus initializationStatus) {
            }
        });

        mInterstitialAd = new InterstitialAd(this);
        mInterstitialAd.setAdUnitId("ca-app-pub-3674341168293027/8709286037");
        mInterstitialAd.loadAd(new AdRequest.Builder().build());

        AdView mAdView = findViewById(R.id.adView);
        AdRequest adRequest = new AdRequest.Builder().build();
        mAdView.loadAd(adRequest);

    }
    public void clickEasy(View view) {
        MyAdInter();
        Intent intent = new Intent(this, MainActivity.class);
        TextView editText = (TextView) findViewById(R.id.textView);
        editText.setText("easy");
        String message = editText.getText().toString();
        intent.putExtra(EXTRA_MESSAGE, message);
        ImageButton imb = findViewById(R.id.btEasy);
        Integer width = imb.getWidth();
        TextView widText = (TextView) findViewById(R.id.txWidth);
        widText.setText("0"+width);
        String sWidth = widText.getText().toString();
        intent.putExtra(EXTRA_WID, sWidth);
        startActivity(intent);
    }
    public void clickMedium(View view) {
        MyAdInter();
        Intent intent = new Intent(this, MainActivity.class);
        TextView editText = (TextView) findViewById(R.id.textView);
        editText.setText("medium");
        String message = editText.getText().toString();
        intent.putExtra(EXTRA_MESSAGE, message);
        ImageButton imb = findViewById(R.id.btMedium);
        Integer width = imb.getWidth();
        TextView widText = (TextView) findViewById(R.id.txWidth);
        widText.setText("0"+width);
        String sWidth = widText.getText().toString();
        intent.putExtra(EXTRA_WID, sWidth);
        startActivity(intent);
    }
    public void clickHard(View view) {
        MyAdInter();
        Intent intent = new Intent(this, MainActivity.class);
        TextView editText = (TextView) findViewById(R.id.textView);
        editText.setText("hard");
        String message = editText.getText().toString();
        intent.putExtra(EXTRA_MESSAGE, message);
        ImageButton imb = findViewById(R.id.btHard);
        Integer width = imb.getWidth();
        TextView widText = (TextView) findViewById(R.id.txWidth);
        widText.setText("0"+width);
        String sWidth = widText.getText().toString();
        intent.putExtra(EXTRA_WID, sWidth);
        startActivity(intent);
    }
    public void MyAdInter(){
        if (mInterstitialAd.isLoaded()) {
            mInterstitialAd.show();
        } else {
            Log.d("TAG", "The interstitial wasn't loaded yet.");
        }
    }

}