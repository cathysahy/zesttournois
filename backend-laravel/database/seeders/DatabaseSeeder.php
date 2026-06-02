<?php

namespace Database\Seeders;

use App\Models\User;
use App\Models\Team;
use App\Models\Tournament;
use App\Models\Game;
use Illuminate\Database\Seeder;
use Database\Seeders\RolesAndPermissionsSeeder;
use Illuminate\Support\Arr;

class DatabaseSeeder extends Seeder
{
    public function run(): void
    {
        // Seed roles & permissions
        $this->call(RolesAndPermissionsSeeder::class);

        // Create organizer/admin user
        $admin = User::factory()->create([
            'name' => 'Organisateur Principal',
            'email' => 'organisateur@test.com',
        ]);
        $admin->assignRole('organizer');

        // Génération des 8 équipes
        $teams = collect();
        for ($i = 1; $i <= 8; $i++) {
            $teams->push(Team::create(['name' => "Équipe $i"]));
        }

        // Génération des 2 tournois
        $t1 = Tournament::create(['name' => 'Ligue d\'été', 'sport' => 'Football', 'format' => 'Championnat']);
        $t2 = Tournament::create(['name' => 'Coupe d\'hiver', 'sport' => 'Basket', 'format' => 'Élimination']);

        // Generate round-robin schedule and seed a limited number of matches (8 per tournament => 16 total)
        $pairings = $this->generateRoundRobinPairings($teams->pluck('id')->toArray());

        // take first 8 pairings for each tournament
        $first8 = array_slice($pairings, 0, 8);
        foreach ($first8 as $p) {
            Game::create([
                'tournament_id' => $t1->id,
                'home_team_id' => $p[0],
                'away_team_id' => $p[1],
                'home_score' => rand(0, 4),
                'away_score' => rand(0, 4),
                'status' => 'finished'
            ]);
        }

        $next8 = array_slice($pairings, 8, 8);
        foreach ($next8 as $p) {
            Game::create([
                'tournament_id' => $t2->id,
                'home_team_id' => $p[0],
                'away_team_id' => $p[1],
                'home_score' => rand(0, 3),
                'away_score' => rand(0, 3),
                'status' => 'finished'
            ]);
        }
    }

    protected function generateRoundRobinPairings(array $teamIds): array
    {
        $teams = $teamIds;
        if (count($teams) % 2 !== 0) {
            $teams[] = null; // bye
        }
        $n = count($teams);
        $rounds = $n - 1;
        $pairings = [];

        for ($r = 0; $r < $rounds; $r++) {
            for ($i = 0; $i < $n / 2; $i++) {
                $a = $teams[$i];
                $b = $teams[$n - 1 - $i];
                if ($a !== null && $b !== null) {
                    $pairings[] = [$a, $b];
                }
            }
            // rotate
            $last = array_pop($teams);
            array_splice($teams, 1, 0, [$last]);
        }

        return $pairings;
    }
}