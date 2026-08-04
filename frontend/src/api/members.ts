import { apiFetch } from './client'
import type { UserResponse } from '../types'

/** Danh sách thành viên / người dùng (admin) */
export function fetchMembers(): Promise<UserResponse[]> {
  return apiFetch<UserResponse[]>('/api/v1/users')
}

/** Chi tiết một thành viên theo id */
export function fetchMember(id: number): Promise<UserResponse> {
  return apiFetch<UserResponse>(`/api/v1/users/${id}`)
}
