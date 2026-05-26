@extends('layout')

@section('title', $team->name)

@section('content')
<div class="mb-8">
    <a href="/teams" class="text-blue-600 hover:text-blue-800 mb-4 inline-block">← Retour</a>
    <h1 class="text-4xl font-bold text-gray-900">{{ $team->name }}</h1>
</div>

<div class="grid grid-cols-1 lg:grid-cols-3 gap-8">
    <div class="lg:col-span-2">
        <div class="bg-white rounded-lg shadow p-6 mb-8">
            <h2 class="text-2xl font-bold text-gray-900 mb-4">Matchs</h2>
            <div class="overflow-x-auto">
                <table class="w-full text-sm">
                    <thead class="bg-gray-50 border-b">
                        <tr>
                            <th class="px-4 py-2 text-left">Adverse</th>
                            <th class="px-4 py-2 text-center">Score</th>
                            <th class="px-4 py-2 text-left">Rôle</th>
                            <th class="px-4 py-2 text-center">Statut</th>
                        </tr>
                    </thead>
                    <tbody>
                        @php
                            $allGames = collect()
                                ->concat($team->gamesAsHome)
                                ->concat($team->gamesAsAway);
                        @endphp
                        @foreach($allGames as $game)
                            <tr class="border-b hover:bg-gray-50">
                                <td class="px-4 py-3">
                                    @if($game->home_team_id === $team->id)
                                        {{ $game->awayTeam->name }}
                                    @else
                                        {{ $game->homeTeam->name }}
                                    @endif
                                </td>
                                <td class="px-4 py-3 text-center font-bold">
                                    @if($game->home_team_id === $team->id)
                                        {{ $game->home_score }} - {{ $game->away_score }}
                                    @else
                                        {{ $game->away_score }} - {{ $game->home_score }}
                                    @endif
                                </td>
                                <td class="px-4 py-3">
                                    <span class="px-2 py-1 rounded text-xs font-semibold
                                        @if($game->home_team_id === $team->id) bg-blue-100 text-blue-800
                                        @else bg-red-100 text-red-800
                                        @endif">
                                        {{ $game->home_team_id === $team->id ? 'Domicile' : 'Extérieur' }}
                                    </span>
                                </td>
                                <td class="px-4 py-3 text-center">
                                    <span class="px-2 py-1 rounded text-xs font-semibold
                                        @if($game->status === 'finished') bg-gray-200 text-gray-800
                                        @elseif($game->status === 'live') bg-red-200 text-red-800
                                        @else bg-yellow-200 text-yellow-800
                                        @endif">
                                        {{ ucfirst($game->status) }}
                                    </span>
                                </td>
                            </tr>
                        @endforeach
                    </tbody>
                </table>
            </div>
        </div>

        @if($team->users->count() > 0)
            <div class="bg-white rounded-lg shadow p-6">
                <h2 class="text-2xl font-bold text-gray-900 mb-4">Joueurs</h2>
                <div class="space-y-2">
                    @foreach($team->users as $user)
                        <div class="p-3 bg-gray-50 rounded flex justify-between items-center">
                            <span class="font-semibold">{{ $user->name }}</span>
                            <span class="text-gray-600 text-sm">{{ $user->email }}</span>
                        </div>
                    @endforeach
                </div>
            </div>
        @endif
    </div>

    <div>
        <div class="bg-white rounded-lg shadow p-6">
            <h2 class="text-2xl font-bold text-gray-900 mb-4">Statistiques</h2>
            <div class="space-y-3">
                @php
                    $victories = $allGames->filter(function($game) use($team) {
                        if($game->home_team_id === $team->id) return $game->home_score > $game->away_score;
                        return $game->away_score > $game->home_score;
                    })->count();
                    $draws = $allGames->filter(function($game) {
                        return $game->home_score === $game->away_score;
                    })->count();
                    $losses = $allGames->count() - $victories - $draws;
                @endphp
                <div class="p-3 bg-green-50 rounded">
                    <p class="text-sm text-gray-600">Victoires</p>
                    <p class="text-2xl font-bold text-green-600">{{ $victories }}</p>
                </div>
                <div class="p-3 bg-yellow-50 rounded">
                    <p class="text-sm text-gray-600">Nuls</p>
                    <p class="text-2xl font-bold text-yellow-600">{{ $draws }}</p>
                </div>
                <div class="p-3 bg-red-50 rounded">
                    <p class="text-sm text-gray-600">Défaites</p>
                    <p class="text-2xl font-bold text-red-600">{{ $losses }}</p>
                </div>
                <div class="p-3 bg-blue-50 rounded">
                    <p class="text-sm text-gray-600">Matchs joués</p>
                    <p class="text-2xl font-bold text-blue-600">{{ $allGames->count() }}</p>
                </div>
            </div>
        </div>
    </div>
</div>
@endsection
