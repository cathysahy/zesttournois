<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    /**
     * Run the migrations.
     */
    public function up(): void {
    Schema::create('games', function (Blueprint $table) {
        $table->id();
        $table->foreignId('tournament_id')->constrained()->onDelete('cascade');
        $table->foreignId('home_team_id')->constrained('teams')->onDelete('cascade');
        $table->foreignId('away_team_id')->constrained('teams')->onDelete('cascade');
        $table->integer('home_score')->default(0);
        $table->integer('away_score')->default(0);
        $table->string('status')->default('scheduled'); // scheduled, live, finished
        $table->integer('round')->default(1);
        $table->foreignId('referee_id')->nullable()->constrained('users')->onDelete('set null');
        $table->timestamps();
    });
}

    /**
     * Reverse the migrations.
     */
    public function down(): void
    {
        Schema::dropIfExists('games');
    }
};
