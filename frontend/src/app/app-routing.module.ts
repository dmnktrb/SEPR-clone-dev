import {NgModule} from '@angular/core';
import {mapToCanActivate, RouterModule, Routes} from '@angular/router';
import {HomeComponent} from './components/home/home.component';
import {LoginComponent} from './components/login/login.component';
import {AuthGuard} from './guards/auth.guard';
import {NewspageComponent} from './components/newspage/newspage.component';
import {NewsPageFormComponent} from "./components/newspage/news-page-create/news-page-form.component";
import {NewsPageImageEditComponent} from "./components/newspage/news-page-image-edit/news-page-image-edit.component";
import { NgModule } from "@angular/core";
import { mapToCanActivate, RouterModule, Routes } from "@angular/router";
import { HomeComponent } from "./components/home/home.component";
import { LoginComponent } from "./components/login/login.component";
import { AuthGuard } from "./guards/auth.guard";
import { NewspageComponent } from "./components/newspage/newspage.component";

import { TotalOverviewComponent } from "./components/events/total-overview.component";
import { EventPopularOverviewComponent } from "./components/events/popularEvents/eventPopularOverview.component";
import { EventUpcomingOverviewComponent } from "./components/events/upcomingEvents/event-upcoming-overview.component";
import { CreateEventPageComponent } from './components/events/create-event-page/create-event-page.component';
import { AdminGuard } from './guards/admin.guard';
import {RegisterComponent} from "./components/register/register.component";
import { DetailedNewsComponent } from "./components/newsdetailpage/newsdetailpage.component";

const routes: Routes = [
  { path: "", component: HomeComponent },
  { path: "login", component: LoginComponent },
  {path: 'register', component: RegisterComponent},
  {path: 'newspage/create', component: NewsPageFormComponent},
  {path: "newspages/:id",
    component: DetailedNewsComponent},
  {path: 'newspage/ImageEdit/:id', component: NewsPageImageEditComponent},
  { path: "register", component: RegisterComponent },
  {
    path: "newspage",
    canActivate: mapToCanActivate([AuthGuard]),
    component: NewspageComponent,
  },
  {
    path: "event",
    component: TotalOverviewComponent,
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
