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
import {RegisterComponent} from "./components/register/register.component";
import { DetailedNewsComponent } from "./components/newsdetailpage/newsdetailpage.component";
import { DraftEventPageComponent } from "./components/draft-event-page/draft-event-page.component";

const routes: Routes = [
  { path: "", component: HomeComponent },
  { path: "login", component: LoginComponent },
  {path: 'register', component: RegisterComponent},
  {
    path: "newspage",
    canActivate: mapToCanActivate([AuthGuard]),
    component: NewspageComponent,
  },
  {path: "newspage/:id",
   component: DetailedNewsComponent},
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
  },
  {
    path: "event/drafts",
    canActivate: mapToCanActivate([AdminGuard]),
    component: DraftEventPageComponent
  }

];

@NgModule({
  imports: [RouterModule.forRoot(routes, { useHash: true })],
  exports: [RouterModule],
})
export class AppRoutingModule {}
