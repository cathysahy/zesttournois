<?php

use Illuminate\Broadcasting\Channel;
use Illuminate\Support\Facades\Broadcast;

// Public channel for tournament updates
Broadcast::channel('tournament.{tournamentId}', function ($user = null, $tournamentId) {
    return true; // allow public listening; change to auth logic if needed
});
