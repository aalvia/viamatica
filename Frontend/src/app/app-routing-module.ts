import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { AuthGuard } from './core/guards/auth-guard';
import { RoleGuard } from './core/guards/role-guard';
import { Layout } from './shared/layout/layout';
import { SharedModule } from './shared/shared-module';

const allRoles = ['ADMINISTRADOR', 'GESTOR', 'CAJERO', 'CLIENTE'];

const routes: Routes = [
  {
    path: 'auth',
    loadChildren: () => import('./features/auth/auth-module').then((module) => module.AuthModule),
  },
  {
    path: '',
    component: Layout,
    canActivate: [AuthGuard],
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'home' },
      {
        path: 'home',
        canActivate: [RoleGuard],
        data: { roles: allRoles },
        loadChildren: () => import('./features/home/home-module').then((module) => module.HomeModule),
      },
      {
        path: 'dashboard',
        canActivate: [RoleGuard],
        data: { roles: ['ADMINISTRADOR'] },
        loadChildren: () => import('./features/dashboard/dashboard-module').then((module) => module.DashboardModule),
      },
      {
        path: 'admin/usuarios',
        canActivate: [RoleGuard],
        data: { roles: ['ADMINISTRADOR'] },
        loadChildren: () =>
          import('./features/admin-users/admin-users-module').then((module) => module.AdminUsersModule),
      },
      {
        path: 'gestor/turnos',
        canActivate: [RoleGuard],
        data: { roles: ['GESTOR'] },
        loadChildren: () =>
          import('./features/gestor-turns/gestor-turns-module').then((module) => module.GestorTurnsModule),
      },
      {
        path: 'cajero/caja',
        canActivate: [RoleGuard],
        data: { roles: ['CAJERO'] },
        loadChildren: () => import('./features/cajero-cash/cajero-cash-module').then((module) => module.CajeroCashModule),
      },
      {
        path: 'cajero/clientes',
        canActivate: [RoleGuard],
        data: { roles: ['CAJERO'] },
        loadChildren: () =>
          import('./features/cajero-clients/cajero-clients-module').then((module) => module.CajeroClientsModule),
      },
    ],
  },
  { path: '**', redirectTo: 'auth/login' },
];

@NgModule({
  imports: [SharedModule, RouterModule.forRoot(routes)],
  exports: [RouterModule],
})
export class AppRoutingModule {}
