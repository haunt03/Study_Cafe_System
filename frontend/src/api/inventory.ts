import { apiFetch } from './client'

export interface Ingredient {
  id: number
  branchId: number
  name: string
  unit: string
  stockQty: number
  reorderLevel: number
}

export interface InventoryTransaction {
  id: number
  ingredientId: number
  type: 'IN' | 'OUT' | 'ADJUSTMENT'
  qty: number
  refType: string | null
  refId: number | null
  createdAt: string
}

export interface RecipeLine {
  id: number
  menuItemId: number
  ingredientId: number
  qty: number
}

/** Lấy danh sách nguyên liệu */
export function fetchIngredients(): Promise<Ingredient[]> {
  return apiFetch<Ingredient[]>('/api/v1/inventory/ingredients')
}

/** Tạo nguyên liệu mới */
export function createIngredient(payload: {
  branchId: number
  name: string
  unit: string
  stockQty: number
  reorderLevel: number
}): Promise<Ingredient> {
  return apiFetch<Ingredient>('/api/v1/inventory/ingredients', {
    method: 'POST',
    body: payload,
  })
}

/** Cập nhật nguyên liệu */
export function updateIngredient(
  id: number,
  payload: { name: string; unit: string; reorderLevel: number },
): Promise<Ingredient> {
  return apiFetch<Ingredient>(`/api/v1/inventory/ingredients/${id}`, {
    method: 'PUT',
    body: payload,
  })
}

/** Nhập kho */
export function addStock(id: number, qty: number): Promise<Ingredient> {
  return apiFetch<Ingredient>(`/api/v1/inventory/ingredients/${id}/stock`, {
    method: 'POST',
    body: { qty },
  })
}

/** Trừ kho */
export function reduceStock(id: number, qty: number): Promise<Ingredient> {
  return apiFetch<Ingredient>(`/api/v1/inventory/ingredients/${id}/reduce`, {
    method: 'POST',
    body: { qty },
  })
}

/** Lấy công thức của một món */
export function fetchRecipe(menuItemId: number): Promise<RecipeLine[]> {
  return apiFetch<RecipeLine[]>(`/api/v1/inventory/recipes/${menuItemId}`)
}

/** Thiết lập công thức cho món */
export function setRecipe(
  menuItemId: number,
  lines: { ingredientId: number; qty: number }[],
): Promise<RecipeLine[]> {
  return apiFetch<RecipeLine[]>(`/api/v1/inventory/recipes/${menuItemId}`, {
    method: 'PUT',
    body: lines,
  })
}

/** Lấy lịch sử giao dịch kho */
export function fetchTransactions(): Promise<InventoryTransaction[]> {
  return apiFetch<InventoryTransaction[]>('/api/v1/inventory/transactions')
}
