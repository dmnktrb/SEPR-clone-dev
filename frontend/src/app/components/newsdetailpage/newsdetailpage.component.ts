import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { NewsPageService } from 'src/app/services/news-page.service';
import { NewsPage } from 'src/app/dtos/newsPage';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';

@Component({
  selector: 'app-newsdetailpage',
  templateUrl: './newsdetailpage.component.html',
  styleUrls: ['./newsdetailpage.component.scss'],
  imports: [CommonModule, RouterModule],
})
export class DetailedNewsComponent implements OnInit {
  newsPage?: NewsPage;

  constructor(
    private route: ActivatedRoute,
    private newsPageService: NewsPageService
  ) {}

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    if (id) {
      this.newsPageService.getNewsPageById(id).subscribe({
        next: (data) => this.newsPage = data,
        error: (err) => console.error('Error loading newspage', err)
      });
    }
  }
}
