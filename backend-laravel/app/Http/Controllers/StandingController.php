<?php

namespace App\Http\Controllers;

use App\Models\Standing;
use App\Models\Tournament;

class StandingController extends Controller
{
    public function index()
    {
        $standings = Standing::with('tournament', 'team')->get();
        return view('standings.index', compact('standings'));
    }

    public function byTournament(Tournament $tournament)
    {
        $standings = $tournament->standings()->orderByDesc('points')->with('team')->get();
        return view('standings.tournament', compact('tournament', 'standings'));
    }

    public function api()
    {
        return response()->json(
            Standing::with('tournament', 'team')->orderByDesc('points')->get()
        );
    }

    public function apiByTournament(Tournament $tournament)
    {
        $standings = $tournament->standings()->orderByDesc('points')->with('team')->get();
        return response()->json($standings);
    }
}
