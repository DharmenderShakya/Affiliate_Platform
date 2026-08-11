import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { Media } from '../../models/media.model';
import { MediaService } from '../../services/media.service';
import { ToastService } from '../../../../shared/services/toast.service';

@Component({
  selector: 'app-media-view',
  templateUrl: './media-view.component.html',
  styleUrls: ['./media-view.component.scss'],
  standalone: false,
})
export class MediaViewComponent implements OnInit {
  media: Media | null = null;
  loading = true;
  errorMessage: string | null = null;

  deleteConfirmVisible = false;
  deleteBusy = false;
  restoreBusy = false;

  renameModalVisible = false;
  renameBusy = false;

  constructor(
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly mediaService: MediaService,
    private readonly toast: ToastService,
  ) {}

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id')!;

    this.mediaService.getById(id).subscribe({
      next: (media) => {
        this.media = media;
        this.loading = false;
      },
      error: (error) => {
        this.loading = false;
        this.errorMessage = error?.error?.message ?? 'Unable to load media.';
      },
    });
  }

  onBack(): void {
    this.router.navigate(['/media']);
  }

  onDownload(): void {
    if (!this.media) {
      return;
    }
    const media = this.media;
    this.mediaService.download(media.id).subscribe({
      next: (blob) => this.mediaService.saveBlob(blob, media),
      error: (error) => this.toast.error(error?.error?.message ?? 'Unable to download file.'),
    });
  }

  onRenameRequest(): void {
    this.renameModalVisible = true;
  }

  onRenameCancel(): void {
    this.renameModalVisible = false;
  }

  onRenameConfirm(newName: string): void {
    if (!this.media) {
      return;
    }

    this.renameBusy = true;
    this.mediaService.rename(this.media.id, { originalFileName: newName }).subscribe({
      next: (updated) => {
        this.renameBusy = false;
        this.renameModalVisible = false;
        this.media = updated;
        this.toast.success(`File renamed to "${updated.originalFileName}".`);
      },
      error: (error) => {
        this.renameBusy = false;
        this.toast.error(error?.error?.message ?? 'Unable to rename file.');
      },
    });
  }

  onDeleteRequest(): void {
    this.deleteConfirmVisible = true;
  }

  onDeleteCancel(): void {
    this.deleteConfirmVisible = false;
  }

  onDeleteConfirm(): void {
    if (!this.media) {
      return;
    }

    const media = this.media;
    this.deleteBusy = true;

    this.mediaService.delete(media.id).subscribe({
      next: () => {
        this.deleteBusy = false;
        this.deleteConfirmVisible = false;
        this.toast.success(`"${media.originalFileName}" moved to trash.`);
        this.router.navigate(['/media']);
      },
      error: (error) => {
        this.deleteBusy = false;
        this.toast.error(error?.error?.message ?? 'Unable to delete file.');
      },
    });
  }

  onRestore(): void {
    if (!this.media) {
      return;
    }

    this.restoreBusy = true;
    this.mediaService.restore(this.media.id).subscribe({
      next: (updated) => {
        this.restoreBusy = false;
        this.media = updated;
        this.toast.success(`"${updated.originalFileName}" restored.`);
      },
      error: (error) => {
        this.restoreBusy = false;
        this.toast.error(error?.error?.message ?? 'Unable to restore file.');
      },
    });
  }
}
