// src/main/java/com/example/projetxo/MainActivity.java

package com.example.projetxo;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.projetxo.TournamentResult; // Assurez-vous que ce package est correct

import java.io.FileInputStream;
import java.io.ObjectInputStream;
import java.util.Locale; // Pour corriger le warning String.format

public class MainActivity extends AppCompatActivity {

    private EditText etTotalGames;
    private RadioGroup rgGameMode; // Correspond à l'ID rg_game_mode dans le layout

    private static final String FILENAME = "tournament.ser";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialisation des vues
        etTotalGames = findViewById(R.id.et_total_games);
        rgGameMode = findViewById(R.id.rg_game_mode); // Initialisation du nouveau RadioGroup

        Button btnJouer = findViewById(R.id.btn_jouer);
        Button btnPrinciple = findViewById(R.id.btn_principle);
        Button btnRetrouverScores = findViewById(R.id.btn_retrouver_scores);

        btnJouer.setOnClickListener(v -> startGame());
        btnPrinciple.setOnClickListener(v -> showPrincipleDialog());
        btnRetrouverScores.setOnClickListener(v -> retrieveScores());
    }

    private void startGame() {
        String gamesInput = etTotalGames.getText().toString();
        if (gamesInput.isEmpty()) {
            Toast.makeText(this, "Veuillez entrer le nombre de parties!", Toast.LENGTH_SHORT).show();
            return;
        }

        int totalGames;
        try {
            totalGames = Integer.parseInt(gamesInput);
            if (totalGames <= 0) {
                Toast.makeText(this, "Le nombre doit être supérieur à zéro.", Toast.LENGTH_SHORT).show();
                return;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Veuillez entrer un nombre valide.", Toast.LENGTH_SHORT).show();
            return;
        }

        // --- LOGIQUE ADAPTÉE À VOTRE NOUVEAU LAYOUT (Choix du Mode de Jeu) ---
        int selectedId = rgGameMode.getCheckedRadioButtonId();
        // Détermine si c'est Joueur vs Ordinateur (VS_AI = true)
        boolean isVsAI = (selectedId == R.id.rb_player_vs_ai);

        Intent intent = new Intent(MainActivity.this, GameActivity.class);
        intent.putExtra("TOTAL_GAMES", totalGames);
        intent.putExtra("VS_AI", isVsAI); // Clé pour indiquer le mode de jeu
        // Note: L'information du symbole (X/O) n'est plus choisie ici, mais le jeu peut assumer X commence toujours.

        startActivity(intent);
    }

    private void showPrincipleDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Principe du jeu X-O ❓")
                .setMessage("Le jeu X-O se joue sur une grille 3x3. Le but est d'aligner trois symboles identiques sur une ligne, une colonne ou une diagonale. Si toutes les cases sont remplies sans gagnant, c'est une partie nulle.")
                .setPositiveButton("C'est parti! 👍", null)
                .show();
    }

    private void retrieveScores() {
        try (FileInputStream fis = openFileInput(FILENAME);
             ObjectInputStream ois = new ObjectInputStream(fis)) {

            TournamentResult result = (TournamentResult) ois.readObject();

            String message = String.format(Locale.getDefault(),
                    "Score X: %d\nScore O: %d\nParties nulles: %d\nTotal parties jouées: %d\n\nVainqueur du tournoi: %s 🎉",
                    result.getScoreX(),
                    result.scoreO(),
                    result.getPartiesNulles(),
                    result.getTotalParties(),
                    result.getVainqueur()
            );

            new AlertDialog.Builder(this)
                    .setTitle("Résultats du dernier tournoi 🏆")
                    .setMessage(message)
                    .setPositiveButton("Fermer", null)
                    .show();

        } catch (java.io.FileNotFoundException e) {
            Toast.makeText(this, "Aucun tournoi sauvegardé 😥", Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(this, "Erreur lors de la lecture des scores: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
}