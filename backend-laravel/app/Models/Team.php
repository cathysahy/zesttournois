<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Factories\HasFactory;
use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\HasMany;

class Team extends Model
{
    use HasFactory;

    protected $fillable = ['name'];

    public function users(): HasMany
    {
        return $this->hasMany(User::class);
    }

    public function gamesAsHome(): HasMany
    {
        return $this->hasMany(Game::class, 'home_team_id');
    }

    public function gamesAsAway(): HasMany
    {
        return $this->hasMany(Game::class, 'away_team_id');
    }

    public function games(): HasMany
    {
        return $this->hasMany(Game::class, 'home_team_id')->union(
            $this->hasMany(Game::class, 'away_team_id')->getQuery()
        );
    }

    public function standings(): HasMany
    {
        return $this->hasMany(Standing::class);
    }
}
