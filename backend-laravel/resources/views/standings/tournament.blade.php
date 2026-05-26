@extends('layout')

@section('title', 'Classement ' . $tournament->name)

@section('content')
<div class="mb-8">
    <a href="/standings" class="text-blue-600 hover:text-blue-800 mb-4 inline-block">← Retour</a>
    <h1 class="text-4xl font-bold text-gray-900">Classement</h1>
    <p class="text-gray-600">{{ $tournament->name }}</p>
</div>

<div class="bg-white rounded-lg shadow overflow-hidden">
    <table class="w-full">
        <thead class="bg-blue-600 text-white">
            <tr>
                <th class="px-6 py-3 text-left">Position</th>
                <th class="px-6 py-3 text-left">Équipe</th>
                <th class="px-6 py-3 text-center">Joués</th>
                <th class="px-6 py-3 text-center">V</th>
                <th class="px-6 py-3 text-center">N</th>
                <th class="px-6 py-3 text-center">D</th>
                <th class="px-6 py-3 text-right">Points</th>
            </tr>
        </thead>
        <tbody class="divide-y">
            @foreach($standings as $standing)
                <tr class="hover:bg-gray-50 transition">
                    <td class="px-6 py-4">
                        <span class="inline-flex items-center justify-center h-8 w-8 rounded-full
                            @if($loop->iteration === 1) bg-yellow-300 text-gray-900 font-bold
                            @elseif($loop->iteration === 2) bg-gray-300 text-gray-900 font-bold
                            @elseif($loop->iteration === 3) bg-orange-300 text-gray-900 font-bold
                            @else bg-gray-100 text-gray-700
                            @endif">
                            {{ $loop->iteration }}
                        </span>
                    </td>
                    <td class="px-6 py-4 font-semibold text-gray-900">{{ $standing->team->name }}</td>
                    <td class="px-6 py-4 text-center">{{ $standing->played }}</td>
                    <td class="px-6 py-4 text-center text-green-600 font-semibold">{{ $standing->won }}</td>
                    <td class="px-6 py-4 text-center text-yellow-600 font-semibold">{{ $standing->drawn }}</td>
                    <td class="px-6 py-4 text-center text-red-600 font-semibold">{{ $standing->lost }}</td>
                    <td class="px-6 py-4 text-right">
                        <span class="inline-block bg-blue-100 text-blue-800 px-4 py-2 rounded font-bold">
                            {{ $standing->points }}
                        </span>
                    </td>
                </tr>
            @endforeach
        </tbody>
    </table>
</div>

<div class="mt-8 grid grid-cols-2 md:grid-cols-4 gap-4">
    <div class="bg-white rounded-lg shadow p-6 text-center">
        <p class="text-gray-600 text-sm">Total matchs</p>
        <p class="text-3xl font-bold text-gray-900">{{ $standings->sum('played') / 2 }}</p>
    </div>
    <div class="bg-white rounded-lg shadow p-6 text-center">
        <p class="text-gray-600 text-sm">Victoires</p>
        <p class="text-3xl font-bold text-green-600">{{ $standings->sum('won') }}</p>
    </div>
    <div class="bg-white rounded-lg shadow p-6 text-center">
        <p class="text-gray-600 text-sm">Nuls</p>
        <p class="text-3xl font-bold text-yellow-600">{{ $standings->sum('drawn') }}</p>
    </div>
    <div class="bg-white rounded-lg shadow p-6 text-center">
        <p class="text-gray-600 text-sm">Défaites</p>
        <p class="text-3xl font-bold text-red-600">{{ $standings->sum('lost') }}</p>
    </div>
</div>
@endsection
