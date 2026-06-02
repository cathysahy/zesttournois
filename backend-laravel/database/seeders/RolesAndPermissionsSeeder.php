<?php

namespace Database\Seeders;

use Illuminate\Database\Seeder;
use Spatie\Permission\Models\Role;
use Spatie\Permission\Models\Permission;

class RolesAndPermissionsSeeder extends Seeder
{
    public function run(): void
    {
        // create roles
        $roles = ['admin', 'organizer', 'player'];
        foreach ($roles as $r) {
            Role::firstOrCreate(['name' => $r]);
        }

        // example permissions (expand as needed)
        Permission::firstOrCreate(['name' => 'manage tournaments']);
        Permission::firstOrCreate(['name' => 'manage matches']);
        Permission::firstOrCreate(['name' => 'view reports']);

        // assign permissions to organizer/admin
        $admin = Role::where('name', 'admin')->first();
        $organizer = Role::where('name', 'organizer')->first();
        $admin->givePermissionTo(['manage tournaments', 'manage matches', 'view reports']);
        $organizer->givePermissionTo(['manage matches', 'view reports']);
    }
}
