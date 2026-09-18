import { useBranch } from '../auth/BranchContext'

/** Dropdown chọn chi nhánh hiện tại - hiển thị khi có nhiều hơn 1 chi nhánh */
export function BranchSelector() {
  const { branches, currentBranch, setCurrentBranch, isLoading } = useBranch()

  if (isLoading) {
    return <span className="branch-selector muted">Đang tải...</span>
  }

  if (branches.length <= 1) {
    return null
  }

  return (
    <select
      className="branch-selector"
      value={currentBranch?.id ?? ''}
      onChange={(e) => {
        const branch = branches.find((b) => b.id === Number(e.target.value))
        if (branch) {
          setCurrentBranch(branch)
        }
      }}
    >
      {branches.map((branch) => (
        <option key={branch.id} value={branch.id}>
          {branch.name}
        </option>
      ))}
    </select>
  )
}
