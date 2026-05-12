import http from '@/api/http';

export interface Result<T> {
  code: number;
  message: string;
  data: T;
  traceId: string;
  timestamp: string;
}

export interface RolePermissionVO {
  roleId: number;
  roleCode: string;
  roleName: string;
  scopeType: 'ALL' | 'DEPT' | 'SELF' | 'CUSTOM';
  scopeValue?: string | null;
  permissionCodes: string[];
}

export interface PermissionVO {
  id: number;
  permissionCode: string;
  permissionName: string;
  permissionType: string;
}

export const queryRolesApi = () => http.get<Result<RolePermissionVO[]>>('/admin/permissions/roles');
export const queryPermissionsApi = () => http.get<Result<PermissionVO[]>>('/admin/permissions');
export const createRoleApi = (payload: { roleCode: string; roleName: string }) =>
  http.post<Result<RolePermissionVO>>('/admin/permissions/roles', payload);
export const updateRolePermissionsApi = (roleId: number, payload: { permissionCodes: string[] }) =>
  http.put<Result<null>>(`/admin/permissions/roles/${roleId}/permissions`, payload);
export const updateDataScopeApi = (roleId: number, payload: { scopeType: string; scopeValue?: string }) =>
  http.put<Result<null>>(`/admin/permissions/roles/${roleId}/data-scope`, payload);
