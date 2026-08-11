import { Component } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { CompareService } from '../../user-features/services/compare.service';
import { WishlistService } from '../../user-features/services/wishlist.service';

@Component({
  selector: 'app-header',
  templateUrl: './header.component.html',
  styleUrl: './header.component.scss',
  standalone: false,
})
export class HeaderComponent {
  readonly siteName = environment.siteName;
  readonly wishlistCount$: Observable<number>;
  readonly compareCount$: Observable<number>;

  constructor(
    private readonly wishlistService: WishlistService,
    private readonly compareService: CompareService,
  ) {
    this.wishlistCount$ = this.wishlistService.count$;
    this.compareCount$ = this.compareService.count$;
  }
}
