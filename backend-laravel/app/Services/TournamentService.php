<?php

namespace App\Services;

use App\Models\Tournament;
use App\Models\Game;

class TournamentService
{
    /**
     * Génère un calendrier complet en Round-Robin (Algorithme de Berger)
     */
    public function generateRoundRobinGames(Tournament $tournament): bool
    {
        // Récupération des IDs des équipes liées au tournoi
        $teams = $tournament->teams()->pluck('id')->toArray();
        $count = count($teams);

        if ($count < 2) {
            return false;
        }

        // Si le nombre d'équipes est impair, on crée un "exempt" virtuel (null)
        if ($count % 2 != 0) {
            $teams[] = null;
            $count++;
        }

        $rounds = $count - 1;
        $gamesPerRound = $count / 2;

        for ($round = 0; $round < $rounds; $round++) {
            for ($i = 0; $i < $gamesPerRound; $i++) {
                $home = $teams[$i];
                $away = $teams[$count - 1 - $i];

                // On n'enregistre pas le match si l'une des équipes est l'exempt virtuel
                if ($home !== null && $away !== null) {
                    $tournament->games()->create([
                        'home_team_id' => $home,
                        'away_team_id' => $away,
                        'round' => $round + 1,
                        'status' => 'pending',
                    ]);
                }
            }

            // Pivot de l'algorithme : on garde le premier élément fixe et on décale le reste
            $lastTeam = array_pop($teams);
            array_splice($teams, 1, 0, [$lastTeam]);
        }

        return true;
    }
}
