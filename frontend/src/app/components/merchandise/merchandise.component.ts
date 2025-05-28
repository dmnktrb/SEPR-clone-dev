import { Component, OnInit } from "@angular/core";
import { NewsPageService } from "../../services/news-page.service";
import { NewsPage } from "../../dtos/newsPage";
import { AuthService } from "../../services/auth.service";
import { Events } from "../../dtos/events";
import { EventService } from "../../services/event.service";
import { Router, RouterLink } from "@angular/router";
import { ReadNewsByUser } from "../../dtos/applicationUser";
import { ApplicationuserService } from "../../services/applicationuser.service";
import { Observable } from "rxjs";
import { ModalService } from '../../services/modal.service';
import { CommonModule } from "@angular/common";
import { FormsModule } from "@angular/forms";


@Component({
  selector: "app-merchandise",
  templateUrl: "./merchandise.component.html",
  styleUrls: ["./merchandise.component.scss"],
  imports: [CommonModule, RouterLink, FormsModule],
  standalone: true,
})
export class MerchandiseComponent implements OnInit {
  error = false;
  errorMessage = "";
  showSuccessMessage = false;
  showDrafts = false;

  currentNewsPage: NewsPage;
  allEvents: Events[] = [];

  private newsPage: NewsPage[];
  numberOfDrafts: number;
  numberOfNewsPages: number;
  private readIds: number[];
  activeTab: String = "news";

  constructor(
    private newsPageService: NewsPageService,
    private eventService: EventService,
    private authService: AuthService,
    private applicationUserService: ApplicationuserService,
    private router: Router,
    private modalService: ModalService,
  ) {}

  ngOnInit() {

  }

}
