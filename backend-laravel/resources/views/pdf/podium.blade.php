<!doctype html>
<html>
<head>
    <meta charset="utf-8">
    <title>Podium - {{ $tournament->name }}</title>
    <style>
        body { font-family: DejaVu Sans, sans-serif; }
        .logo { text-align: center; }
        .podium { margin-top: 20px; }
        .team { margin: 10px 0; }
    </style>
</head>
<body>
    <div class="logo">
        <img src="{{ public_path('logo.png') }}" alt="Logo" style="height:80px" />
    </div>
    <h1 style="text-align:center">Podium - {{ $tournament->name }}</h1>
    <div class="podium">
        @foreach($top3 as $pos => $s)
            <div class="team">
                <strong>#{{ $pos + 1 }}</strong> - {{ $s->team->name }} ({{ $s->points }} pts)
            </div>
        @endforeach
    </div>
</body>
</html>
