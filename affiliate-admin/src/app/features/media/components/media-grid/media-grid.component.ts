import { Component, EventEmitter, Input, Output } from '@angular/core';
import { Media } from '../../models/media.model';
import { MediaSort, MediaSortField } from '../../models/media-sort.model';

const SORT_FIELD_LABEL: Record<MediaSortField, string> = {
  originalFileName: 'Name',
  fileSize: 'File size',
  uploadedAt: 'Upload date',
  createdAt: 'Date added',
};

@Component({
  selector: 'app-media-grid',
  templateUrl: './media-grid.component.html',
  styleUrls: ['./media-grid.component.scss'],
  standalone: false,
})
export class MediaGridComponent {
  @Input() items: Media[] = [];
  @Input({ required: true }) sort!: MediaSort;
  @Input() busyId: string | null = null;

  @Output() readonly sortChange = new EventEmitter<MediaSort>();
  @Output() readonly view = new EventEmitter<Media>();
  @Output() readonly download = new EventEmitter<Media>();
  @Output() readonly rename = new EventEmitter<Media>();
  @Output() readonly deleteRequested = new EventEmitter<Media>();
  @Output() readonly restoreRequested = new EventEmitter<Media>();

  readonly sortFields: MediaSortField[] = ['createdAt', 'uploadedAt', 'originalFileName', 'fileSize'];

  sortFieldLabel(field: MediaSortField): string {
    return SORT_FIELD_LABEL[field];
  }

  onSortFieldChange(field: MediaSortField): void {
    this.sortChange.emit({ field, direction: this.sort.direction });
  }

  onToggleDirection(): void {
    this.sortChange.emit({ field: this.sort.field, direction: this.sort.direction === 'asc' ? 'desc' : 'asc' });
  }

  fileIcon(media: Media): string {
    if (media.mimeType.startsWith('video/')) {
      return 'bi-file-earmark-play';
    }
    switch (media.fileExtension.toLowerCase()) {
      case 'pdf':
        return 'bi-file-earmark-pdf';
      case 'docx':
        return 'bi-file-earmark-word';
      case 'xlsx':
        return 'bi-file-earmark-excel';
      default:
        return 'bi-file-earmark';
    }
  }

  formatFileSize(bytes: number): string {
    if (bytes < 1024) {
      return `${bytes} B`;
    }
    const units = ['KB', 'MB', 'GB'];
    let value = bytes / 1024;
    let unitIndex = 0;
    while (value >= 1024 && unitIndex < units.length - 1) {
      value /= 1024;
      unitIndex++;
    }
    return `${value.toFixed(1)} ${units[unitIndex]}`;
  }
}
