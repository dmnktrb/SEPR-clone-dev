import { NgModule } from "@angular/core";
import { mapToCanActivate, RouterModule, Routes } from "@angular/router";
import { HomeComponent } from "./components/home/home.component";
import { LoginComponent } from "./components/login/login.component";
import { AuthGuard } from "./guards/auth.guard";
import { NewspageComponent } from "./components/newspage/newspage.component";

import { TotalOverviewComponent } from "./components/events/total-overview.component";
import { EventPopularOverviewComponent } from "./components/events/popularEvents/eventPopularOverview.component";
import { EventUpcomingOverviewComponent } from "./components/events/upcomingEvents/event-upcoming-overview.component";
import { RegisterComponent } from "./components/register/register.component";
import { DetailedNewsComponent } from "./components/newsdetailpage/newsdetailpage.component";
import { MyTicketsComponent } from "./components/tickets/my-tickets.component";

const routes: Routes = [
  { path: "", component: HomeComponent },
  { path: "login", component: LoginComponent },
  { path: "register", component: RegisterComponent },
  {
    path: "newspage",
    canActivate: mapToCanActivate([AuthGuard]),
    component: NewspageComponent,
  },
  { path: "newspage/:id", component: DetailedNewsComponent },
  {
    path: "event",
    component: TotalOverviewComponent,
  },
  {
    path: "tickets",
    component: MyTicketsComponent,
  },
];

@NgModule({
  imports: [RouterModule.forRoot(routes, { useHash: true })],
  exports: [RouterModule],
})
export class AppRoutingModule {}
