export type MediaModuleType =
  | 'PRODUCT'
  | 'CATEGORY'
  | 'BRAND'
  | 'BLOG_ARTICLE'
  | 'BUYING_GUIDE'
  | 'COMPARISON'
  | 'USER'
  | 'GENERAL';

export type MediaType = 'IMAGE' | 'DOCUMENT' | 'VIDEO';

export type StorageProvider = 'LOCAL' | 'S3' | 'CLOUDINARY' | 'AZURE_BLOB' | 'GCS';

/**
 * MediaFolder.id (the Long the backend's folderId params actually expect) is never
 * serialized anywhere - every JSON shape that mentions a folder (this one, and
 * MediaFolderResponse) only exposes its UUID. There's also no /media/folders
 * controller. Together that makes folder browsing/filtering/moving impossible to
 * drive from the frontend today - this summary is display-only.
 */
export interface MediaFolderSummary {
  id: string;
  folderName: string;
  folderPath: string;
}

/** Domain model used throughout the Media feature's components/pages. */
export interface Media {
  id: string;
  fileName: string;
  originalFileName: string;
  fileExtension: string;
  mimeType: string;
  fileSize: number;
  checksum: string | null;
  storageProvider: StorageProvider;
  publicUrl: string | null;
  thumbnailUrl: string | null;
  moduleType: MediaModuleType;
  referenceId: string | null;
  folder: MediaFolderSummary | null;
  width: number | null;
  height: number | null;
  active: boolean;
  deleted: boolean;
  uploadedById: string | null;
  uploadedByName: string | null;
  uploadedAt: string;
  createdAt: string;
  updatedAt: string;
}
