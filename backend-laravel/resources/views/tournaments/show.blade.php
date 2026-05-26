@extends('layout')

@section('title', $tournament->name)

@section('content')
<div class="mb-8">
    <a href="/tournaments" class="text-blue-600 hover:text-blue-800 mb-4 inline-block">← Retour</a>
    <h1 class="text-4xl font-bold text-gray-900">{{ $tournament->name }}</h1>
    <p class="text-gray-600">{{ $tournament->sport }} · {{ $tournament->format }}</p>
</div>

<div class="grid grid-cols-1 lg:grid-cols-3 gap-8">
    <div class="lg:col-span-2">
        <div class="bg-white rounded-lg shadow p-6 mb-8">
            <h2 class="text-2xl font-bold text-gray-900 mb-4">Matchs</h2>
            <div class="overflow-x-auto">
                <table class="w-full text-sm">
                    <thead class="bg-gray-50 border-b">
                        <tr>
                            <th class="px-4 py-2 text-left">Équipe domicile</th>
                            <th class="px-4 py-2 text-center">Score</th>
                            <th class="px-4 py-2 text-right">Équipe extérieure</th>
                            <th class="px-4 py-2 text-center">Statut</th>
                        </tr>
                    </thead>
                    <tbody>
                        @foreach($tournament->games as $game)
                            <tr class="border-b hover:bg-gray-50">
                                <td class="px-4 py-3">{{ $game->homeTeam->name }}</td>
                                <td class="px-4 py-3 text-center font-bold">{{ $game->home_score }} - {{ $game->away_score }}</td>
                                <td class="px-4 py-3 text-right">{{ $game->awayTeam->name }}</td>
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
    </div>

    <div>
        <div class="bg-white rounded-lg shadow p-6">
            <h2 class="text-2xl font-bold text-gray-900 mb-4">Classement</h2>
            <div class="space-y-2">
                @foreach($standings as $standing)
                    <div class="flex items-center justify-between p-3 bg-gray-50 rounded">
                        <div class="flex items-center space-x-3 flex-1">
                            <span class="font-bold text-gray-600 w-6 text-center">{{ $loop->iteration }}</span>
                            <span class="font-semibold text-gray-900">{{ $standing->team->name }}</span>
                        </div>
                        <span class="bg-blue-100 text-blue-800 px-3 py-1 rounded font-bold">
                            {{ $standing->points }}pts
                        </span>
                    </div>
                @endforeach
            </div>
        </div>
    </div>
</div>
@endsection
