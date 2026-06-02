<?php

namespace Tests\Feature;

use Tests\TestCase;
use App\Models\User;
use App\Models\Team;
use App\Models\Tournament;
use App\Models\Game;

class MatchResultTest extends TestCase
{
    public function test_update_match_result_requires_auth()
    {
        $t = Tournament::factory()->create();
        $teamA = Team::factory()->create();
        $teamB = Team::factory()->create();
        $game = Game::create([
            'tournament_id' => $t->id,
            'home_team_id' => $teamA->id,
            'away_team_id' => $teamB->id,
            'home_score' => 0,
            'away_score' => 0,
            'status' => 'scheduled',
        ]);

        $resp = $this->postJson('/api/games/'.$game->id.'/result', [
            'home_score' => 1,
            'away_score' => 0,
        ]);

        $resp->assertStatus(401);
    }
}
