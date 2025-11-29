package com.example.projetxo;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Vibrator;
import android.view.View;
import android.widget.GridLayout;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.RequiresPermission;
import androidx.appcompat.app.AppCompatActivity;

import java.io.FileOutputStream;
import java.io.ObjectOutputStream;

public class GameActivity extends AppCompatActivity {

    private GameLogic gameLogic;
    private int totalGames;
    private int currentGame = 1;
    private int scoreX = 0;
    private int scoreO = 0;
    private int draws = 0;

    // Ajout pour le mode Joueur vs Ordinateur
    private boolean vsAI = false;

    private TextView tvPartieCounter, tvScoreX, tvScoreO, tvDraws;
    private ImageButton[] gridButtons = new ImageButton[9];

    private static final String FILENAME = "tournament.ser";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        Intent intent = getIntent();
        totalGames = intent.getIntExtra("TOTAL_GAMES", 5);
        // Récupérer le choix du mode de jeu
        vsAI = intent.getBooleanExtra("VS_AI", false);

        gameLogic = new GameLogic();

        tvPartieCounter = findViewById(R.id.tv_partie_counter);
        tvScoreX = findViewById(R.id.tv_score_x);
        tvScoreO = findViewById(R.id.tv_score_o);
        tvDraws = findViewById(R.id.tv_draws);

        GridLayout gridLayout = findViewById(R.id.game_grid);
        // Initialise les boutons de la grille
        for (int i = 0; i < gridLayout.getChildCount(); i++) {
            ImageButton button = (ImageButton) gridLayout.getChildAt(i);
            button.setOnClickListener(this::onCellClicked);
            button.setTag(String.valueOf(i / 3) + String.valueOf(i % 3)); // Assurer que le tag est bien défini (ex: "00", "01",...)
            gridButtons[i] = button;
        }

        updateUI();
        resetGameForNextRound();
    }

    private void updateUI() {
        tvPartieCounter.setText(getString(R.string.partie_counter_format, currentGame, totalGames));
        tvScoreX.setText(getString(R.string.score_x_format, scoreX));
        tvScoreO.setText(getString(R.string.score_o_format, scoreO));
        tvDraws.setText(getString(R.string.draws_format, draws));
    }

    @RequiresPermission(Manifest.permission.VIBRATE)
    private void onCellClicked(View v) {
        ImageButton button = (ImageButton) v;
        String tag = (String) button.getTag();
        int row = Character.getNumericValue(tag.charAt(0));
        int col = Character.getNumericValue(tag.charAt(1));

        int player = gameLogic.isXTurn() ? 1 : 2;

        int moveResult = gameLogic.makeMove(row, col);

        if (moveResult == -1) {
            Toast.makeText(this, "Case déjà jouée! ❌", Toast.LENGTH_SHORT).show();
            return;
        }

        // Mise à jour de la vue pour le joueur
        button.setImageResource(player == 1 ? R.drawable.ic_star_x : R.drawable.ic_sun_o);
        button.setEnabled(false);

        // 1. Vérification de la victoire/égalité après le coup du joueur
        if (gameLogic.checkForWin(player)) {
            handleGameEnd(player);
        } else if (gameLogic.isBoardFull()) {
            handleGameEnd(0); // 0 pour l'égalité
        } else if (vsAI && gameLogic.isXTurn() == false) {
            // 2. Si c'est le mode IA et que c'est son tour (O), déclencher son mouvement après un délai
            setAllButtonsEnabled(false); // Bloquer l'interface pendant le coup de l'IA
            new Handler(Looper.getMainLooper()).postDelayed(this::aiMove, 700);
        }
    }

    @RequiresPermission(Manifest.permission.VIBRATE)
    private void aiMove() {
        // Le coup de l'IA est toujours le joueur O (2)
        int[] move = gameLogic.findBestMove();
        int row = move[0];
        int col = move[1];

        // Exécuter le mouvement de l'IA (le makeMove gère le changement de tour)
        gameLogic.makeMove(row, col);

        // Trouver le bouton correspondant à la position (row, col)
        ImageButton button = null;
        for (ImageButton btn : gridButtons) {
            String tag = (String) btn.getTag();
            if (Character.getNumericValue(tag.charAt(0)) == row && Character.getNumericValue(tag.charAt(1)) == col) {
                button = btn;
                break;
            }
        }

        if (button != null) {
            button.setImageResource(R.drawable.ic_sun_o);
            button.setEnabled(false);
        }

        // Réactiver les boutons pour le tour du joueur
        setAllButtonsEnabled(true);

        // 3. Vérification de la fin de partie après le coup de l'IA (Joueur O = 2)
        if (gameLogic.checkForWin(2)) {
            handleGameEnd(2);
        } else if (gameLogic.isBoardFull()) {
            handleGameEnd(0);
        }
    }

    @RequiresPermission(Manifest.permission.VIBRATE)
    private void handleGameEnd(int winner) {
        String message;
        if (winner == 1) {
            scoreX++;
            message = "Partie terminée! Victoire de X! 🎉";
        } else if (winner == 2) {
            scoreO++;
            // Mettre un message spécifique si l'IA gagne
            message = vsAI ? "Partie terminée! L'Ordinateur (O) a gagné! 🤖" : "Partie terminée! Victoire de O! 🎉";
        } else {
            draws++;
            message = "Partie terminée! Egalité (Nulle)! 🤝";
        }

        setAllButtonsEnabled(false);
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();

        if (winner != 0) {
            Vibrator v = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
            if (v != null && v.hasVibrator()) {
                v.vibrate(500);
            }
        }

        if (currentGame < totalGames) {
            currentGame++;
            updateUI();
            new Handler(Looper.getMainLooper()).postDelayed(this::resetGameForNextRound, 1500);
        } else {
            showTournamentResult();
        }
    }

    private void resetGameForNextRound() {
        gameLogic.reset();
        resetBoardUI();
        setAllButtonsEnabled(true);
    }

    private void resetBoardUI() {
        for (ImageButton button : gridButtons) {
            button.setImageResource(0);
            button.setEnabled(true);
        }
    }

    private void setAllButtonsEnabled(boolean enabled) {
        for (ImageButton button : gridButtons) {
            // Ne réactive que les cases vides
            if (enabled || !button.isEnabled()) {
                button.setEnabled(enabled);
            }
        }
    }

    private void showTournamentResult() {
        String finalWinner;
        String messageTitle;

        if (scoreX > scoreO) {
            finalWinner = vsAI ? "Joueur" : "X";
            messageTitle = "Victoire du joueur X! 👑";
        } else if (scoreO > scoreX) {
            finalWinner = vsAI ? "Ordinateur" : "O";
            messageTitle = "Victoire de l'Ordinateur (O)! 🤖";
        } else {
            finalWinner = "Egalité";
            messageTitle = "Egalité! Quel tournoi! 🤝";
        }

        new AlertDialog.Builder(this)
                .setTitle(messageTitle)
                .setMessage(String.format("Tournoi terminé en %d parties!\nScore Final: X=%d | O=%d | Nul=%d", totalGames, scoreX, scoreO, draws))
                .setPositiveButton("Sauvegarder le tournoi", (dialog, id) -> saveTournament(finalWinner))
                .setNegativeButton("Revenir à l'accueil", (dialog, id) -> finish())
                .setCancelable(false)
                .show();
    }

    private void saveTournament(String finalWinner) {
        TournamentResult result = new TournamentResult(scoreX, scoreO, draws, totalGames, finalWinner);

        try (FileOutputStream fos = openFileOutput(FILENAME, Context.MODE_PRIVATE);
             ObjectOutputStream oos = new ObjectOutputStream(fos)) {

            oos.writeObject(result);
            Toast.makeText(this, "Tournoi sauvegardé avec succès! ✅", Toast.LENGTH_LONG).show();

        } catch (Exception e) {
            Toast.makeText(this, "Erreur de sauvegarde: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }

        finish();
    }
}