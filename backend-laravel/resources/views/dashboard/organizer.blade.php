@extends('layout')

@section('content')
<div class="container">
    <h1>Dashboard Organisateur</h1>

    <h2>Matchs</h2>
    <div id="matches"></div>

    <script>
    async function loadMatches(){
        const res = await fetch('/api/matches');
        const data = await res.json();
        const el = document.getElementById('matches');
        el.innerHTML = '';
        data.forEach(g => {
            const d = document.createElement('div');
            d.innerHTML = `<strong>${g.home_team.name}</strong> ${g.home_score} - ${g.away_score} <strong>${g.away_team.name}</strong>`;
            el.appendChild(d);
        });
    }
    loadMatches();
    </script>
</div>
@endsection
