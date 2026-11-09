import {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useState,
  type ReactNode,
} from 'react'
import { fetchBranches } from '../api/facility'
import type { Branch } from '../types'

interface BranchContextValue {
  currentBranch: Branch | null
  branches: Branch[]
  setCurrentBranch: (branch: Branch) => void
  isLoading: boolean
  error: string | null
}

const BranchContext = createContext<BranchContextValue | null>(null)

const BRANCH_STORAGE_KEY = 'currentBranchId'

/** Lấy branch ID đã lưu từ localStorage */
function getSavedBranchId(): number | null {
  const saved = localStorage.getItem(BRANCH_STORAGE_KEY)
  return saved ? Number(saved) : null
}

/** Provider quản lý branch hiện tại cho toàn app */
export function BranchProvider({ children }: { children: ReactNode }) {
  const [branches, setBranches] = useState<Branch[]>([])
  const [currentBranch, setCurrentBranchState] = useState<Branch | null>(null)
  const [isLoading, setIsLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    fetchBranches()
      .then((data) => {
        setBranches(data)
        // Khôi phục branch đã chọn từ localStorage
        const savedId = getSavedBranchId()
        if (savedId) {
          const saved = data.find((b) => b.id === savedId)
          if (saved) {
            setCurrentBranchState(saved)
          } else if (data.length > 0) {
            setCurrentBranchState(data[0])
          }
        } else if (data.length > 0) {
          setCurrentBranchState(data[0])
        }
      })
      .catch((err) => {
        setError(err instanceof Error ? err.message : 'Không tải được danh sách chi nhánh')
      })
      .finally(() => {
        setIsLoading(false)
      })
  }, [])

  const setCurrentBranch = useCallback((branch: Branch) => {
    setCurrentBranchState(branch)
    localStorage.setItem(BRANCH_STORAGE_KEY, String(branch.id))
  }, [])

  return (
    <BranchContext.Provider
      value={{
        currentBranch,
        branches,
        setCurrentBranch,
        isLoading,
        error,
      }}
    >
      {children}
    </BranchContext.Provider>
  )
}

/** Hook lấy branch context - bắt buộc bọc trong BranchProvider */
export function useBranch(): BranchContextValue {
  const ctx = useContext(BranchContext)
  if (!ctx) {
    throw new Error('useBranch must be used within BranchProvider')
  }
  return ctx
}
