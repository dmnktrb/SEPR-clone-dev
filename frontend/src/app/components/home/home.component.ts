import {
  AfterViewInit,
  Component,
  ElementRef,
  OnDestroy,
  OnInit,
  Directive
} from '@angular/core';
import { AuthService } from '../../services/auth.service';
import { SearchbarEventsComponent } from 'src/app/components/events/upcomingEvents/searchbar/searchbar-events/searchbar-events.component';
import { Router } from '@angular/router';
import { searchEventDto } from 'src/app/dtos/events';
import { EventService } from 'src/app/services/event.service';
import { EventDto, EventInfoDto } from 'src/app/dtos/events';
import { NewsPageService } from 'src/app/services/news-page.service';
import { NewsPage } from 'src/app/dtos/newsPage';
import { MerchProductService } from 'src/app/services/merchproduct.service';
import { mapToMerchInfoDtoWithPicture, MerchInfoDto, MerchInfoDtoWithPicture } from "../../dtos/merchProduct";
import { ToastrService } from "ngx-toastr";

@Component({
  selector: 'app-home',
  templateUrl: './home.component.html',
  styleUrls: ['./home.component.scss'],
  standalone: false,
})
export class HomeComponent implements OnInit, AfterViewInit, OnDestroy {

  /**
   * Constructor for the component.
   *
   * @param authService AuthService for authentication.
   * @param service EventService for event related queries.
   * @param router Router for navigation.
   * @param newsservice NewsPageService for NewsPage related queries.
   */
  constructor(
    public authService: AuthService,
    public service: EventService,
    private router: Router,
    private newsservice: NewsPageService,
    private toastr: ToastrService,
    private merchService: MerchProductService,
  ) { }

  /**
   * A list of NewsPages, randomly selected.
   */
  randomNewsPages: NewsPage[] = [];

  /**
   * Search input for searching an event.
   */
  searchEventDto: searchEventDto = {
    title: '',
    duration: null,
    type: '',
    content: ' null',
  };

  /**
   * Array containing the URLs of the images for display.
   */
  images: string[] = [];

  /**
   * The data currently displayed
   */
  currentData: any[] = [];

  /**
   * A list of events used to promote them further by displaying them in the homepage.
   */
  featuredEvents: EventInfoDto[] = [];

  /**
   * Array containing the URLs of the images for display of the featured events.
   */
  imagesForFeaturedEvents: string[] = [];

  /**
   * Different categories for search.
   */
  categories = ['Theater', 'Opera', 'Concert', 'Festival'];

  /**
   * The category currently selected for search.
   */
  selectedCategory: string = this.categories[0];

  /**
   * The search input as a string.
   */
  searchText: string = '';

  /**
   * Dto for getting merch with no pictures
   */
  merchListNoPicture: MerchInfoDto[] = [];

  /**
   * Dto for getting merch info with pictures
   */
  merchList: MerchInfoDtoWithPicture[] = [];

  /**
   * Lifecycle hook, runs upon initialisation.
   * Fetches data for display puropses.
   */
  ngOnInit() {
    this.fetchData();
    this.fetchRandomNewsPages();
    this.loadData()
  }

  /**
   * Lifecycle hook that is called after Angular has fully initialized the component's view.
   * This is used here to trigger a delayed reinitialization of the scroll animation manager.
   */
  ngAfterViewInit() {
    setTimeout(() => {
      if ((window as any).scrollAnimationManager) {
        (window as any).scrollAnimationManager.reinitialize();
      }
    }, 100);
  }

  /**
   * Lifecycle hook that is called just before the component is destroyed.
   * This ensures that any scroll-related animations or listeners are properly cleaned up by destroying the scroll animation manager.
   */
  ngOnDestroy() {
    if ((window as any).scrollAnimationManager) {
      (window as any).scrollAnimationManager.destroy();
    }
  }

  /**
   * Method to extract images form the data.
   * Saves them as URLS.
   *
   * @param data the data fetched from the backend.
   */
  extractImagesFromCurrentData(data: any) {
    this.images = [];
    const imageUrls: string[] = data.imageUrls || [];
    const mediaTypes: (string | null)[] = data.mediaType || [];
    if (imageUrls.length === 0) return;

    for (let i = 0; i < 12; i++) {
      const index = i % imageUrls.length;
      const base64Str = imageUrls[index];
      const type = mediaTypes[index] || 'jpeg';
      const dataUrl = `data:image/${type};base64,${base64Str}`;
      this.images.push(dataUrl);
    }
  }

  /**
   * Method to extract images from the featured Events.
   * Saves them as base64 String.
   *
   * @param events a list containing information about the events.
   */
  extractImagesFromFeaturedEvents(events: EventInfoDto[]) {
    this.imagesForFeaturedEvents = [];

    if (!events || events.length === 0) return;

    for (let i = 0; i < events.length; i++) {
      const event = events[i];
      const base64Str = event.image || '';
      const type = event.mediaType || 'jpeg';

      if (!base64Str) {
        this.imagesForFeaturedEvents.push('');
        continue;
      }

      const dataUrl = `data:image/${type};base64,${base64Str}`;
      this.imagesForFeaturedEvents.push(dataUrl);
    }
  }

  /**
   * Fetches a list of non-draft news pages and selects 3 at random.
   */
  fetchRandomNewsPages() {
    this.newsservice.getNewspageSimpleNonDraft().subscribe({
      next: (newsPages: NewsPage[]) => {
        if (!newsPages || newsPages.length === 0) return;
        const shuffled = [...newsPages].sort(() => 0.5 - Math.random());
        this.randomNewsPages = shuffled.slice(0, 3);
        console.log('Random News:', this.randomNewsPages);
      },
      error: (err) => {
        console.error('Failed to fetch news pages:', err);
      },
    });
  }

  /**
   * Navigates to the detail view of a specific news page.
   */
  goToNews(id: number) {
    this.router.navigate(['/newspages', id]);
  }

  /**
   * Selects or deselects a category for filtering.
   */
  selectCategory(category: string) {
    this.selectedCategory = category === this.selectedCategory ? null : category;
  }

  /**
   * Submits the event search form with filters.
   */
  onSubmit(): void {
    this.searchEventDto.title = this.searchText;
    this.searchEventDto.type = this.selectedCategory;
    const queryParams = {
      event: true,
      title: this.searchText,
      type: this.selectedCategory
    };
    this.router.navigate(['/events'], { fragment: 'events', queryParams });

    this.searchEventDto.title = '';
    this.searchEventDto.type = '';
  }

  /**
   * Fetches top 10 events for the current month and processes data.
   */
  fetchData() {
    this.service.getTop10EventsByMonth('June', 'All').subscribe({
      next: (data) => {
        this.currentData = data;
        this.extractImagesFromCurrentData(this.currentData);
        this.fetchFeaturedEvents(this.currentData);
      },
      error: (error) => {
        console.error('Error fetching data:', error);
      },
    });
  }

  /**
   * Navigates to the event detail page.
   */
  goToEvent(event: { id: string }) {
    this.router.navigate(['/events', event.id]);
  }

  /**
   * Returns images for a specific column in a 3-column layout.
   */
  getImagesForColumn(colIndex: number): string[] {
    const colCount = 3;
    const totalImages = this.images.length;
    const itemsPerCol = Math.ceil(totalImages / colCount);
    const startIndex = colIndex * itemsPerCol;
    const endIndex = Math.min(startIndex + itemsPerCol, totalImages);
    return this.images.slice(startIndex, endIndex);
  }

  /**
   * Loads detailed info for featured events and extracts their images.
   */
  fetchFeaturedEvents(data: any) {
    const randomIds = this.getFeaturedEvents(data);
    this.featuredEvents = [];
    let loadedCount = 0;

    randomIds.forEach((id) => {
      this.service.getEventInfoDtoById(id).subscribe({
        next: (infoDto: EventInfoDto) => {
          this.featuredEvents.push(infoDto);
          loadedCount++;
          if (loadedCount === randomIds.length) {
            this.extractImagesFromFeaturedEvents(this.featuredEvents);
          }
        },
        error: (err) => {
          console.error('Error at loading EventInfoDto:', err);
          loadedCount++;
        },
      });
    });
  }

  /**
   * Selects 3 random event IDs from the list of available IDs.
   */
  getFeaturedEvents(data: any): number[] {
    if (!data || !Array.isArray(data.eventIds) || data.eventIds.length === 0) {
      return [];
    }

    const eventIdsCopy = [...data.eventIds];
    for (let i = eventIdsCopy.length - 1; i > 0; i--) {
      const j = Math.floor(Math.random() * (i + 1));
      [eventIdsCopy[i], eventIdsCopy[j]] = [eventIdsCopy[j], eventIdsCopy[i]];
    }

    return eventIdsCopy.slice(0, 3);
  }

  /**
     * loads all merch products out of the backend to display them
     */
  public loadData() {
    this.merchService.getAll().subscribe({
      next: (merchList) => {
        this.merchListNoPicture = merchList;
        this.loadImages();
        console.log(merchList);

      },
      error: (err) => {
        this.toastr.error(err.message);
      }
    });
  }

  randomMerchList = [];

  getRandomMerchItems(count: number): void {
    const shuffled = [...this.merchList].sort(() => 0.5 - Math.random());
    this.randomMerchList = shuffled.slice(0, count);
  }


  loadImages() {
    this.merchList = [];
    if (this.merchListNoPicture) {
      let loaded = 0;
      const total = this.merchListNoPicture.length;

      this.merchListNoPicture.forEach(merch => {
        this.merchService.getImageBlob(merch.merchId).subscribe({
          next: (merchImage) => {
            const imageUrl = merchImage && merchImage.size > 0
              ? URL.createObjectURL(merchImage)
              : 'https://ralfvanveen.com/wp-content/uploads/2021/06/Placeholder-_-Glossary.svg';

            this.merchList.push(mapToMerchInfoDtoWithPicture(merch, imageUrl));
            loaded++;
            if (loaded === total) {
              this.getRandomMerchItems(4); // Nur 4 zufällige Items anzeigen
            }
          },
          error: () => {
            this.merchList.push(mapToMerchInfoDtoWithPicture(merch, 'https://ralfvanveen.com/wp-content/uploads/2021/06/Placeholder-_-Glossary.svg'));
            loaded++;
            if (loaded === total) {
              this.getRandomMerchItems(4);
            }
          }
        });
      });
    }
  }


}
