import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { Media } from '../../models/media.model';
import { MediaFilter, DEFAULT_MEDIA_FILTER } from '../../models/media-filter.model';
import { MediaSort, DEFAULT_MEDIA_SORT } from '../../models/media-sort.model';
import { MediaService } from '../../services/media.service';
import { ToastService } from '../../../../shared/services/toast.service';

@Component({
  selector: 'app-media-list',
  templateUrl: './media-list.component.html',
  styleUrls: ['./media-list.component.scss'],
  standalone: false,
})
export class MediaListComponent implements OnInit {
  items: Media[] = [];
  loading = true;
  errorMessage: string | null = null;

  filter: MediaFilter = { ...DEFAULT_MEDIA_FILTER };
  sort: MediaSort = { ...DEFAULT_MEDIA_SORT };

  /** Zero-based to match Spring's Pageable. */
  page = 0;
  pageSize = 24;
  readonly pageSizeOptions = [12, 24, 48];
  totalElements = 0;
  totalPages = 0;

  deleteTarget: Media | null = null;
  deleteBusy = false;
  restoreBusyId: string | null = null;

  renameTarget: Media | null = null;
  renameBusy = false;

  constructor(
    private readonly mediaService: MediaService,
    private readonly router: Router,
    private readonly toast: ToastService,
  ) {}

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading = true;
    this.errorMessage = null;

    this.mediaService.search(this.filter, this.page, this.pageSize, this.sort).subscribe({
      next: (result) => {
        this.items = result.content;
        this.totalElements = result.totalElements;
        this.totalPages = result.totalPages;
        this.loading = false;
      },
      error: (error) => {
        this.loading = false;
        this.errorMessage = error?.error?.message ?? 'Unable to load media.';
      },
    });
  }

  /** Windowed around the current page (max 7) so large libraries don't render hundreds of page buttons. */
  get pageNumbers(): number[] {
    const windowSize = 7;
    let start = Math.max(0, this.page - Math.floor(windowSize / 2));
    const end = Math.min(this.totalPages, start + windowSize);
    start = Math.max(0, end - windowSize);
    return Array.from({ length: end - start }, (_, index) => start + index);
  }

  onFilterChange(filter: MediaFilter): void {
    this.filter = filter;
    this.page = 0;
    this.load();
  }

  onSortChange(sort: MediaSort): void {
    this.sort = sort;
    this.load();
  }

  onPageChange(page: number): void {
    if (page >= 0 && page < this.totalPages) {
      this.page = page;
      this.load();
    }
  }

  onPageSizeChange(size: number): void {
    this.pageSize = size;
    this.page = 0;
    this.load();
  }

  onUploadNew(): void {
    this.router.navigate(['/media/upload']);
  }

  onView(item: Media): void {
    this.router.navigate(['/media', item.id]);
  }

  onDownload(item: Media): void {
    this.mediaService.download(item.id).subscribe({
      next: (blob) => this.mediaService.saveBlob(blob, item),
      error: (error) => this.toast.error(error?.error?.message ?? 'Unable to download file.'),
    });
  }

  onRenameRequest(item: Media): void {
    this.renameTarget = item;
  }

  onRenameCancel(): void {
    this.renameTarget = null;
  }

  onRenameConfirm(newName: string): void {
    if (!this.renameTarget) {
      return;
    }

    const target = this.renameTarget;
    this.renameBusy = true;

    this.mediaService.rename(target.id, { originalFileName: newName }).subscribe({
      next: (updated) => {
        this.renameBusy = false;
        this.renameTarget = null;
        this.items = this.items.map((existing) => (existing.id === updated.id ? updated : existing));
        this.toast.success(`File renamed to "${updated.originalFileName}".`);
      },
      error: (error) => {
        this.renameBusy = false;
        this.toast.error(error?.error?.message ?? 'Unable to rename file.');
      },
    });
  }

  onDeleteRequest(item: Media): void {
    this.deleteTarget = item;
  }

  onDeleteCancel(): void {
    this.deleteTarget = null;
  }

  onDeleteConfirm(): void {
    if (!this.deleteTarget) {
      return;
    }

    const target = this.deleteTarget;
    this.deleteBusy = true;

    this.mediaService.delete(target.id).subscribe({
      next: () => {
        this.deleteBusy = false;
        this.deleteTarget = null;
        this.toast.success(`"${target.originalFileName}" moved to trash.`);
        this.load();
      },
      error: (error) => {
        this.deleteBusy = false;
        this.toast.error(error?.error?.message ?? 'Unable to delete file.');
      },
    });
  }

  onRestore(item: Media): void {
    this.restoreBusyId = item.id;

    this.mediaService.restore(item.id).subscribe({
      next: (updated) => {
        this.restoreBusyId = null;
        this.items = this.items.map((existing) => (existing.id === updated.id ? updated : existing));
        this.toast.success(`"${updated.originalFileName}" restored.`);
      },
      error: (error) => {
        this.restoreBusyId = null;
        this.toast.error(error?.error?.message ?? 'Unable to restore file.');
      },
    });
  }
}
