interface ErrorBannerProps {
  message: string | null
  onDismiss?: () => void
}

/** Banner hiển thị lỗi API cho người dùng */
export default function ErrorBanner({ message, onDismiss }: ErrorBannerProps) {
  if (!message) return null

  return (
    <div className="error-banner" role="alert">
      <span>{message}</span>
      {onDismiss && (
        <button type="button" className="error-banner__dismiss" onClick={onDismiss}>
          ×
        </button>
      )}
    </div>
  )
}
