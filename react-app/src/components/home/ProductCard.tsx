import { Link, useLocation, useNavigate } from 'react-router-dom'
import { toast } from 'sonner'
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome'
import { faCartPlus, faHeart, faStar } from '@fortawesome/free-solid-svg-icons'
import type { HomeProduct, Lang } from '../../types/home'
import { localized } from '../../utils/localized'
import { pathWithLang } from '../../routing/langLink'
import { msg } from '../../i18n/translations'
import { useAuth } from '../../context/AuthContext'
import { useCart } from '../../context/CartContext'
import { useFavorites } from '../../context/FavoritesContext'
import { CartApiError } from '../../api/cartApi'
import { FavoritesApiError } from '../../api/favoritesApi'

type Props = {
  product: HomeProduct
  lang: Lang
}

export function ProductCard({ product, lang }: Props) {
  const navigate = useNavigate()
  const { pathname } = useLocation()
  const { token } = useAuth()
  const { addToCart } = useCart()
  const { isFavorite, toggleFavorite } = useFavorites()
  const tc = msg(lang).cart
  const tw = msg(lang).wishlist
  const heartOn = isFavorite(product.id, product.wishlisted)
  const title = localized(product.titleAr, product.titleEn, lang)
  const brand = localized(product.categoryTitleAr, product.categoryTitleEn, lang)
  const currency = localized(product.currencyAr, product.currencyEn, lang)
  const installment = localized(product.installmentSummaryAr, product.installmentSummaryEn, lang)
  const discount = localized(product.discountPercentAr, product.discountPercentEn, lang)
  const specialBadge =
    product.specialBadgeAr && product.specialBadgeEn
      ? localized(product.specialBadgeAr, product.specialBadgeEn, lang)
      : null

  const to = pathWithLang(product.productHref, lang)
  const a11y = msg(lang).a11y
  const locale = msg(lang).common.numberLocale
  const hasDiscount = product.originalPrice > product.currentPrice

  const handleToggleWishlist = async (e: React.MouseEvent) => {
    e.preventDefault()
    e.stopPropagation()
    if (!token) {
      toast.message(tw.loginToSave)
      navigate(pathWithLang('/login', lang), { state: { from: pathname } })
      return
    }
    const was = heartOn
    try {
      await toggleFavorite(product.id, product.wishlisted)
      toast.success(was ? tw.removed : tw.added)
    } catch (err) {
      const m = err instanceof FavoritesApiError ? err.message : tw.error
      toast.error(m)
    }
  }

  const handleAddToCart = async (e: React.MouseEvent) => {
    e.preventDefault()
    e.stopPropagation()
    if (!token) {
      toast.message(tc.loginToAdd)
      navigate(pathWithLang('/login', lang), { state: { from: pathname } })
      return
    }
    try {
      await addToCart(product.id, 1)
      toast.success(tc.added)
    } catch (err) {
      const m = err instanceof CartApiError ? err.message : tc.error
      toast.error(m)
    }
  }

  return (
    <article className="dk-card">
      <div className="dk-card__media">
        <Link to={to} className="dk-card__media-link" aria-label={title}>
          <img src={product.imageUrl} alt={title} loading="lazy" />
        </Link>

        <button
          type="button"
          className={`dk-card__wish ${heartOn ? 'is-on' : ''}`}
          aria-pressed={heartOn}
          aria-label={a11y.wishlist}
          onClick={handleToggleWishlist}
        >
          <FontAwesomeIcon icon={faHeart} />
        </button>

        {hasDiscount && discount ? <span className="dk-card__off">{discount}</span> : null}
        {specialBadge ? <span className="dk-card__flag">{specialBadge}</span> : null}
      </div>

      <div className="dk-card__body">
        <Link to={to} className="dk-card__title">
          {title}
        </Link>

        <div className="dk-card__meta">
          <span className="dk-card__rating">
            <FontAwesomeIcon icon={faStar} />
            {product.rating.toFixed(1)}
            {product.reviewCount ? (
              <span className="dk-card__reviews">
                ({product.reviewCount.toLocaleString(locale)})
              </span>
            ) : null}
          </span>
          <span className="dk-card__sep" aria-hidden />
          <span className="dk-card__brand">{brand}</span>
        </div>

        {installment ? <p className="dk-card__install">{installment}</p> : null}

        <div className="dk-card__foot">
          <div className="dk-card__price">
            <span className="dk-card__now">
              {product.currentPrice.toLocaleString(locale)} <small>{currency}</small>
            </span>
            {hasDiscount ? (
              <span className="dk-card__was">{product.originalPrice.toLocaleString(locale)}</span>
            ) : null}
          </div>

          <button
            type="button"
            className="dk-card__cart"
            aria-label={`${tc.addToCart} — ${title}`}
            title={tc.addToCart}
            onClick={handleAddToCart}
          >
            <FontAwesomeIcon icon={faCartPlus} />
          </button>
        </div>
      </div>
    </article>
  )
}
