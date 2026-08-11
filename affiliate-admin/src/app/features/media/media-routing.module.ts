import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { MediaListComponent } from './pages/media-list/media-list.component';
import { MediaUploadComponent } from './pages/media-upload/media-upload.component';
import { MediaViewComponent } from './pages/media-view/media-view.component';

const routes: Routes = [
  { path: '', component: MediaListComponent },
  { path: 'upload', component: MediaUploadComponent },
  { path: ':id', component: MediaViewComponent },
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule],
})
export class MediaRoutingModule {}
