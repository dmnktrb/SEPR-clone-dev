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

interface EventWithImage {
  event: EventInfoDto;
  imageUrl: string;
}

interface AnimationConfig {
  threshold: number;
  duration: number;
  delay: number;
}

@Component({
  selector: 'app-home',
  templateUrl: './home.component.html',
  styleUrls: ['./home.component.scss'],
  standalone: false,
})
export class HomeComponent implements OnInit, AfterViewInit, OnDestroy {

  private observedElements: Set<Element> = new Set();
  private intersectionObserver!: IntersectionObserver;

  /**
   * Constructor for the component.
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
   * Array containing events with their corresponding images for the carousel
   */
  eventsWithImages: EventWithImage[] = [];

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
   * List for random merch items to display on the homepage
   */
  randomMerchList = [];

  /**
   * Lifecycle hook, runs upon initialisation.
   * Fetches data for display purposes.
   */
  ngOnInit() {
    this.initializeIntersectionObserver();
    this.fetchData();
    this.fetchRandomNewsPages();
    this.loadData();
  }

  /**
   * Lifecycle hook that is called after Angular has fully initialized the component's view.
   */
  ngAfterViewInit() {
    setTimeout(() => {
      this.setupScrollAnimations();
      if ((window as any).scrollAnimationManager) {
        (window as any).scrollAnimationManager.reinitialize();
      }
    }, 500);
  }

  /**
   * Lifecycle hook that is called just before the component is destroyed.
   */
  ngOnDestroy() {
    if (this.intersectionObserver) {
      this.intersectionObserver.disconnect();
    }
    this.observedElements.clear();
    
    if ((window as any).scrollAnimationManager) {
      (window as any).scrollAnimationManager.destroy();
    }
  }

  /**
   * Initializes the Intersection Observer for scroll animations
   */
  private initializeIntersectionObserver(): void {
    const options = {
      root: null,
      rootMargin: '0px 0px -100px 0px',
      threshold: 0.1
    };

    this.intersectionObserver = new IntersectionObserver((entries) => {
      entries.forEach(entry => {
        if (entry.isIntersecting) {
          this.animateElement(entry.target);
          this.intersectionObserver.unobserve(entry.target);
          this.observedElements.delete(entry.target);
        }
      });
    }, options);
  }

  /**
   * Sets up scroll animations for all animatable elements
   */
  private setupScrollAnimations(): void {
    const animatableElements = document.querySelectorAll('[data-animate]');
    
    animatableElements.forEach((element, index) => {
      // Add initial hidden state
      element.classList.add('opacity-0', 'transform', 'transition-all', 'duration-700', 'ease-out');
      
      const animationType = element.getAttribute('data-animate') || 'fadeInUp';
      this.setInitialAnimationState(element, animationType);
      
      // Add to observer
      this.observedElements.add(element);
      this.intersectionObserver.observe(element);
    });
  }

  /**
   * Sets initial animation state based on animation type
   */
  private setInitialAnimationState(element: Element, animationType: string): void {
    switch (animationType) {
      case 'fadeInUp':
        element.classList.add('translate-y-8');
        break;
      case 'fadeInDown':
        element.classList.add('-translate-y-8');
        break;
      case 'fadeInLeft':
        element.classList.add('-translate-x-20');
        break;
      case 'fadeInRight':
        element.classList.add('translate-x-8');
        break;
      case 'fadeIn':
        // Only opacity change needed
        break;
      case 'zoomIn':
        element.classList.add('scale-95');
        break;
      case 'slideInUp':
        element.classList.add('translate-y-30');
        break;
    }
  }

  /**
   * Animates element when it comes into view
   */
  private animateElement(element: Element): void {
    const animationType = element.getAttribute('data-animate') || 'fadeInUp';
    const delay = parseInt(element.getAttribute('data-delay') || '0');
    
    setTimeout(() => {
      // Remove initial state and add final state
      switch (animationType) {
        case 'fadeInUp':
          element.classList.remove('opacity-0', 'translate-y-8');
          element.classList.add('opacity-100', 'translate-y-0');
          break;
        case 'fadeInDown':
          element.classList.remove('opacity-0', '-translate-y-8');
          element.classList.add('opacity-100', 'translate-y-0');
          break;
        case 'fadeInLeft':
          element.classList.remove('opacity-0', '-translate-x-20');
          element.classList.add('opacity-100', 'translate-x-0');
          break;
        case 'fadeInRight':
          element.classList.remove('opacity-0', 'translate-x-8');
          element.classList.add('opacity-100', 'translate-x-0');
          break;
        case 'fadeIn':
          element.classList.remove('opacity-0');
          element.classList.add('opacity-100');
          break;
        case 'zoomIn':
          element.classList.remove('opacity-0', 'scale-95');
          element.classList.add('opacity-100', 'scale-100');
          break;
        case 'slideInUp':
          element.classList.remove('opacity-0', 'translate-y-30');
          element.classList.add('opacity-100', 'translate-y-0');
          break;
      }
    }, delay);
  }

  /**
   * Method to extract images from the data and create events with images array.
   */
  extractImagesFromCurrentData(data: any) {
    this.images = [];
    this.eventsWithImages = [];

    const imageUrls: string[] = data.imageUrls || [];
    const mediaTypes: (string | null)[] = data.mediaType || [];
    const eventIds: number[] = data.eventIds || [];

    if (imageUrls.length === 0) return;

    const imageEventPairs: { imageUrl: string, eventId: number }[] = [];

    for (let i = 0; i < imageUrls.length && i < eventIds.length; i++) {
      const base64Str = imageUrls[i];
      const type = mediaTypes[i] || 'jpeg';
      const dataUrl = `data:image/${type};base64,${base64Str}`;
      const eventId = eventIds[i];

      imageEventPairs.push({ imageUrl: dataUrl, eventId });
    }

    for (let i = 0; i < 12; i++) {
      const index = i % imageEventPairs.length;
      const pair = imageEventPairs[index];
      this.images.push(pair.imageUrl);

      this.eventsWithImages.push({
        event: { id: pair.eventId } as EventInfoDto,
        imageUrl: pair.imageUrl
      });
    }

    // Setup animations for carousel after data is loaded
    setTimeout(() => {
      this.setupScrollAnimations();
    }, 300);
  }

  /**
   * Method to extract images from the featured Events.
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

    this.updateEventsWithImages();
    
    // Setup animations for featured events
    setTimeout(() => {
      this.setupScrollAnimations();
    }, 300);
  }

  /**
   * Updates the eventsWithImages array with proper event information
   */
  updateEventsWithImages() {
    for (let i = 0; i < this.eventsWithImages.length; i++) {
      const eventId = this.eventsWithImages[i].event?.id;
      if (eventId) {
        const fullEventInfo = this.featuredEvents.find(event => event.id === eventId);
        if (fullEventInfo) {
          this.eventsWithImages[i] = {
            ...this.eventsWithImages[i],
            event: fullEventInfo
          };
        }
      }
    }
  }

  /**
   * Returns events with images for a specific column in a 3-column layout.
   */
  getEventsForColumn(colIndex: number): EventWithImage[] {
    const colCount = 3;
    const totalItems = this.eventsWithImages.length;
    const itemsPerCol = Math.ceil(totalItems / colCount);
    const startIndex = colIndex * itemsPerCol;
    const endIndex = Math.min(startIndex + itemsPerCol, totalItems);
    return this.eventsWithImages.slice(startIndex, endIndex);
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
   * Handles click on carousel image and navigates to event detail
   */
  onCarouselImageClick(eventWithImage: EventWithImage) {
    if (eventWithImage.event && eventWithImage.event.id) {
      this.router.navigate(['/events'], { queryParams: { id: eventWithImage.event.id } });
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
        
        // Setup animations for news items
        setTimeout(() => {
          this.setupScrollAnimations();
        }, 300);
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
   * Loads detailed info for featured events and extracts their images.
   */
  fetchFeaturedEvents(data: any) {
    const allEventIds = data.eventIds || [];
    this.featuredEvents = [];
    let loadedCount = 0;

    allEventIds.forEach((id) => {
      this.service.getEventInfoDtoById(id).subscribe({
        next: (infoDto: EventInfoDto) => {
          this.featuredEvents.push(infoDto);
          loadedCount++;
          if (loadedCount === allEventIds.length) {
            this.extractImagesFromFeaturedEvents(this.featuredEvents);
            this.updateEventsWithImages();
          }
        },
        error: (err) => {
          console.error('Error at loading EventInfoDto:', err);
          loadedCount++;
          if (loadedCount === allEventIds.length) {
            this.extractImagesFromFeaturedEvents(this.featuredEvents);
            this.updateEventsWithImages();
          }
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

  /**
   * get a random selection of merch items to display on the homepage
   */
  getRandomMerchItems(count: number): void {
    const shuffled = [...this.merchList].sort(() => 0.5 - Math.random());
    this.randomMerchList = shuffled.slice(0, count);
    
    // Setup animations for merch items
    setTimeout(() => {
      this.setupScrollAnimations();
    }, 300);
  }

  /**
   * Loads images for each merch item that does not have a picture
   */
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
              : 'assets/no-image.svg';

            this.merchList.push(mapToMerchInfoDtoWithPicture(merch, imageUrl));
            loaded++;
            if (loaded === total) {
              this.getRandomMerchItems(4);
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