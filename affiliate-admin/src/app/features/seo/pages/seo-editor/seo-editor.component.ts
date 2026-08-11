import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { SEO_ENTITY_TYPE_LABELS, SeoEntityType, SeoManagedEntityType, SeoMetadata } from '../../models/seo-metadata.model';
import { SEO_ENTITY_ADMIN_ROUTE, SeoEntityOption } from '../../models/seo-entity-option.model';
import { SeoScore } from '../../models/seo-score.model';
import { SeoEditorMode } from '../../components/seo-metadata-form/seo-metadata-form.component';
import { SeoService } from '../../services/seo.service';
import { SeoEntityDirectoryService } from '../../services/seo-entity-directory.service';

@Component({
  selector: 'app-seo-editor',
  templateUrl: './seo-editor.component.html',
  styleUrls: ['./seo-editor.component.scss'],
  standalone: false,
})
export class SeoEditorComponent implements OnInit {
  mode!: SeoEditorMode;
  entityType: SeoEntityType | null = null;
  entityId: string | null = null;
  metadataId: string | null = null;

  entityOption: SeoEntityOption | null = null;
  entityOptionLoading = false;

  score: SeoScore | null = null;
  scoreLoading = false;

  constructor(
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly seoService: SeoService,
    private readonly directory: SeoEntityDirectoryService,
  ) {}

  ngOnInit(): void {
    this.mode = this.route.snapshot.data['mode'] as SeoEditorMode;

    if (this.mode === 'entity') {
      this.entityType = this.route.snapshot.paramMap.get('entityType') as SeoEntityType;
      this.entityId = this.route.snapshot.paramMap.get('entityId');
      if (this.entityType && this.entityId && this.entityType !== 'CUSTOM_PAGE') {
        this.entityOptionLoading = true;
        this.directory.getOne(this.entityType as SeoManagedEntityType, this.entityId).subscribe({
          next: (option) => {
            this.entityOption = option;
            this.entityOptionLoading = false;
          },
          error: () => (this.entityOptionLoading = false),
        });
      }
    } else if (this.mode === 'custom-page') {
      this.entityType = 'CUSTOM_PAGE';
    } else {
      this.metadataId = this.route.snapshot.paramMap.get('metadataId');
    }
  }

  get entityTypeLabel(): string {
    return this.entityType ? SEO_ENTITY_TYPE_LABELS[this.entityType] : 'SEO Record';
  }

  get sourceRoute(): string[] | null {
    if (!this.entityType || !this.entityId || this.entityType === 'CUSTOM_PAGE') {
      return null;
    }
    return [SEO_ENTITY_ADMIN_ROUTE[this.entityType as SeoManagedEntityType], this.entityId];
  }

  onFormLoaded(metadata: SeoMetadata | null): void {
    if (this.mode === 'record' && metadata) {
      this.entityType = metadata.entityType;
      this.entityId = metadata.entityId;
    }
    if (metadata) {
      this.loadScore(metadata.id);
    }
  }

  onSaved(metadata: SeoMetadata): void {
    this.loadScore(metadata.id);
  }

  onBack(): void {
    this.router.navigate(['/seo']);
  }

  private loadScore(metadataId: string): void {
    this.scoreLoading = true;
    this.seoService.getScore(metadataId).subscribe({
      next: (score) => {
        this.score = score;
        this.scoreLoading = false;
      },
      error: () => (this.scoreLoading = false),
    });
  }
}
