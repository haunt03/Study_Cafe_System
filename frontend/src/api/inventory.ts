import { apiFetch } from './client'

export interface Ingredient {
  id: number
  branchId: number
  name: string
  unit: string
  stockQty: number
  reorderLevel: number
  unitCost: number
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

export function fetchIngredients(): Promise<Ingredient[]> {
  return apiFetch<Ingredient[]>('/api/v1/inventory/ingredients')
}

export function updateIngredientCost(id: number, unitCost: number): Promise<Ingredient> {
  return apiFetch<Ingredient>(`/api/v1/inventory/ingredients/${id}/cost`, {
    method: 'PUT',
    body: { unitCost },
  })
}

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

export function updateIngredient(
  id: number,
  payload: { name: string; unit: string; reorderLevel: number },
): Promise<Ingredient> {
  return apiFetch<Ingredient>(`/api/v1/inventory/ingredients/${id}`, {
    method: 'PUT',
    body: payload,
  })
}

export function addStock(id: number, qty: number): Promise<Ingredient> {
  return apiFetch<Ingredient>(`/api/v1/inventory/ingredients/${id}/stock`, {
    method: 'POST',
    body: { qty },
  })
}

export function reduceStock(id: number, qty: number): Promise<Ingredient> {
  return apiFetch<Ingredient>(`/api/v1/inventory/ingredients/${id}/reduce`, {
    method: 'POST',
    body: { qty },
  })
}

export function fetchRecipe(menuItemId: number): Promise<RecipeLine[]> {
  return apiFetch<RecipeLine[]>(`/api/v1/inventory/recipes/${menuItemId}`)
}

export function setRecipe(
  menuItemId: number,
  lines: { ingredientId: number; qty: number }[],
): Promise<RecipeLine[]> {
  return apiFetch<RecipeLine[]>(`/api/v1/inventory/recipes/${menuItemId}`, {
    method: 'PUT',
    body: lines,
  })
}

export function fetchTransactions(): Promise<InventoryTransaction[]> {
  return apiFetch<InventoryTransaction[]>('/api/v1/inventory/transactions')
}
