<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\Game;
use App\Models\Standing;
use App\Models\Tournament;
use Illuminate\Http\Request;
use App\Events\MatchResultUpdated;

class GameController extends Controller
{
    public function index()
    {
        return response()->json(Game::with('tournament', 'homeTeam', 'awayTeam', 'referee')->get());
    }

    public function apiShow(Game $game)
    {
        return response()->json($game->load('tournament', 'homeTeam', 'awayTeam', 'referee'));
    }

    public function updateResult(Request $request, Game $game)
    {
        // only organizers or admins can record results
        $user = $request->user();
        if (! $user || (! $user->hasRole('organizer') && ! $user->hasRole('admin'))) {
            return response()->json(['message' => 'Forbidden'], 403);
        }

        $validated = $request->validate([
            'home_score' => 'required|integer|min:0',
            'away_score' => 'required|integer|min:0',
            'status' => 'sometimes|in:scheduled,live,finished',
        ]);

        $game->update(array_merge($validated, ['status' => $validated['status'] ?? 'finished']));

        // Recalculate standings for the tournament
        $this->recalculateStandings($game->tournament);

        // Broadcast the update
        event(new MatchResultUpdated($game));

        return response()->json($game->load('homeTeam', 'awayTeam', 'tournament'));
    }

    protected function recalculateStandings(Tournament $tournament)
    {
        $games = $tournament->games()->where('status', 'finished')->get();

        $teams = [];
        foreach ($games as $g) {
            $teams[$g->home_team_id] = ['team_id' => $g->home_team_id];
            $teams[$g->away_team_id] = ['team_id' => $g->away_team_id];
        }

        // init stats
        $stats = [];
        foreach ($teams as $tid => $t) {
            $stats[$tid] = [
                'played' => 0,
                'won' => 0,
                'draw' => 0,
                'lost' => 0,
                'points' => 0,
                'goals_for' => 0,
                'goals_against' => 0,
                'goal_difference' => 0,
                'fair_play_penalties' => 0,
            ];
        }

        foreach ($games as $g) {
            $h = $g->home_team_id;
            $a = $g->away_team_id;
            $hs = (int) $g->home_score;
            $as = (int) $g->away_score;

            $stats[$h]['played']++;
            $stats[$a]['played']++;

            $stats[$h]['goals_for'] += $hs;
            $stats[$h]['goals_against'] += $as;
            $stats[$a]['goals_for'] += $as;
            $stats[$a]['goals_against'] += $hs;

            if ($hs > $as) {
                $stats[$h]['won']++;
                $stats[$a]['lost']++;
                $stats[$h]['points'] += 3;
            } elseif ($hs < $as) {
                $stats[$a]['won']++;
                $stats[$h]['lost']++;
                $stats[$a]['points'] += 3;
            } else {
                $stats[$h]['draw']++;
                $stats[$a]['draw']++;
                $stats[$h]['points'] += 1;
                $stats[$a]['points'] += 1;
            }
        }

        foreach ($stats as $teamId => $s) {
            $s['goal_difference'] = $s['goals_for'] - $s['goals_against'];
            Standing::updateOrCreate(
                ['tournament_id' => $tournament->id, 'team_id' => $teamId],
                array_merge($s, ['tournament_id' => $tournament->id, 'team_id' => $teamId])
            );
        }
    }
}
