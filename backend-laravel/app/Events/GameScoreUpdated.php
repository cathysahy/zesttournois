<?php

namespace App\Events;

use App\Models\Game;
use Illuminate\Broadcasting\Channel;
use Illuminate\Broadcasting\InteractsWithSockets;
use Illuminate\Contracts\Broadcasting\ShouldBroadcast;
use Illuminate\Foundation\Events\Dispatchable;
use Illuminate\Queue\SerializesModels;

class GameScoreUpdated implements ShouldBroadcast
{
    use Dispatchable, InteractsWithSockets, SerializesModels;

    public Game $game;

    /**
     * Initialise l'événement et charge les relations des équipes concernées.
     */
    public function __construct(Game $game)
    {
        $this->game = $game->load(['homeTeam', 'awayTeam']);
    }

    /**
     * Canal public basé sur l'identifiant unique du tournoi.
     */
    public function broadcastOn(): array
    {
        return [
            new Channel('tournament.' . $this->game->tournament_id),
        ];
    }

    /**
     * Nom de l'événement à écouter côté client sur Kotlin.
     */
    public function broadcastAs(): string
    {
        return 'game.score.updated';
    }
}
