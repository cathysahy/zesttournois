<?php

namespace Database\Seeders;

use App\Models\User;
use App\Models\Team;
use App\Models\Tournament;
use App\Models\Game;
use Illuminate\Database\Seeder;

class DatabaseSeeder extends Seeder
{
    public function run(): void
    {
        // 2. Compte organisateur de test
        $admin = User::factory()->create([
            'name' => 'Organisateur Principal',
            'email' => 'organisateur@test.com',
        ]);

        // 3. Génération des 8 équipes
        $teams = collect();
        for ($i = 1; $i <= 8; $i++) {
            $teams->push(Team::create(['name' => "Équipe $i"]));
        }

        // 4. Génération des 2 tournois
        $t1 = Tournament::create(['name' => 'Ligue d\'été', 'sport' => 'Football', 'format' => 'Championnat']);
        $t2 = Tournament::create(['name' => 'Coupe d\'hiver', 'sport' => 'Basket', 'format' => 'Élimination']);

        // 5. Génération des 16 matchs (8 par tournoi) avec le modèle Game
        for ($i = 0; $i < 8; $i++) {
            Game::create([
                'tournament_id' => $t1->id,
                'home_team_id' => $teams[$i]->id,
                'away_team_id' => $teams[($i + 1) % 8]->id,
                'home_score' => rand(0, 4),
                'away_score' => rand(0, 4),
                'status' => 'finished'
            ]);

            Game::create([
                'tournament_id' => $t2->id,
                'home_team_id' => $teams[$i]->id,
                'away_team_id' => $teams[($i + 2) % 8]->id,
                'home_score' => rand(0, 3),
                'away_score' => rand(0, 3),
                'status' => 'finished'
            ]);
        }
    }
}