import { Link } from 'react-router-dom'
import { useState } from 'react'
import '../styles/landing.css'

interface CarouselProps<T> {
  items: T[]
  itemsPerPage?: number
  renderItem: (item: T, index: number) => React.ReactNode
  keyExtractor: (item: T, index: number) => string | number
}

/** Generic carousel component — hiển thị 4 cards mỗi trang */
function Carousel<T>({ items, itemsPerPage = 4, renderItem, keyExtractor }: CarouselProps<T>) {
  const [currentPage, setCurrentPage] = useState(0)
  const totalPages = Math.ceil(items.length / itemsPerPage)
  const startIndex = currentPage * itemsPerPage
  const visibleItems = items.slice(startIndex, startIndex + itemsPerPage)

  const goNext = () => {
    setCurrentPage((prev) => (prev + 1) % totalPages)
  }

  const goPrev = () => {
    setCurrentPage((prev) => (prev - 1 + totalPages) % totalPages)
  }

  if (items.length === 0) {
    return <p className="muted">Không có dữ liệu</p>
  }

  return (
    <div className="carousel">
      {totalPages > 1 && (
        <button
          type="button"
          className="carousel__arrow carousel__arrow--left"
          onClick={goPrev}
          aria-label="Trang trước"
        >
          ◀
        </button>
      )}

      <div className="carousel__viewport">
        <div className="carousel__track" key={currentPage}>
          {visibleItems.map((item, idx) => (
            <div key={keyExtractor(item, idx)} className="carousel__item">
              {renderItem(item, idx)}
            </div>
          ))}
        </div>
      </div>

      {totalPages > 1 && (
        <button
          type="button"
          className="carousel__arrow carousel__arrow--right"
          onClick={goNext}
          aria-label="Trang sau"
        >
          ▶
        </button>
      )}

      {totalPages > 1 && (
        <div className="carousel__dots">
          {Array.from({ length: totalPages }).map((_, idx) => (
            <button
              key={idx}
              type="button"
              className={`carousel__dot ${idx === currentPage ? 'carousel__dot--active' : ''}`}
              onClick={() => setCurrentPage(idx)}
              aria-label={`Trang ${idx + 1}`}
            />
          ))}
        </div>
      )}
    </div>
  )
}

/** Landing page giới thiệu Study Cafe Management System */
export default function LandingPage() {
  const features = [
    {
      icon: '🪑',
      title: 'Sơ đồ bàn trực quan',
      desc: 'Quản lý bàn theo khu vực, theo dõi trạng thái real-time. Khách có thể đặt bàn trước qua web.',
    },
    {
      icon: '🍵',
      title: 'POS thông minh',
      desc: 'Gọi món, xác nhận order và thanh toán chỉ trong vài click. Hỗ trợ nhiều phương thức thanh toán.',
    },
    {
      icon: '📦',
      title: 'Quản lý kho nguyên liệu',
      desc: 'Theo dõi tồn kho, đặt ngưỡng cảnh báo khi sắp hết. Công thức (BOM) tự động trừ nguyên liệu.',
    },
    {
      icon: '📈',
      title: 'Dashboard doanh thu',
      desc: 'Xem doanh thu, top món bán chạy, occupancy bàn theo ngày/tuần/tháng.',
    },
    {
      icon: '🏢',
      title: 'Đa chi nhánh',
      desc: 'Quản lý nhiều chi nhánh trên cùng một hệ thống. Mỗi chi nhánh có menu và kho riêng.',
    },
    {
      icon: '🔐',
      title: 'Phân quyền chi tiết',
      desc: '4 vai trò: Admin, Manager, Staff, Customer. Mỗi vai trò có quyền hạn riêng biệt.',
    },
    {
      icon: '📅',
      title: 'Đặt bàn online',
      desc: 'Khách hàng có thể đặt bàn trước qua web. Hệ thống tự động quản lý lịch đặt.',
    },
    {
      icon: '🎁',
      title: 'Chương trình thành viên',
      desc: 'Tích điểm thưởng cho khách hàng thân thiết. Tự động áp dụng ưu đãi theo hạng.',
    },
  ]

  const menuCategories = [
    {
      icon: '☕',
      name: 'Cà phê',
      desc: 'Cà phê đen, cà phê sữa, bạc xỉu, cappuccino, latte...',
      price: 'Từ 25,000 đ',
      gradient: 'linear-gradient(135deg, #6b4423 0%, #8b5a2b 100%)',
    },
    {
      icon: '🍵',
      name: 'Trà & Trà sữa',
      desc: 'Trà đá, trà sữa trân châu, trà matcha, trà vải...',
      price: 'Từ 15,000 đ',
      gradient: 'linear-gradient(135deg, #d4a574 0%, #c4956a 100%)',
    },
    {
      icon: '🥤',
      name: 'Nước ép',
      desc: 'Nước cam, sinh tố bơ, nước ép dưa hấu tươi mát...',
      price: 'Từ 25,000 đ',
      gradient: 'linear-gradient(135deg, #ff9a56 0%, #ff7e36 100%)',
    },
    {
      icon: '🥐',
      name: 'Bánh & Snack',
      desc: 'Bánh mì, khoai tây chiên, croissant Pháp thơm ngon...',
      price: 'Từ 15,000 đ',
      gradient: 'linear-gradient(135deg, #d4a574 0%, #a67c52 100%)',
    },
    {
      icon: '🍰',
      name: 'Bánh ngọt',
      desc: 'Tiramisu, cheesecake, bánh chocolate, macaron...',
      price: 'Từ 35,000 đ',
      gradient: 'linear-gradient(135deg, #c8a8c0 0%, #a888a0 100%)',
    },
    {
      icon: '🍪',
      name: 'Cookie & Sweet',
      desc: 'Cookie socola chip, brownie, muffin việt quất...',
      price: 'Từ 20,000 đ',
      gradient: 'linear-gradient(135deg, #8b6f47 0%, #6b5537 100%)',
    },
    {
      icon: '🧃',
      name: 'Smoothie',
      desc: 'Smoothie dâu, smoothie xoài, smoothie chuối...',
      price: 'Từ 35,000 đ',
      gradient: 'linear-gradient(135deg, #ffb6c1 0%, #ff8da0 100%)',
    },
    {
      icon: '🥗',
      name: 'Healthy Food',
      desc: 'Salad rau trộn, sandwich, yến mạch, granola bowl...',
      price: 'Từ 45,000 đ',
      gradient: 'linear-gradient(135deg, #a8c69f 0%, #88a87f 100%)',
    },
  ]

  return (
    <div className="landing">
      {/* Background Image */}
      <div className="landing-bg" />

      {/* Navigation Bar */}
      <nav className="landing-nav">
        <div className="landing-nav__brand">
          <span className="landing-nav__logo">☕</span>
          <span className="landing-nav__title">Study Cafe</span>
        </div>
        <div className="landing-nav__links">
          <a href="#features">Tính năng</a>
          <a href="#menu">Thực đơn</a>
          <a href="#stats">Số liệu</a>
          <a href="#testimonials">Đánh giá</a>
        </div>
        <div className="landing-nav__cta">
          <Link to="/login" className="btn btn--ghost-landing">Đăng nhập</Link>
          <Link to="/register" className="btn btn--primary-landing">Đăng ký</Link>
        </div>
      </nav>

      {/* Hero Section */}
      <section className="hero">
        <div className="hero__content">
          <span className="hero__badge">⚡ Hệ thống quản lý hiện đại</span>
          <h1 className="hero__title">
            Quản lý <span className="hero__highlight">Study Cafe</span><br />
            Dễ dàng &amp; Hiệu quả
          </h1>
          <p className="hero__subtitle">
            Giải pháp toàn diện cho quán cà phê học tập: đặt bàn, order món,
            thanh toán và quản lý kho — tất cả trong một nền tảng.
          </p>
          <div className="hero__cta">
            <Link to="/register" className="btn btn--primary-landing btn--large">
              Bắt đầu miễn phí
            </Link>
            <Link to="/login" className="btn btn--ghost-landing btn--large">
              Xem demo
            </Link>
          </div>
          <div className="hero__features">
            <div className="hero__feature">
              <span className="hero__feature-icon">✓</span>
              <span>Không cần cài đặt</span>
            </div>
            <div className="hero__feature">
              <span className="hero__feature-icon">✓</span>
              <span>Đa chi nhánh</span>
            </div>
            <div className="hero__feature">
              <span className="hero__feature-icon">✓</span>
              <span>Báo cáo thời gian thực</span>
            </div>
          </div>
        </div>
        <div className="hero__visual">
          <div className="hero__card hero__card--1">
            <div className="hero__card-icon">📊</div>
            <div className="hero__card-label">Doanh thu hôm nay</div>
            <div className="hero__card-value">+24%</div>
          </div>
          <div className="hero__card hero__card--2">
            <div className="hero__card-icon">☕</div>
            <div className="hero__card-label">Đơn hàng</div>
            <div className="hero__card-value">127</div>
          </div>
          <div className="hero__card hero__card--3">
            <div className="hero__card-icon">👥</div>
            <div className="hero__card-label">Khách đang ngồi</div>
            <div className="hero__card-value">42</div>
          </div>
        </div>
      </section>

      {/* Features Section - CAROUSEL */}
      <section id="features" className="features">
        <div className="section-header">
          <span className="section-badge">Tính năng</span>
          <h2 className="section-title">Mọi thứ bạn cần để vận hành quán</h2>
          <p className="section-subtitle">
            Từ đặt bàn đến quản lý kho — công cụ chuyên nghiệp cho mọi quán cafe học tập
          </p>
        </div>

        <Carousel
          items={features}
          itemsPerPage={4}
          keyExtractor={(_item, idx) => `feature-${idx}`}
          renderItem={(feature) => (
            <div className="feature-card">
              <div className="feature-card__icon">{feature.icon}</div>
              <h3 className="feature-card__title">{feature.title}</h3>
              <p className="feature-card__desc">{feature.desc}</p>
            </div>
          )}
        />
      </section>

      {/* Menu Preview - CAROUSEL */}
      <section id="menu" className="menu-preview">
        <div className="section-header">
          <span className="section-badge">Thực đơn</span>
          <h2 className="section-title">Khám phá thực đơn đa dạng</h2>
          <p className="section-subtitle">
            Từ cà phê truyền thống đến trà sữa hiện đại — mọi thứ bạn cần
          </p>
        </div>

        <Carousel
          items={menuCategories}
          itemsPerPage={4}
          keyExtractor={(_item, idx) => `menu-${idx}`}
          renderItem={(cat) => (
            <div className="menu-card">
              <div className="menu-card__image" style={{ background: cat.gradient }}>
                {cat.icon}
              </div>
              <h4>{cat.name}</h4>
              <p>{cat.desc}</p>
              <span className="menu-card__price">{cat.price}</span>
            </div>
          )}
        />
      </section>

      {/* Stats Section */}
      <section id="stats" className="stats">
        <div className="stats__container">
          <div className="stat-item">
            <div className="stat-item__value">3+</div>
            <div className="stat-item__label">Chi nhánh</div>
          </div>
          <div className="stat-item">
            <div className="stat-item__value">50+</div>
            <div className="stat-item__label">Bàn</div>
          </div>
          <div className="stat-item">
            <div className="stat-item__value">100+</div>
            <div className="stat-item__label">Món ăn</div>
          </div>
          <div className="stat-item">
            <div className="stat-item__value">99.9%</div>
            <div className="stat-item__label">Uptime</div>
          </div>
        </div>
      </section>

      {/* Testimonials - CAROUSEL */}
      <section id="testimonials" className="testimonials">
        <div className="section-header">
          <span className="section-badge">Đánh giá</span>
          <h2 className="section-title">Khách hàng nói gì về chúng tôi</h2>
        </div>

        <Carousel
          items={[
            {
              quote: 'Hệ thống giúp tôi quản lý 3 chi nhánh dễ dàng hơn rất nhiều. POS nhanh, dashboard rõ ràng, nhân viên dễ sử dụng.',
              name: 'Minh Trần',
              role: 'Chủ quán - HCM',
              avatar: 'M',
            },
            {
              quote: 'Tính năng quản lý kho rất hay. Tự động trừ nguyên liệu khi order, cảnh báo khi sắp hết. Tiết kiệm thời gian đáng kể.',
              name: 'Hương Nguyễn',
              role: 'Manager',
              avatar: 'H',
            },
            {
              quote: 'Giao diện đẹp, dễ dùng. Khách có thể đặt bàn online, xem sơ đồ bàn trống — rất tiện lợi.',
              name: 'Khánh Lê',
              role: 'Khách hàng',
              avatar: 'K',
            },
            {
              quote: 'Báo cáo doanh thu chi tiết, top món bán chạy giúp tôi ra quyết định kinh doanh tốt hơn.',
              name: 'Phương Trần',
              role: 'Chủ quán - HN',
              avatar: 'P',
            },
            {
              quote: 'Đội ngũ support nhiệt tình, cập nhật tính năng liên tục. Đáng đồng tiền bát gạo!',
              name: 'Tuấn Nguyễn',
              role: 'Owner',
              avatar: 'T',
            },
          ]}
          itemsPerPage={4}
          keyExtractor={(_item, idx) => `testimonial-${idx}`}
          renderItem={(t) => (
            <div className="testimonial-card">
              <div className="testimonial-card__quote">"</div>
              <p className="testimonial-card__text">{t.quote}</p>
              <div className="testimonial-card__author">
                <div className="testimonial-card__avatar">{t.avatar}</div>
                <div>
                  <strong>{t.name}</strong>
                  <span>{t.role}</span>
                </div>
              </div>
            </div>
          )}
        />
      </section>

      {/* CTA Section */}
      <section className="cta">
        <div className="cta__container">
          <h2 className="cta__title">Sẵn sàng nâng cấp quán cafe của bạn?</h2>
          <p className="cta__subtitle">
            Đăng ký ngay để dùng thử miễn phí 30 ngày. Không cần thẻ tín dụng.
          </p>
          <div className="cta__buttons">
            <Link to="/register" className="btn btn--primary-landing btn--large">
              Bắt đầu miễn phí
            </Link>
            <Link to="/login" className="btn btn--ghost-landing btn--large">
              Đăng nhập
            </Link>
          </div>
        </div>
      </section>

      {/* Footer */}
      <footer className="landing-footer">
        <div className="landing-footer__content">
          <div className="landing-footer__brand">
            <span className="landing-footer__logo">☕</span>
            <span>Study Cafe Management System</span>
          </div>
          <p className="landing-footer__tagline">
            Quiet focus, warm coffee
          </p>
          <p className="landing-footer__copy">
            © 2026 Study Cafe. All rights reserved.
          </p>
        </div>
      </footer>
    </div>
  )
}
