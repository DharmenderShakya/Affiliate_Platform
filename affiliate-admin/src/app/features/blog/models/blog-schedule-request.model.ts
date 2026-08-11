/** Payload for PATCH /blog-articles/{id}/schedule - scheduledPublishAt must be a future ISO instant. */
export interface BlogSchedulePublicationRequest {
  scheduledPublishAt: string;
}
