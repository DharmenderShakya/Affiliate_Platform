import { Setting } from './setting.model';

/**
 * Domain model for a setting group - shape of the backend's SettingGroupResponse.
 *
 * NOTE: the backend only ever exposes a group's public UUID here, but creating/updating a
 * Setting and the individual GET/PUT/DELETE /settings/groups/{id} endpoints all require the
 * group's internal numeric id, which no response ever returns - so those per-id group endpoints
 * are unreachable from this client. Everywhere that matters (creating/editing settings via
 * import, filtering, display) uses groupName instead, which IS usable and unique. Groups here are
 * therefore list + create only; there is no working edit/delete for an existing group.
 */
export interface SettingGroup {
  id: string;
  groupName: string;
  description: string | null;
  displayOrder: number;
  active: boolean;
  createdAt: string;
  updatedAt: string;
}

/** Shape of GET /settings/grouped - the shape a settings page actually renders: one section per group. */
export interface SettingGroupWithSettings {
  id: string;
  groupName: string;
  description: string | null;
  displayOrder: number;
  active: boolean;
  settings: Setting[];
}

/** Payload for POST /settings/groups. */
export interface SettingGroupRequest {
  groupName: string;
  description?: string;
  displayOrder?: number;
  active?: boolean;
}
