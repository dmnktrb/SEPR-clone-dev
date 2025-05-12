import { NgModule } from "@angular/core";
import { mapToCanActivate, RouterModule, Routes } from "@angular/router";
import { HomeComponent } from "./components/home/home.component";
import { LoginComponent } from "./components/login/login.component";
import { AuthGuard } from "./guards/auth.guard";
import { NewspageComponent } from "./components/newspage/newspage.component";
import { EventPopularOverviewComponent } from "./components/events/popularEvents/eventPopularOverview.component";
import { EventUpcomingOverviewComponent } from "./components/events/upcomingEvents/event-upcoming-overview.component";
import { CreateEventPageComponent } from './components/create-event-page/create-event-page.component';
import { AdminGuard } from './guards/admin.guard';

const routes: Routes = [
  { path: "", component: HomeComponent },
  { path: "login", component: LoginComponent },
  {
    path: "newspage",
    canActivate: mapToCanActivate([AuthGuard]),
    component: NewspageComponent,
  },
  {
    path: "event/popular",
    component: EventPopularOverviewComponent,
  },
  {
    path: "event/upcoming",
    component: EventUpcomingOverviewComponent,
  },
  {
    path: "event/create",
    canActivate: mapToCanActivate([AdminGuard]),
    component: CreateEventPageComponent
  }
];

@NgModule({
  imports: [RouterModule.forRoot(routes, { useHash: true })],
  exports: [RouterModule],
})
export class AppRoutingModule {}
