import {Component, OnInit} from '@angular/core';
import {FormControl, FormGroup} from "@angular/forms";
import {searchByArtistsService} from "../../services/searchByArtist.service";
import {Events} from "../../dtos/events";

@Component({
    selector: 'app-footer',
    templateUrl: './footer.component.html',
    styleUrls: ['./footer.component.scss'],
    standalone: false
})
export class FooterComponent implements OnInit {

  constructor(private service: searchByArtistsService) { }

  ngOnInit() {
    this.events = [];
  }

  events: Events[] = [];

  artistForm = new FormGroup({
    firstName: new FormControl(''),
    lastName: new FormControl(''),
    bandName: new FormControl(''),
    stageName: new FormControl('')
  });

  submitArtist(): void {
    const artistData = this.artistForm.value;
    this.service.fetchEventsBySearchingByArtists(artistData).subscribe({
      next: (events) => {
        this.events = events;
        console.log('Events:', events);
      },
      error: (error) => {
        console.error('Search failed:', error);
      }
    });
  }

}
