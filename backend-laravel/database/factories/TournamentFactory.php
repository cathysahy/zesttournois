<?php

namespace Database\Factories;

use App\Models\Tournament;
use Illuminate\Database\Eloquent\Factories\Factory;

class TournamentFactory extends Factory
{
    protected $model = Tournament::class;

    public function definition(): array
    {
        return [
            'name' => fake()->words(3, true),
            'sport' => 'Football',
            'format' => 'Championnat',
            'status' => 'pending',
        ];
    }
}
