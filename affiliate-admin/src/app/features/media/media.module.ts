import { NgModule } from '@angular/core';
import { SharedModule } from '../../shared/shared.module';
import { MediaRoutingModule } from './media-routing.module';

import { MediaListComponent } from './pages/media-list/media-list.component';
import { MediaUploadComponent } from './pages/media-upload/media-upload.component';
import { MediaViewComponent } from './pages/media-view/media-view.component';

import { MediaGridComponent } from './components/media-grid/media-grid.component';
import { MediaFilterComponent } from './components/media-filter/media-filter.component';
import { MediaRenameModalComponent } from './components/media-rename-modal/media-rename-modal.component';

@NgModule({
  declarations: [
    MediaListComponent,
    MediaUploadComponent,
    MediaViewComponent,
    MediaGridComponent,
    MediaFilterComponent,
    MediaRenameModalComponent,
  ],
  imports: [SharedModule, MediaRoutingModule],
})
export class MediaModule {}
