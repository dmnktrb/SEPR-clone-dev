import { NgModule } from "@angular/core";
import { mapToCanActivate, RouterModule, Routes } from "@angular/router";
import { HomeComponent } from "./components/home/home.component";
import { LoginComponent } from "./components/login/login.component";
import { NewsPageFormComponent } from "./components/newspage/news-page-create/news-page-form.component";
import { NewsPageImageEditComponent } from "./components/newspage/news-page-image-edit/news-page-image-edit.component";
import { NewspageComponent } from "./components/newspage/newspage.component";
import { AuthGuard } from "./guards/auth.guard";

import { Checkout } from "./components/checkout/checkout";
import { CreateEventPageComponent } from "./components/events/create-event-page/create-event-page.component";
import { TotalOverviewComponent } from "./components/events/total-overview.component";
import { ForgotPassword } from "./components/forgot-password/forgot-password.component";
import { MerchandiseDetailedComponent } from "./components/merchandise/merchandise-detailed/merchandise-detailed.component";
import { MerchandiseComponent } from "./components/merchandise/merchandise.component";
import { DetailedNewsComponent } from "./components/newsdetailpage/newsdetailpage.component";
import { ProfileComponent } from "./components/profile/profile.component";
import { QrCodeDisplayComponent } from "./components/qr-code-display/qr-code-display.component";
import { RegisterComponent } from "./components/register/register.component";
import { ResetPassword } from "./components/reset-password/reset-password.component";
import { SeatSelectionComponent } from "./components/seatselection/seatselection.component";
import { SupportComponent } from "./components/support/support.component";
import { MyTicketsComponent } from "./components/tickets/my-tickets.component";
import { UserManagementComponent } from "./components/user-management/user-management.component";
import { AdminGuard } from "./guards/admin.guard";

/**
 * Application routes defining navigation paths and their corresponding components.
 * Includes route protection via AuthGuard and AdminGuard where applicable.
 */
const routes: Routes = [
  { path: "", component: HomeComponent },
  { path: "login", component: LoginComponent },
  { path: "support", component: SupportComponent },
  { path: "forgot-password", component: ForgotPassword },
  { path: "reset-password/:uuid", component: ResetPassword },
  { path: "register", component: RegisterComponent },
  { path: "newspage/create", component: NewsPageFormComponent },
  { path: "newspages/:id", component: DetailedNewsComponent },
  { path: "newspage/ImageEdit/:id", component: NewsPageImageEditComponent },
  { path: "register", component: RegisterComponent },
  {
    path: "newspage",
    component: NewspageComponent,
  },
  {
    path: "merchandise",
    component: MerchandiseComponent,
  },
  {
    path: "merchandise/:merchandiseId",
    component: MerchandiseDetailedComponent,
  },
  {
    path: "events",
    component: TotalOverviewComponent,
  },
  {
    path: "tickets",
    canActivate: mapToCanActivate([AuthGuard]),
    component: MyTicketsComponent,
  },
  {
    path: "seatselection/:performanceId",
    component: SeatSelectionComponent,
  },
  {
    path: "profile",
    canActivate: mapToCanActivate([AuthGuard]),
    component: ProfileComponent,
  },
  {
    path: "event/create",
    canActivate: mapToCanActivate([AdminGuard]),
    component: CreateEventPageComponent,
  },
  {
    path: "checkout",
    canActivate: mapToCanActivate([AuthGuard]),
    component: Checkout,
  },
  {
    path: "qrCode/ofTicket/:hash/:qrUuid/:ticketUuid",
    component: QrCodeDisplayComponent,
  },
  {
    path:"usermanagement",
    canActivate: mapToCanActivate([AdminGuard]),
    component: UserManagementComponent,
  }
];

@NgModule({
  imports: [RouterModule.forRoot(routes, { useHash: true })],
  exports: [RouterModule],
})
export class AppRoutingModule {}
