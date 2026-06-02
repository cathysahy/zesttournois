<?php

namespace App\Services;

use App\Models\Game;
use App\Models\Standing;

class StandingService
{
    /**
     * Met à jour les statistiques de classement des deux équipes suite à un match.
     */
    public function updateStandings(Game $game, array $data): void
    {
        $tournamentId = $game->tournament_id;
        $homeId = $game->home_team_id;
        $awayId = $game->away_team_id;

        $homeScore = $data['home_score'];
        $awayScore = $data['away_score'];

        // Récupère la ligne de classement existante ou la génère instantanément si vide
        $homeStanding = Standing::firstOrCreate(['tournament_id' => $tournamentId, 'team_id' => $homeId]);
        $awayStanding = Standing::firstOrCreate(['tournament_id' => $tournamentId, 'team_id' => $awayId]);

        // Incrémentation des matchs joués
        $homeStanding->increment('played');
        $awayStanding->increment('played');

        // Cumul des buts marqués et encaissés
        $homeStanding->increment('goals_for', $homeScore);
        $homeStanding->increment('goals_against', $awayScore);
        
        $awayStanding->increment('goals_for', $awayScore);
        $awayStanding->increment('goals_against', $homeScore);

        // Intégration des points de pénalité (Fair-Play)
        if (!empty($data['fair_play_home_penalties'])) {
            $homeStanding->increment('fair_play_penalties', $data['fair_play_home_penalties']);
        }
        if (!empty($data['fair_play_away_penalties'])) {
            $awayStanding->increment('fair_play_penalties', $data['fair_play_away_penalties']);
        }

        // Attribution des points selon l'issue de la rencontre
        if ($homeScore > $awayScore) {
            // Victoire Domicile
            $homeStanding->increment('points', 3);
            $homeStanding->increment('won');
            $awayStanding->increment('lost');
        } elseif ($homeScore < $awayScore) {
            // Victoire Extérieur
            $awayStanding->increment('points', 3);
            $awayStanding->increment('won');
            $homeStanding->increment('lost');
        } else {
            // Match nul
            $homeStanding->increment('points', 1);
            $homeStanding->increment('draw');
            $awayStanding->increment('points', 1);
            $awayStanding->increment('draw');
        }

        // Recalcul de la différence de buts (Goal Difference)
        $homeStanding->goal_difference = $homeStanding->goals_for - $homeStanding->goals_against;
        $homeStanding->save();

        $awayStanding->goal_difference = $awayStanding->goals_for - $awayStanding->goals_against;
        $awayStanding->save();
    }
}
