package com.example.projetxo;

import java.util.Random;

/**
 * Gère la logique interne du jeu Tic-Tac-Toe (XO) et l'IA.
 * 0 = Case vide, 1 = Joueur X, 2 = Joueur O (IA en mode VS_AI)
 */
public class GameLogic {

    private int[][] board;
    private boolean isXTurn;

    public GameLogic() {
        board = new int[3][3];
        isXTurn = true;
        reset();
    }

    public void reset() {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                board[i][j] = 0;
            }
        }
        isXTurn = true;
    }

    /**
     * Tente d'effectuer un mouvement à la position (row, col).
     */
    public int makeMove(int row, int col) {
        if (row < 0 || row > 2 || col < 0 || col > 2 || board[row][col] != 0) {
            return -1; // Mouvement invalide
        }

        int player = isXTurn ? 1 : 2;
        board[row][col] = player;
        isXTurn = !isXTurn; // Change le tour
        return player;
    }

    public boolean checkForWin(int player) {
        // Vérification des lignes et des colonnes
        for (int i = 0; i < 3; i++) {
            if (board[i][0] == player && board[i][1] == player && board[i][2] == player) return true;
            if (board[0][i] == player && board[1][i] == player && board[2][i] == player) return true;
        }

        // Vérification des diagonales
        if (board[0][0] == player && board[1][1] == player && board[2][2] == player) return true;
        if (board[0][2] == player && board[1][1] == player && board[2][0] == player) return true;

        return false;
    }

    public boolean isBoardFull() {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (board[i][j] == 0) return false;
            }
        }
        return true;
    }

    /**
     * Implémentation d'une IA simple (niveau 1)
     * @return un tableau [row, col] du meilleur coup.
     */
    public int[] findBestMove() {
        // 1. Chercher un coup gagnant immédiat pour l'IA (joueur 2)
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (board[i][j] == 0) {
                    board[i][j] = 2; // Test (Joueur O)
                    if (checkForWin(2)) {
                        board[i][j] = 0; // Annuler le test
                        return new int[]{i, j};
                    }
                    board[i][j] = 0; // Annuler le test
                }
            }
        }

        // 2. Chercher à bloquer le joueur adverse (joueur 1)
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (board[i][j] == 0) {
                    board[i][j] = 1; // Test (Joueur X)
                    if (checkForWin(1)) {
                        board[i][j] = 0; // Annuler le test
                        return new int[]{i, j};
                    }
                    board[i][j] = 0; // Annuler le test
                }
            }
        }

        // 3. Jouer le centre si disponible
        if (board[1][1] == 0) return new int[]{1, 1};

        // 4. Jouer un coin aléatoire
        int[][] corners = {{0, 0}, {0, 2}, {2, 0}, {2, 2}};
        for (int[] move : corners) {
            if (board[move[0]][move[1]] == 0) return move;
        }

        // 5. Coup aléatoire (dernier recours)
        Random random = new Random();
        while (true) {
            int r = random.nextInt(3);
            int c = random.nextInt(3);
            if (board[r][c] == 0) {
                return new int[]{r, c};
            }
        }
    }

    // --- Getters ---
    public boolean isXTurn() { return isXTurn; }
    public int[][] getBoard() { return board; }
}