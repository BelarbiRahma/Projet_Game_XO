package com.example.projetxo; // Ou com.example.projetxo si vous n'avez pas de sous-package

import java.io.Serializable;

public class TournamentResult implements Serializable {

    // Rendre ces champs privés est une bonne pratique, mais nécessite des Getters/Setters.
    private int scoreX;
    private int scoreO; // scoreO était privé dans l'erreur, le Getter est crucial.
    private int partiesNulles;
    private int totalParties;
    private String vainqueur;

    public TournamentResult(int scoreX, int scoreO, int partiesNulles, int totalParties, String vainqueur) {
        this.scoreX = scoreX;
        this.scoreO = scoreO;
        this.partiesNulles = partiesNulles;
        this.totalParties = totalParties;
        this.vainqueur = vainqueur;
    }

    // METHODES GETTERS OBLIGATOIRES POUR MAINACTIVITY

    public int getScoreX() {
        return scoreX;
    }

    // La méthode 'scoreO()' ou 'getScoreO()' manquait ou était mal nommée.
    public int scoreO() {
        return scoreO;
    }

    // La méthode 'getPartiesNulles()' manquait.
    public int getPartiesNulles() {
        return partiesNulles;
    }

    // La méthode 'getTotalParties()' manquait.
    public int getTotalParties() {
        return totalParties;
    }

    // La méthode 'getVainqueur()' manquait.
    public String getVainqueur() {
        return vainqueur;
    }
}