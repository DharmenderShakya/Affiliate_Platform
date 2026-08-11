import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { StatusBadgeComponent } from './components/status-badge/status-badge.component';
import { DeleteConfirmationModalComponent } from './components/delete-confirmation-modal/delete-confirmation-modal.component';
import { LoadingSpinnerComponent } from './components/loading-spinner/loading-spinner.component';
import { ToastContainerComponent } from './components/toast-container/toast-container.component';

@NgModule({
  declarations: [
    StatusBadgeComponent,
    DeleteConfirmationModalComponent,
    LoadingSpinnerComponent,
    ToastContainerComponent,
  ],
  imports: [CommonModule, ReactiveFormsModule, FormsModule, RouterModule],
  exports: [
    CommonModule,
    ReactiveFormsModule,
    FormsModule,
    RouterModule,
    StatusBadgeComponent,
    DeleteConfirmationModalComponent,
    LoadingSpinnerComponent,
    ToastContainerComponent,
  ],
})
export class SharedModule {}
