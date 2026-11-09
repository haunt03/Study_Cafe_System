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

export function fetchIngredients(): Promise<Ingredient[]> {
  return apiFetch<Ingredient[]>('/api/v1/inventory/ingredients')
}

export function updateIngredientCost(id: number, unitCost: number): Promise<Ingredient> {
  return apiFetch<Ingredient>(`/api/v1/inventory/ingredients/${id}/cost`, {
    method: 'PUT',
    body: { unitCost },
  })
}
