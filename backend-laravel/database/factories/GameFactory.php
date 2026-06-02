<?php

namespace Database\Factories;

use App\Models\Game;
use App\Models\Team;
use App\Models\Tournament;
use Illuminate\Database\Eloquent\Factories\Factory;

class GameFactory extends Factory
{
    protected $model = Game::class;

    public function definition(): array
    {
        $teams = Team::factory()->count(2)->create();
        return [
            'tournament_id' => Tournament::factory(),
            'home_team_id' => $teams[0]->id,
            'away_team_id' => $teams[1]->id,
            'home_score' => fake()->numberBetween(0, 5),
            'away_score' => fake()->numberBetween(0, 5),
            'status' => 'scheduled',
            'round' => 1,
        ];
    }
}
