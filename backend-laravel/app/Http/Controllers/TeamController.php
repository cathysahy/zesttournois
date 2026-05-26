<?php

namespace App\Http\Controllers;

use App\Models\Team;
use Illuminate\Http\Request;

class TeamController extends Controller
{
    public function index()
    {
        $teams = Team::with('users', 'games')->get();
        return view('teams.index', compact('teams'));
    }

    public function show(Team $team)
    {
        $team->load('users', 'games', 'standings');
        return view('teams.show', compact('team'));
    }

    public function api()
    {
        return response()->json(Team::with('users')->get());
    }

    public function apiShow(Team $team)
    {
        return response()->json(
            $team->load('users', 'games', 'standings')
        );
    }
}
