package com.binus.minesfield01;

import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
// import android.widget.HorizontalScrollView;
import android.widget.ImageButton;
import android.widget.RadioButton;
// import android.widget.ScrollView;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.os.Vibrator;
import android.content.Context;
import android.os.Build;

// ADICIONE estas importações no topo do arquivo MainActivity.java:

import android.os.Handler;
import android.view.GestureDetector;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Toast;

// Se ainda der erro com OnTouchListener, adicione também:
import android.view.View.OnTouchListener;

import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.InterstitialAd;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.initialization.InitializationStatus;
import com.google.android.gms.ads.initialization.OnInitializationCompleteListener;
import com.google.android.material.snackbar.Snackbar;

import java.util.Objects;

import static java.lang.Math.round;

public class MainActivity extends AppCompatActivity {
    private Btn[][] Btn_X;
    private String rbAction;
    private Boolean mapShow = false;
    private Integer minesCount = 0;
    private Integer lines = 0;
    private Integer columns = 0;
    private Integer minesBegin = 0;
    private Integer timeSeconds;
    private CountDownTimer Timer;
    private InterstitialAd mInterstitialAd;
    private Integer Lwidth;
    // Adicione estas variáveis na sua classe MainActivity:
    private long timeRemaining = 0; // tempo restante em milissegundos
    private boolean isTimerRunning = false;
    private boolean showTips = true; // Para controlar se mostra dicas
    private GestureDetector gestureDetector;
    private Vibrator vibrator;



    public class Btn {
        Integer BtnId;
        Boolean BtnBomb;
        Integer BtnNumber;
        Boolean BtnClosed;
        Boolean BtnStarted;
        Integer BtnL;
        Integer BtnC;
        Boolean BtnExploded;
        Boolean BtnFound;
        Boolean BtnDoubt;

        private Handler longPressHandler = new Handler();
        private Runnable longPressRunnable;
        private boolean isLongPressTriggered = false;

        @SuppressLint("UseCompatLoadingForDrawables")
        @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
        public Btn(Integer Id, Context context, Integer tbRowP, Integer btl, Integer btc, Integer size ) {
            BtnL = btl;
            BtnC = btc;
            BtnId = Id;
            BtnBomb = false;
            BtnNumber = 0;
            BtnClosed = true;
            BtnStarted = false;
            BtnExploded = false;
            BtnFound = false;
            BtnDoubt = false;

            ImageButton imb = new ImageButton(context);
            TableRow seuLayout = (TableRow) findViewById(tbRowP);
            seuLayout.addView(imb);
            imb.setId(BtnId);
            imb.setLayoutParams(new TableRow.LayoutParams(size, size,1));
            imb.setAdjustViewBounds(true);
            imb.setContentDescription(getString(R.string.mine_content));

            // Configure gesture detector para este botão
            final GestureDetector buttonGestureDetector = new GestureDetector(context, new GestureDetector.SimpleOnGestureListener() {
                @Override
                public boolean onSingleTapConfirmed(MotionEvent e) {
                    // Toque simples - revelar
                    performSingleTap();
                    return true;
                }

                @Override
                public boolean onDoubleTap(MotionEvent e) {
                    // Toque duplo - marcar dúvida
                    performDoubleTap();
                    return true;
                }

                @Override
                public boolean onDown(MotionEvent e) {
                    startLongPressDetection();
                    return true;
                }
            });

            imb.setOnTouchListener(new View.OnTouchListener() {
                @Override
                public boolean onTouch(View v, MotionEvent event) {
                    if (event.getAction() == MotionEvent.ACTION_UP ||
                            event.getAction() == MotionEvent.ACTION_CANCEL) {
                        cancelLongPressDetection();
                    }
                    return buttonGestureDetector.onTouchEvent(event);
                }
            });

            imb.setPadding(0,0,0,0);
            imb.setScaleType(ImageButton.ScaleType.FIT_CENTER);
            imb.setImageDrawable(getDrawable(R.drawable.btn_closed));
        }

        private void startLongPressDetection() {
            isLongPressTriggered = false;
            longPressRunnable = new Runnable() {
                @Override
                public void run() {
                    if (!isLongPressTriggered) {
                        isLongPressTriggered = true;
                        performLongPress();
                    }
                }
            };
            longPressHandler.postDelayed(longPressRunnable, 500); // 500ms para long press
        }

        private void cancelLongPressDetection() {
            if (longPressRunnable != null) {
                longPressHandler.removeCallbacks(longPressRunnable);
            }
        }

        // Toque simples - Revelar célula
        @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
        private void performSingleTap() {
            if (!BtnStarted || !BtnClosed || BtnFound) return;

            // Feedback tátil suave para revelar
            performCustomHapticFeedback(HapticType.LIGHT_TAP);

            rbAction = "View";
            revealCell();

            if (showTips && getRevealedCount() == 1) {
                showTip("Toque longo para marcar bandeira 🚩");
            }
        }

        // Toque longo - Marcar/desmarcar bandeira
        @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
        private void performLongPress() {
            if (!BtnStarted || !BtnClosed) return;

            boolean wasMarked = BtnFound;

            toggleFlag();

            // Feedback diferente para marcar vs desmarcar
            if (BtnFound && !wasMarked) {
                // Marcando bandeira - vibração forte e curta
                performCustomHapticFeedback(HapticType.FLAG_MARK);
                if (showTips && getFlaggedCount() == 1) {
                    showTip("Bandeira marcada! 🚩 Toque longo novamente para remover");
                }
            } else if (!BtnFound && wasMarked) {
                // Desmarcando bandeira - vibração dupla suave
                performCustomHapticFeedback(HapticType.FLAG_UNMARK);
                if (showTips) {
                    showTip("Bandeira removida! ✓");
                }
            }
        }

        // Toque duplo - Marcar/desmarcar dúvida
        @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
        private void performDoubleTap() {
            if (!BtnStarted || !BtnClosed) return;

            // Feedback tátil médio
            ImageButton imb = findViewById(BtnId);
            imb.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);

            toggleDoubt();

            if (showTips && getDoubtCount() == 1) {
                showTip("Toque simples para revelar células 👁️");
            }
        }

        @SuppressLint("UseCompatLoadingForDrawables")
        @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
        private void revealCell() {
            ImageButton imb = findViewById(BtnId);
            BtnClosed = false;

            if (BtnBomb) {
                imb.setImageDrawable(getDrawable(R.drawable.btn_bomb_explod));
                BtnExploded = true;
                BombExplod();
            } else {
                Drawable number;
                switch (BtnNumber) {
                    case 0:
                        number = getDrawable(R.drawable.btn_empty);
                        imb.setImageDrawable(number);
                        this.emptyOpen();
                        break;
                    case 1:
                        number = getDrawable(R.drawable.btn_1);
                        imb.setImageDrawable(number);
                        break;
                    case 2:
                        number = getDrawable(R.drawable.btn_2);
                        imb.setImageDrawable(number);
                        break;
                    case 3:
                        number = getDrawable(R.drawable.btn_3);
                        imb.setImageDrawable(number);
                        break;
                    case 4:
                        number = getDrawable(R.drawable.btn_4);
                        imb.setImageDrawable(number);
                        break;
                    case 5:
                        number = getDrawable(R.drawable.btn_5);
                        imb.setImageDrawable(number);
                        break;
                    case 6:
                        number = getDrawable(R.drawable.btn_6);
                        imb.setImageDrawable(number);
                        break;
                    case 7:
                        number = getDrawable(R.drawable.btn_7);
                        imb.setImageDrawable(number);
                        break;
                    case 8:
                        number = getDrawable(R.drawable.btn_8);
                        imb.setImageDrawable(number);
                        break;
                }
                if (WinCheck()) {
                    Win();
                }
            }
        }

        @SuppressLint("UseCompatLoadingForDrawables")
        @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
        private void toggleFlag() {
            ImageButton imb = findViewById(BtnId);

            if (BtnFound) {
                // Remove bandeira
                rbAction = "Clear";
                imb.setImageDrawable(getDrawable(R.drawable.btn_closed));
                BtnFound = false;
                BtnDoubt = false;
                minesCount++;
            } else {
                // Coloca bandeira
                rbAction = "Check";
                imb.setImageDrawable(getDrawable(R.drawable.btn_found));
                BtnFound = true;
                BtnDoubt = false;
                minesCount--;
            }
            setMinesLeft(minesCount);
        }

        @SuppressLint("UseCompatLoadingForDrawables")
        @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
        private void toggleDoubt() {
            ImageButton imb = findViewById(BtnId);

            if (BtnDoubt) {
                // Remove dúvida
                rbAction = "Clear";
                imb.setImageDrawable(getDrawable(R.drawable.btn_closed));
                BtnDoubt = false;
            } else {
                // Coloca dúvida (remove bandeira se houver)
                if (BtnFound) {
                    minesCount++;
                    BtnFound = false;
                }
                rbAction = "Doubt";
                imb.setImageDrawable(getDrawable(R.drawable.btn_doubt));
                BtnDoubt = true;
                setMinesLeft(minesCount);
            }
        }

        @SuppressLint("UseCompatLoadingForDrawables")
        @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
        public void setStart() {
            this.setBtnClosed(true);
            BtnStarted = true;
            BtnBomb = false;
            BtnNumber = 0;
            BtnExploded = false;
            BtnFound = false;

        }

        @SuppressLint("UseCompatLoadingForDrawables")
        @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
        public void setBtnClosed(Boolean btnClosed) {
            BtnClosed = btnClosed;
            if (BtnClosed) {
                ImageButton ImgBtn = findViewById(BtnId);
                ImgBtn.setImageDrawable(getDrawable(R.drawable.btn_closed));
            }
        }

        @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
        public void emptyOpen(){
            int l = BtnL;
            int c = BtnC;
            if (l==0){
                if(c==0){
                    Btn_X[l+1][c]  .BtnClick();
                    Btn_X[l+1][c+1].BtnClick();
                    Btn_X[l]  [c+1].BtnClick();
                } else if (c==(columns-1)) {
                    Btn_X[l+1][c]  .BtnClick();
                    Btn_X[l+1][c-1].BtnClick();
                    Btn_X[l]  [c-1].BtnClick();
                } else {
                    Btn_X[l+1][c]  .BtnClick();
                    Btn_X[l+1][c-1].BtnClick();
                    Btn_X[l+1][c+1].BtnClick();
                    Btn_X[l]  [c-1].BtnClick();
                    Btn_X[l]  [c+1].BtnClick();
                }
            } else if (l==(lines-1)){
                if(c==0){
                    Btn_X[l-1][c]  .BtnClick();
                    Btn_X[l-1][c+1].BtnClick();
                    Btn_X[l]  [c+1].BtnClick();
                } else if (c==(columns-1)) {
                    Btn_X[l-1][c]  .BtnClick();
                    Btn_X[l-1][c-1].BtnClick();
                    Btn_X[l]  [c-1].BtnClick();
                } else {
                    Btn_X[l-1][c]  .BtnClick();
                    Btn_X[l-1][c-1].BtnClick();
                    Btn_X[l-1][c+1].BtnClick();
                    Btn_X[l]  [c-1].BtnClick();
                    Btn_X[l]  [c+1].BtnClick();
                }
            } else {
                if(c==0){
                    Btn_X[l+1][c]  .BtnClick();
                    Btn_X[l+1][c+1].BtnClick();
                    Btn_X[l]  [c+1].BtnClick();
                    Btn_X[l-1][c]  .BtnClick();
                    Btn_X[l-1][c+1].BtnClick();
                } else if (c==(columns-1)) {
                    Btn_X[l+1][c]  .BtnClick();
                    Btn_X[l+1][c-1].BtnClick();
                    Btn_X[l]  [c-1].BtnClick();
                    Btn_X[l-1][c]  .BtnClick();
                    Btn_X[l-1][c-1].BtnClick();
                } else {
                    Btn_X[l+1][c]  .BtnClick();
                    Btn_X[l+1][c-1].BtnClick();
                    Btn_X[l+1][c+1].BtnClick();
                    Btn_X[l]  [c-1].BtnClick();
                    Btn_X[l]  [c+1].BtnClick();
                    Btn_X[l-1][c]  .BtnClick();
                    Btn_X[l-1][c-1].BtnClick();
                    Btn_X[l-1][c+1].BtnClick();
                }
            }
        }

        @SuppressLint("UseCompatLoadingForDrawables")
        @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
        public void setBtnBomb(Boolean btnBomb) {
            BtnBomb = btnBomb;
            if (mapShow) {
                ImageButton ImgBtn = findViewById(BtnId);
                ImgBtn.setImageDrawable(getDrawable(R.drawable.btn_bomb));
            }

        }

        @SuppressLint("UseCompatLoadingForDrawables")
        @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
        public void setBtnNumber(Integer l, Integer c) {
            int btnNumber = 0;
            if (!BtnBomb) {
                if (l==0){
                    if(c==0){
                        if (Btn_X[l+1][c].BtnBomb) {btnNumber++;}
                        if (Btn_X[l+1][c+1].BtnBomb) {btnNumber++;}
                        if (Btn_X[l][c+1].BtnBomb) {btnNumber++;}
                    } else if (c==(columns-1)) {
                        if (Btn_X[l+1][c].BtnBomb) {btnNumber++;}
                        if (Btn_X[l+1][c-1].BtnBomb) {btnNumber++;}
                        if (Btn_X[l][c-1].BtnBomb) {btnNumber++;}
                    } else {
                        if (Btn_X[l+1][c].BtnBomb) {btnNumber++;}
                        if (Btn_X[l+1][c-1].BtnBomb) {btnNumber++;}
                        if (Btn_X[l+1][c+1].BtnBomb) {btnNumber++;}
                        if (Btn_X[l][c-1].BtnBomb) {btnNumber++;}
                        if (Btn_X[l][c+1].BtnBomb) {btnNumber++;}
                    }
                } else if (l==(lines-1)){
                    if(c==0){
                        if (Btn_X[l-1][c].BtnBomb) {btnNumber++;}
                        if (Btn_X[l-1][c+1].BtnBomb) {btnNumber++;}
                        if (Btn_X[l][c+1].BtnBomb) {btnNumber++;}
                    } else if (c==(columns-1)) {
                        if (Btn_X[l-1][c].BtnBomb) {btnNumber++;}
                        if (Btn_X[l-1][c-1].BtnBomb) {btnNumber++;}
                        if (Btn_X[l][c-1].BtnBomb) {btnNumber++;}
                    } else {
                        if (Btn_X[l-1][c].BtnBomb) {btnNumber++;}
                        if (Btn_X[l-1][c-1].BtnBomb) {btnNumber++;}
                        if (Btn_X[l-1][c+1].BtnBomb) {btnNumber++;}
                        if (Btn_X[l][c-1].BtnBomb) {btnNumber++;}
                        if (Btn_X[l][c+1].BtnBomb) {btnNumber++;}
                    }
                } else {
                    if(c==0){
                        if (Btn_X[l+1][c].BtnBomb) {btnNumber++;}
                        if (Btn_X[l+1][c+1].BtnBomb) {btnNumber++;}
                        if (Btn_X[l][c+1].BtnBomb) {btnNumber++;}
                        if (Btn_X[l-1][c].BtnBomb) {btnNumber++;}
                        if (Btn_X[l-1][c+1].BtnBomb) {btnNumber++;}
                    } else if (c==(columns-1)) {
                        if (Btn_X[l+1][c].BtnBomb) {btnNumber++;}
                        if (Btn_X[l+1][c-1].BtnBomb) {btnNumber++;}
                        if (Btn_X[l][c-1].BtnBomb) {btnNumber++;}
                        if (Btn_X[l-1][c].BtnBomb) {btnNumber++;}
                        if (Btn_X[l-1][c-1].BtnBomb) {btnNumber++;}
                    } else {
                        if (Btn_X[l+1][c].BtnBomb) {btnNumber++;}
                        if (Btn_X[l+1][c-1].BtnBomb) {btnNumber++;}
                        if (Btn_X[l+1][c+1].BtnBomb) {btnNumber++;}
                        if (Btn_X[l][c-1].BtnBomb) {btnNumber++;}
                        if (Btn_X[l][c+1].BtnBomb) {btnNumber++;}
                        if (Btn_X[l-1][c].BtnBomb) {btnNumber++;}
                        if (Btn_X[l-1][c-1].BtnBomb) {btnNumber++;}
                        if (Btn_X[l-1][c+1].BtnBomb) {btnNumber++;}
                    }
                }
                BtnNumber = btnNumber;
                if (mapShow) {
                    ImageButton ImgBtn = findViewById(BtnId);
                    switch (BtnNumber) {
                        case 0:
                            ImgBtn.setImageDrawable(getDrawable(R.drawable.btn_empty));
                            break;
                        case 1:
                            ImgBtn.setImageDrawable(getDrawable(R.drawable.btn_1));
                            break;
                        case 2:
                            ImgBtn.setImageDrawable(getDrawable(R.drawable.btn_2));
                            break;
                        case 3:
                            ImgBtn.setImageDrawable(getDrawable(R.drawable.btn_3));
                            break;
                        case 4:
                            ImgBtn.setImageDrawable(getDrawable(R.drawable.btn_4));
                            break;
                        case 5:
                            ImgBtn.setImageDrawable(getDrawable(R.drawable.btn_5));
                            break;
                        case 6:
                            ImgBtn.setImageDrawable(getDrawable(R.drawable.btn_6));
                            break;
                        case 7:
                            ImgBtn.setImageDrawable(getDrawable(R.drawable.btn_7));
                            break;
                        case 8:
                            ImgBtn.setImageDrawable(getDrawable(R.drawable.btn_8));
                            break;
                        default:
                            ImgBtn.setImageDrawable(getDrawable(R.drawable.btn_doubt));
                            break;
                    }
                }
            }
        }


        @SuppressLint({"UseCompatLoadingForDrawables", "SetTextI18n"})
        @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
        public void BtnClick () {
            ImageButton ImgBtn = findViewById(BtnId);
            if (BtnClosed && BtnStarted) {
                Drawable number;
                switch (rbAction) {
                    case "View":
                        if (!BtnFound) {
                            BtnClosed = false;
                            if (BtnBomb) {
                                number = getDrawable(R.drawable.btn_bomb_explod);
                                ImgBtn.setImageDrawable(number);
                                BtnExploded = true;
                                BombExplod();
                            } else {

                                switch (BtnNumber) {
                                    case 0:
                                        number = getDrawable(R.drawable.btn_empty);
                                        ImgBtn.setImageDrawable(number);
                                        this.emptyOpen();
                                        break;
                                    case 1:
                                        number = getDrawable(R.drawable.btn_1);
                                        ImgBtn.setImageDrawable(number);
                                        break;
                                    case 2:
                                        number = getDrawable(R.drawable.btn_2);
                                        ImgBtn.setImageDrawable(number);
                                        break;
                                    case 3:
                                        number = getDrawable(R.drawable.btn_3);
                                        ImgBtn.setImageDrawable(number);
                                        break;
                                    case 4:
                                        number = getDrawable(R.drawable.btn_4);
                                        ImgBtn.setImageDrawable(number);
                                        break;
                                    case 5:
                                        number = getDrawable(R.drawable.btn_5);
                                        ImgBtn.setImageDrawable(number);
                                        break;
                                    case 6:
                                        number = getDrawable(R.drawable.btn_6);
                                        ImgBtn.setImageDrawable(number);
                                        break;
                                    case 7:
                                        number = getDrawable(R.drawable.btn_7);
                                        ImgBtn.setImageDrawable(number);
                                        break;
                                    case 8:
                                        number = getDrawable(R.drawable.btn_8);
                                        ImgBtn.setImageDrawable(number);
                                        break;
                                    default:
                                        throw new IllegalStateException("Unexpected value: " + BtnNumber);
                                }
                                if (WinCheck()) {
                                    Win();
                                }
                            }
                        }
                        break;
                    case "Check":
                        number = getDrawable(R.drawable.btn_found);
                        ImgBtn.setImageDrawable(number);
                        if (!BtnFound) {
                            minesCount--;
                            setMinesLeft(minesCount);
                        }
                        BtnFound = true;
                        break;
                    case "Doubt":
                        number = getDrawable(R.drawable.btn_doubt);
                        ImgBtn.setImageDrawable(number);
                        if (BtnFound) {
                            minesCount++;
                            setMinesLeft(minesCount);
                        }
                        BtnFound = false;
                        break;
                    case "Clear":
                        number = getDrawable(R.drawable.btn_closed);
                        ImgBtn.setImageDrawable(number);
                        if (BtnFound) {
                            minesCount++;
                            setMinesLeft(minesCount);
                        }
                        BtnFound = false;
                        break;
                    default:
                        throw new IllegalStateException("Unexpected value: " + rbAction);
                }
            }
        }
    }

    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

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

        // Inicializa o vibrator
        vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);

        Intent intent = getIntent();
        String message = intent.getStringExtra(LevelChoose.EXTRA_MESSAGE);
        Lwidth = Integer.valueOf(Objects.requireNonNull(intent.getStringExtra(LevelChoose.EXTRA_WID)));
        // For tests - mapShow = true;
        //mapShow = true;

        ImageButton btnTips = findViewById(R.id.btnTips);
        if (showTips) {
            btnTips.setColorFilter(getColor(R.color.color02));
        } else {
            btnTips.setColorFilter(getColor(android.R.color.darker_gray));
        }

        if (message != null) {
            setLevel(message);
            setMinesLeft(minesBegin);
            setTimeLeft(timeSeconds);
            generateMap();
            Snackbar mySnackbar = Snackbar.make(findViewById(R.id.tbL01), message + Lwidth, Snackbar.LENGTH_LONG);
            mySnackbar.show();
        }

    }

    @SuppressLint("UseCompatLoadingForDrawables")
    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    public void StartClick(View view){
        for (int l = 0;l <= (lines-1); l++) {
            for (int c = 0; c <= (columns-1); c++) {
                Btn_X[l][c].setStart();
            }
        }
        minesCount = minesBegin;
        MinesMapDef(minesCount);

        ImageButton ImgBtn = findViewById(R.id.btStart);
        ImgBtn.setImageDrawable(getDrawable(R.drawable.btn_start));

        TwoDimensionalScrollView customScroll = findViewById(R.id.customScrollView);
        customScroll.scrollTo(0, 0);

        cancelTimer();
        startTimer(timeSeconds);

        // Mostra dica inicial
        if (showTips) {
            showTip("Toque simples para revelar, toque longo para bandeira 🚩");
        }
    }

    public void RbViewClick(View view){
        rbAction = "View";
    }
    public void RbCheckClick(View view){
        rbAction = "Check";
    }
    public void RbDoubtClick(View view){
        rbAction = "Doubt";
    }
    public void RbClearClick(View view){
        rbAction = "Clear";
    }
    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    public void MinesMapDef(Integer MinesP) {
        int i = 1;
        setMinesLeft(MinesP);
        while (i <= MinesP) {
            int l = getRandomNumber(0, (lines-1));
            int c = getRandomNumber(0, (columns-1));
            if (!Btn_X[l][c].BtnBomb) {
                Btn_X[l][c].setBtnBomb(true);
                if (l==0) {
                    if (c == 0) {
                        Btn_X[l][c + 1].setBtnNumber(l,c+1);
                        Btn_X[l + 1][c].setBtnNumber(l+1,c);
                        Btn_X[l + 1][c + 1].setBtnNumber(l+1,c+1);
                    } else if (c == (columns-1)) {
                        Btn_X[l][c - 1].setBtnNumber(l,c-1);
                        Btn_X[l + 1][c - 1].setBtnNumber(l+1,c-1);
                        Btn_X[l + 1][c].setBtnNumber(l+1,c);
                    } else {
                        Btn_X[l][c - 1].setBtnNumber(l,c-1);
                        Btn_X[l][c + 1].setBtnNumber(l,c+1);
                        Btn_X[l + 1][c - 1].setBtnNumber(l+1,c-1);
                        Btn_X[l + 1][c].setBtnNumber(l+1,c);
                        Btn_X[l + 1][c + 1].setBtnNumber(l+1,c+1);
                    }
                } else if (l==(lines-1)) {
                    if (c == 0) {
                        Btn_X[l][c + 1].setBtnNumber(l,c+1);
                        Btn_X[l - 1][c].setBtnNumber(l-1,c);
                        Btn_X[l - 1][c + 1].setBtnNumber(l-1,c+1);
                    } else if (c == (columns-1)) {
                        Btn_X[l][c - 1].setBtnNumber(l,c-1);
                        Btn_X[l - 1][c - 1].setBtnNumber(l-1,c-1);
                        Btn_X[l - 1][c].setBtnNumber(l-1,c);
                    } else {
                        Btn_X[l][c - 1].setBtnNumber(l,c-1);
                        Btn_X[l][c + 1].setBtnNumber(l,c+1);
                        Btn_X[l - 1][c - 1].setBtnNumber(l-1,c-1);
                        Btn_X[l - 1][c].setBtnNumber(l-1,c);
                        Btn_X[l - 1][c + 1].setBtnNumber(l-1,c+1);
                    }
                } else {
                    if (c == 0) {
                        Btn_X[l][c + 1].setBtnNumber(l,c+1);
                        Btn_X[l - 1][c].setBtnNumber(l-1,c);
                        Btn_X[l - 1][c + 1].setBtnNumber(l-1,c+1);
                        Btn_X[l + 1][c].setBtnNumber(l+1,c);
                        Btn_X[l + 1][c + 1].setBtnNumber(l+1,c+1);
                    } else if (c == (columns-1)) {
                        Btn_X[l][c - 1].setBtnNumber(l,c-1);
                        Btn_X[l - 1][c - 1].setBtnNumber(l-1,c-1);
                        Btn_X[l - 1][c].setBtnNumber(l-1,c);
                        Btn_X[l + 1][c - 1].setBtnNumber(l+1,c-1);
                        Btn_X[l + 1][c].setBtnNumber(l+1,c);
                    } else {
                        Btn_X[l][c - 1].setBtnNumber(l,c-1);
                        Btn_X[l][c + 1].setBtnNumber(l,c+1);
                        Btn_X[l - 1][c - 1].setBtnNumber(l-1,c-1);
                        Btn_X[l - 1][c].setBtnNumber(l-1,c);
                        Btn_X[l - 1][c + 1].setBtnNumber(l-1,c+1);
                        Btn_X[l + 1][c - 1].setBtnNumber(l+1,c-1);
                        Btn_X[l + 1][c].setBtnNumber(l+1,c);
                        Btn_X[l + 1][c + 1].setBtnNumber(l+1,c+1);
                    }
                }

                i++;
            }
        }

    }
    @SuppressLint("UseCompatLoadingForDrawables")
    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    public void BombExplod(){
        // Feedback tátil de explosão
        performCustomHapticFeedback(HapticType.BOMB_EXPLODE);

        for (int l = 0;l <= (lines-1); l++) {
            for (int c = 0; c <= (columns-1); c++) {
                Btn_X[l][c].BtnStarted = false;
                if (Btn_X[l][c].BtnBomb && !Btn_X[l][c].BtnExploded && !Btn_X[l][c].BtnFound) {
                    ImageButton ImgBtn = findViewById(Btn_X[l][c].BtnId);
                    ImgBtn.setImageDrawable(getDrawable(R.drawable.btn_bomb));
                }
                if (!Btn_X[l][c].BtnBomb && Btn_X[l][c].BtnFound) {
                    ImageButton ImgBtn = findViewById(Btn_X[l][c].BtnId);
                    ImgBtn.setImageDrawable(getDrawable(R.drawable.btn_bomb_wrong));
                }
            }
        }
        cancelTimer();
        ImageButton ImgBtn = findViewById(R.id.btStart);
        ImgBtn.setImageDrawable(getDrawable(R.drawable.btn_loose));

        if (showTips) {
            showTip("💥 Boom! Tente novamente!");
        }
    }

    public Boolean WinCheck(){
        boolean check = false;
        int count = 0;
        for (int l = 0;l <= (lines-1); l++) {
            for (int c = 0; c <= (columns-1); c++) {
                if (!Btn_X[l][c].BtnBomb) {
                    if (Btn_X[l][c].BtnClosed) {
                        count++;
                    }
                }
            }
        }
        if (count == 0) {
            check = true;
        }
        return check;
    }
    @SuppressLint("UseCompatLoadingForDrawables")
    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    public void Win(){
        // Feedback tátil de vitória
        performCustomHapticFeedback(HapticType.WIN_GAME);

        for (int l = 0;l <= (lines-1); l++) {
            for (int c = 0; c <= (columns-1); c++) {
                Btn_X[l][c].BtnStarted = false;
                if (Btn_X[l][c].BtnBomb && !Btn_X[l][c].BtnExploded) {
                    ImageButton ImgBtn = findViewById(Btn_X[l][c].BtnId);
                    ImgBtn.setImageDrawable(getDrawable(R.drawable.btn_found));
                }
            }
        }
        ImageButton ImgBtn = findViewById(R.id.btStart);
        ImgBtn.setImageDrawable(getDrawable(R.drawable.btn_won));
        setMinesLeft(0);
        cancelTimer();

        if (showTips) {
            showTip("🎉 Parabéns! Você venceu!");
        }
    }

    public void setMinesLeft(int MinesP) {
        TextView TxtMines = findViewById(R.id.txMinesLeft);
        String mines;
        mines = String.valueOf(MinesP);
        if (mines.length() == 1) {
            mines = "00" + mines;
        } else if (mines.length() == 2) {
            mines = "0" + mines;
        }
        TxtMines.setText(mines);
    }

    public void setTimeLeft(int TimeP) {
        TextView TxtTime = findViewById(R.id.txTimeElapsed);
        String time;
        time = String.valueOf(TimeP);
        if (time.length() == 1) {
            time = "00" + time;
        } else if (time.length() == 2) {
            time = "0" + time;
        }
        TxtTime.setText(time);
    }
    // Modifique o método startTimer:
    public void startTimer(int time) {
        timeRemaining = time * 1000; // converte para milissegundos
        isTimerRunning = true;

        Timer = new CountDownTimer(timeRemaining, 1000) {
            public void onTick(long millisUntilFinished) {
                timeRemaining = millisUntilFinished;
                setTimeLeft((int) (millisUntilFinished / 1000));
            }

            @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
            public void onFinish() {
                isTimerRunning = false;
                timeRemaining = 0;
                BombExplod();
            }
        };
        Timer.start();
    }
    /*
    public void startTimer(int time) {
        Timer = new CountDownTimer(time * 1000, 1000) {
            public void onTick(long millisUntilFinished) {
                setTimeLeft((int) (millisUntilFinished / 1000));
            }
            @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
            public void onFinish() {
                BombExplod();
            }
        };
        Timer.start();
    }
    */
    // Modifique o método cancelTimer:
    public void cancelTimer() {
        if(Timer != null) {
            Timer.cancel();
        }
        isTimerRunning = false;
        timeRemaining = 0;
        MyAdInter();
    }
    /*
    public void cancelTimer() {
        if(Timer!=null)
            Timer.cancel();
        MyAdInter();
    }
    */
    // Adicione este método para pausar o timer:
    private void pauseTimer() {
        if (Timer != null && isTimerRunning) {
            Timer.cancel();
        }
    }

    // Adicione este método para retomar o timer:
    private void resumeTimer() {
        if (isTimerRunning && timeRemaining > 0) {
            Timer = new CountDownTimer(timeRemaining, 1000) {
                public void onTick(long millisUntilFinished) {
                    timeRemaining = millisUntilFinished;
                    setTimeLeft((int) (millisUntilFinished / 1000));
                }

                @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
                public void onFinish() {
                    isTimerRunning = false;
                    timeRemaining = 0;
                    BombExplod();
                }
            };
            Timer.start();
        }
    }

    // Adicione estes métodos de ciclo de vida:
    @Override
    protected void onPause() {
        super.onPause();
        pauseTimer(); // Pausa o timer quando a app sai de foco
    }

    @Override
    protected void onResume() {
        super.onResume();
        resumeTimer(); // Retoma o timer quando a app volta ao foco
    }

    @Override
    protected void onStop() {
        super.onStop();
        pauseTimer(); // Garante que o timer está pausado quando a app é minimizada
    }

    public int getRandomNumber(int min, int max) {
        return (int) ((Math.random() * (max - min)) + min);
    }

    public void setLevel(String msg){
        switch (msg) {
            case "easy":
                minesBegin = 10;
                lines = 10;
                columns = 10;
                timeSeconds = 100;
                break;
            case "medium":
                minesBegin = 50;
                lines = 20;
                columns = 20;
                timeSeconds = 400;
                break;
            case "hard":
                minesBegin = 150;
                lines = 30;
                columns = 30;
                timeSeconds = 700;
                break;
            default:
                minesBegin = 1;
                lines = 10;
                columns = 10;
                timeSeconds = 10;
                break;
        }
    }

    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    public void generateMap(){
        TableLayout tbL = (TableLayout) findViewById(R.id.tbL01);
        int idR = 100000;
        int idB;
        int btnSize = round(Lwidth / 11);
        Timer = null;
        TableRow tbR;
        Btn_X = new Btn[lines][columns];
        for (int l = 0; l <= (lines-1); l++) {
            tbR = new TableRow(this);
            tbL.addView(tbR);
            tbR.setId(idR);
            tbR.setLayoutParams(new TableRow.LayoutParams(TableRow.LayoutParams.WRAP_CONTENT, TableRow.LayoutParams.WRAP_CONTENT,1));
            tbR.setGravity(Gravity.CENTER);
            //tbR.setWeightSum(10);
            tbR.setMinimumHeight(48);
            idB = idR+1;
            for (int c = 0;c <= (columns-1); c++){
                Btn_X[l][c] = new Btn((idB+c), this, tbR.getId(),l,c,btnSize);
            }
            idR=idR+1000;
        }
    }

    private void showTip(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private int getRevealedCount() {
        int count = 0;
        for (int l = 0; l < lines; l++) {
            for (int c = 0; c < columns; c++) {
                if (!Btn_X[l][c].BtnClosed) count++;
            }
        }
        return count;
    }

    private int getFlaggedCount() {
        int count = 0;
        for (int l = 0; l < lines; l++) {
            for (int c = 0; c < columns; c++) {
                if (Btn_X[l][c].BtnFound) count++;
            }
        }
        return count;
    }

    private int getDoubtCount() {
        int count = 0;
        for (int l = 0; l < lines; l++) {
            for (int c = 0; c < columns; c++) {
                if (Btn_X[l][c].BtnDoubt) count++;
            }
        }
        return count;
    }

    @RequiresApi(api = Build.VERSION_CODES.LOLLIPOP)
    public void toggleTips(View view) {
        showTips = !showTips;

        ImageButton btnTips = findViewById(R.id.btnTips);

        if (showTips) {
            btnTips.setImageResource(android.R.drawable.ic_dialog_info);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                btnTips.setColorFilter(getColor(R.color.color02)); // Cor ativa
            }
            showTip("Dicas ativadas! 💡");

            // Mostra resumo dos gestos
            showGestureHelp();
        } else {
            btnTips.setImageResource(android.R.drawable.ic_dialog_info);
            btnTips.setColorFilter(getColor(android.R.color.darker_gray)); // Cor inativa
            showTip("Dicas desativadas");
        }
    }

    private void showGestureHelp() {
        String helpText = "GESTOS:\n" +
                "👆 Toque simples = Revelar\n" +
                "👆🏻 Toque longo = Bandeira 🚩\n" +
                "👆🏻👆🏻 Toque duplo = Dúvida ❓";

        Toast.makeText(this, helpText, Toast.LENGTH_LONG).show();
    }

    // Enum para tipos de feedback tátil
    private enum HapticType {
        LIGHT_TAP,      // Revelar célula
        FLAG_MARK,      // Marcar bandeira
        FLAG_UNMARK,    // Desmarcar bandeira
        BOMB_EXPLODE,   // Bomba explodiu
        WIN_GAME        // Ganhou o jogo
    }

    // Método principal para feedback tátil customizado
    private void performCustomHapticFeedback(HapticType type) {
        if (vibrator == null || !vibrator.hasVibrator()) {
            return; // Dispositivo não suporta vibração
        }

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                // API 26+ - Vibração mais precisa
                performModernHapticFeedback(type);
            } else {
                // API < 26 - Vibração tradicional
                performLegacyHapticFeedback(type);
            }
        } catch (Exception e) {
            // Fallback se der erro
            performBasicHapticFeedback();
        }
    }

    // Feedback para dispositivos modernos (API 26+)
    @RequiresApi(api = Build.VERSION_CODES.O)
    private void performModernHapticFeedback(HapticType type) {
        android.os.VibrationEffect effect;

        switch (type) {
            case LIGHT_TAP:
                // Toque suave para revelar
                effect = android.os.VibrationEffect.createOneShot(30,
                        android.os.VibrationEffect.DEFAULT_AMPLITUDE / 3);
                break;

            case FLAG_MARK:
                // Vibração forte para marcar bandeira
                effect = android.os.VibrationEffect.createOneShot(80,
                        android.os.VibrationEffect.DEFAULT_AMPLITUDE);
                break;

            case FLAG_UNMARK:
                // Vibração dupla suave para desmarcar
                long[] pattern = {0, 40, 50, 40};
                int[] amplitudes = {0, 100, 0, 60};
                effect = android.os.VibrationEffect.createWaveform(pattern, amplitudes, -1);
                break;

            case BOMB_EXPLODE:
                // Vibração longa e forte para explosão
                effect = android.os.VibrationEffect.createOneShot(300,
                        android.os.VibrationEffect.DEFAULT_AMPLITUDE);
                break;

            case WIN_GAME:
                // Padrão de vitória - 3 vibrações curtas
                long[] winPattern = {0, 100, 100, 100, 100, 100};
                effect = android.os.VibrationEffect.createWaveform(winPattern, -1);
                break;

            default:
                effect = android.os.VibrationEffect.createOneShot(50,
                        android.os.VibrationEffect.DEFAULT_AMPLITUDE / 2);
        }

        vibrator.vibrate(effect);
    }

    // Feedback para dispositivos antigos (API < 26)
    @SuppressWarnings("deprecation")
    private void performLegacyHapticFeedback(HapticType type) {
        switch (type) {
            case LIGHT_TAP:
                vibrator.vibrate(30);
                break;

            case FLAG_MARK:
                vibrator.vibrate(80);
                break;

            case FLAG_UNMARK:
                long[] pattern = {0, 40, 50, 40};
                vibrator.vibrate(pattern, -1);
                break;

            case BOMB_EXPLODE:
                vibrator.vibrate(300);
                break;

            case WIN_GAME:
                long[] winPattern = {0, 100, 100, 100, 100, 100};
                vibrator.vibrate(winPattern, -1);
                break;

            default:
                vibrator.vibrate(50);
        }
    }

    // Fallback básico se tudo mais falhar
    private void performBasicHapticFeedback() {
        try {
            ImageButton anyButton = findViewById(R.id.btStart);
            anyButton.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
        } catch (Exception ignored) {
            // Se nem isso funcionar, apenas ignora
        }
    }

    // OPCIONAL: Salvar preferência de tips
    private void saveTipsPreference() {
        getSharedPreferences("MinesweeperSettings", MODE_PRIVATE)
                .edit()
                .putBoolean("showTips", showTips)
                .apply();
    }

    private void loadTipsPreference() {
        showTips = getSharedPreferences("MinesweeperSettings", MODE_PRIVATE)
                .getBoolean("showTips", true); // true por padrão
    }

    public void MyAdInter(){
        if (mInterstitialAd.isLoaded()) {
            mInterstitialAd.show();
        } else {
            Log.d("TAG", "The interstitial wasn't loaded yet.");
        }
    }
}
