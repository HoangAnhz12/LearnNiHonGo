import { Component, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { SiteSettingsService } from '../core/site-settings.service';

interface LandingFeature {
  character: string;
  title: string;
  description: string;
}

@Component({
  imports: [RouterLink],
  selector: 'app-landing',
  styleUrl: './landing.component.scss',
  templateUrl: './landing.component.html',
})
export class LandingComponent {
  protected readonly siteSettings = inject(SiteSettingsService);

  protected readonly features: LandingFeature[] = [
    {
      character: 'あ',
      title: 'Từ vựng thực tế',
      description: 'Ghi nhớ từ mới cùng cách đọc và nghĩa dễ hiểu.',
    },
    {
      character: '漢',
      title: 'Kanji từng bước',
      description: 'Khám phá ý nghĩa, cách đọc và nét viết của Kanji.',
    },
    {
      character: '文',
      title: 'Ngữ pháp rõ ràng',
      description: 'Nắm cấu trúc câu và cách dùng qua từng cấp độ.',
    },
  ];

  protected readonly levels = ['N5', 'N4', 'N3', 'N2', 'N1'];

  protected get siteName(): string {
    return this.siteSettings.current()?.siteName || 'Nihongo Master';
  }

  protected get tagline(): string {
    return this.siteSettings.current()?.tagline || 'Học tiếng Nhật theo nhịp độ của bạn';
  }
}
