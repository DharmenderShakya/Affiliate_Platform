import { NgModule } from '@angular/core';
import { SharedModule } from '../../shared/shared.module';
import { BlogAuthorComponent } from './components/blog-author/blog-author.component';
import { BlogCardComponent } from './components/blog-card/blog-card.component';
import { BlogContentComponent } from './components/blog-content/blog-content.component';
import { BlogHeroComponent } from './components/blog-hero/blog-hero.component';
import { BlogSidebarComponent } from './components/blog-sidebar/blog-sidebar.component';
import { BlogTableOfContentsComponent } from './components/blog-table-of-contents/blog-table-of-contents.component';
import { BlogTagsComponent } from './components/blog-tags/blog-tags.component';
import { RelatedBlogsComponent } from './components/related-blogs/related-blogs.component';
import { SocialShareComponent } from './components/social-share/social-share.component';
import { BlogCategoryComponent } from './pages/blog-category/blog-category.component';
import { BlogDetailComponent } from './pages/blog-detail/blog-detail.component';
import { BlogListComponent } from './pages/blog-list/blog-list.component';
import { BlogTagComponent } from './pages/blog-tag/blog-tag.component';
import { BlogRoutingModule } from './blog-routing.module';

@NgModule({
  declarations: [
    BlogListComponent,
    BlogDetailComponent,
    BlogCategoryComponent,
    BlogTagComponent,
    BlogCardComponent,
    BlogHeroComponent,
    BlogContentComponent,
    BlogSidebarComponent,
    BlogTableOfContentsComponent,
    BlogAuthorComponent,
    BlogTagsComponent,
    RelatedBlogsComponent,
    SocialShareComponent,
  ],
  imports: [SharedModule, BlogRoutingModule],
  exports: [BlogCardComponent],
})
export class BlogModule {}
