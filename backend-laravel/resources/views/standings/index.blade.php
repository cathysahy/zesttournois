@extends('layout')

@section('title', 'Classement général')

@section('content')
<div class="mb-8">
    <h1 class="text-4xl font-bold text-gray-900 mb-2">Classement général</h1>
    <p class="text-gray-600">Tous les classements des tournois</p>
</div>

<div class="grid grid-cols-1 lg:grid-cols-2 gap-8">
    @php
        $standingsByTournament = $standings->groupBy('tournament_id');
    @endphp
    
    @foreach($standingsByTournament as $tournamentId => $tournamentStandings)
        <div class="bg-white rounded-lg shadow p-6">
            <h2 class="text-2xl font-bold text-gray-900 mb-4">{{ $tournamentStandings->first()->tournament->name }}</h2>
            <div class="space-y-2">
                @foreach($tournamentStandings->sortByDesc('points') as $standing)
                    <div class="flex items-center justify-between p-3 bg-gray-50 rounded">
                        <div class="flex items-center space-x-3 flex-1">
                            <span class="font-bold text-gray-600 w-6 text-center">{{ $loop->iteration }}</span>
                            <span class="font-semibold text-gray-900">{{ $standing->team->name }}</span>
                        </div>
                        <div class="flex items-center space-x-2">
                            <span class="text-sm text-gray-600">{{ $standing->played }} J</span>
                            <span class="bg-blue-100 text-blue-800 px-3 py-1 rounded font-bold">
                                {{ $standing->points }}
                            </span>
                        </div>
                    </div>
                @endforeach
            </div>
            <div class="mt-4 pt-4 border-t text-xs text-gray-600">
                <p>J = Matchs joués · Pts = Points</p>
                <p>V=3pts · N=1pt · D=0pts</p>
            </div>
        </div>
    @endforeach
</div>
@endsection
