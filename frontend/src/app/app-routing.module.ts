import {NgModule} from '@angular/core';
import {mapToCanActivate, RouterModule, Routes} from '@angular/router';
import {HomeComponent} from './components/home/home.component';
import {LoginComponent} from './components/login/login.component';
import {AuthGuard} from './guards/auth.guard';
import {NewspageComponent} from './components/newspage/newspage.component';
import {NewsPageFormComponent} from "./components/newspage/news-page-form/news-page-form.component";
import {NewsPagePreviewComponent} from "./components/newspage/news-page-preview/news-page-preview.component";
import {NewsPageImageEditComponent} from "./components/newspage/news-page-image-edit/news-page-image-edit.component";
import { EventPopularOverviewComponent } from "./components/events/popularEvents/eventPopularOverview.component";
import { EventUpcomingOverviewComponent } from "./components/events/upcomingEvents/event-upcoming-overview.component";
import {RegisterComponent} from "./components/register/register.component";
import { DetailedNewsComponent } from "./components/newsdetailpage/newsdetailpage.component";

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
  {path: '', component: HomeComponent},
  {path: 'login', component: LoginComponent},
  {path: 'newspage', component: NewspageComponent},
  {path: 'news/create', component: NewsPageFormComponent},
  {path: 'news/preview', component: NewsPagePreviewComponent},
  {path: 'newspage/ImageEdit', component: NewsPageImageEditComponent}
];

@NgModule({
  imports: [RouterModule.forRoot(routes, { useHash: true })],
  exports: [RouterModule],
})
export class AppRoutingModule {}
