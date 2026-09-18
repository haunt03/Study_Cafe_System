import { apiFetch } from './client'
import type { MenuItem } from '../types'

export interface MenuCategory {
  id: number
  branchId: number
  name: string
  sortOrder: number
}

export interface CreateMenuItemPayload {
  categoryId: number
  branchId: number
  name: string
  price: number
  soldOut?: boolean
  active?: boolean
}

export interface UpdateMenuItemPayload {
  categoryId?: number
  name?: string
  price?: number
  soldOut?: boolean
  active?: boolean
}

/** Lấy toàn bộ món trong thực đơn */
export function fetchMenuItems(): Promise<MenuItem[]> {
  return apiFetch<MenuItem[]>('/api/v1/menu/items')
}

/** Lấy danh sách danh mục */
export function fetchCategories(): Promise<MenuCategory[]> {
  return apiFetch<MenuCategory[]>('/api/v1/menu/categories')
}

/** Tạo danh mục mới */
export function createCategory(payload: { branchId: number; name: string; sortOrder: number }): Promise<MenuCategory> {
  return apiFetch<MenuCategory>('/api/v1/menu/categories', {
    method: 'POST',
    body: payload,
  })
}

/** Cập nhật danh mục */
export function updateCategory(id: number, payload: { name: string; sortOrder: number }): Promise<MenuCategory> {
  return apiFetch<MenuCategory>(`/api/v1/menu/categories/${id}`, {
    method: 'PUT',
    body: payload,
  })
}

/** Tạo món mới */
export function createMenuItem(payload: CreateMenuItemPayload): Promise<MenuItem> {
  return apiFetch<MenuItem>('/api/v1/menu/items', {
    method: 'POST',
    body: payload,
  })
}

/** Cập nhật món */
export function updateMenuItem(id: number, payload: UpdateMenuItemPayload): Promise<MenuItem> {
  return apiFetch<MenuItem>(`/api/v1/menu/items/${id}`, {
    method: 'PUT',
    body: payload,
  })
}

/** Xóa món */
export function deleteMenuItem(id: number): Promise<void> {
  return apiFetch<void>(`/api/v1/menu/items/${id}`, {
    method: 'DELETE',
  })
}
