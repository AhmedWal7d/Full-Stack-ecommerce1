import { useEffect, useState } from 'react'
import { BrowserRouter, Routes, Route, Outlet, useLocation } from 'react-router-dom'
import { ScrollToTop } from './components/ScrollToTop'
import { Toaster } from 'sonner'
import { LangProvider, useLang } from './context/LangContext'
import { AuthProvider } from './context/AuthContext'
import { CartProvider } from './context/CartContext'
import { FavoritesProvider } from './context/FavoritesContext'
import { RequireAuth } from './auth/RequireAuth'
import { StoreHeader } from './components/layout/StoreHeader'
import { LoadingScreen } from './components/LoadingScreen'
import { SiteFooter } from './components/layout/SiteFooter'
import { HomeFloatButtons } from './components/layout/HomeFloatButtons'
import { HomePage } from './pages/HomePage'
import { LoginPage } from './pages/LoginPage'
import { RegisterPage } from './pages/RegisterPage'
import { ForgotPasswordPage } from './pages/ForgotPasswordPage'
import { ResetPasswordPage } from './pages/ResetPasswordPage'
import { AccountPage } from './pages/AccountPage'
import { CategoryPage } from './pages/CategoryPage'
import { CartPage } from './pages/CartPage'
import { CheckoutResultPage } from './pages/CheckoutResultPage'
import { PaymobSandboxPage } from './pages/PaymobSandboxPage'
import { WishlistPage } from './pages/WishlistPage'
import { AboutPage } from './pages/AboutPage'
import { ContactPage } from './pages/ContactPage'
import { SearchPage } from './pages/SearchPage'
import { ProductDetailPage } from './pages/ProductDetailPage'
import { RequireAdmin } from './auth/RequireAdmin'
import { AdminShell } from './admin/AdminShell'
import { AdminLoginPage } from './pages/admin/AdminLoginPage'
import { AdminDashboardPage } from './pages/admin/AdminDashboardPage'
import { AdminMidBannersPage } from './pages/admin/AdminMidBannersPage'
import { AdminMainSlidesPage } from './pages/admin/AdminMainSlidesPage'
import { AdminCategoryTilesPage } from './pages/admin/AdminCategoryTilesPage'
import { AdminCategoriesPage } from './pages/admin/AdminCategoriesPage'
import { AdminProductsPage } from './pages/admin/AdminProductsPage'
import { AdminSiteAboutPage } from './pages/admin/AdminSiteAboutPage'
import { AdminContactMessagesPage } from './pages/admin/AdminContactMessagesPage'
import './App.css'

function AppToaster() {
  const { lang } = useLang()
  return (
    <Toaster
      richColors
      position={lang === 'ar' ? 'top-left' : 'top-right'}
      dir={lang === 'ar' ? 'rtl' : 'ltr'}
      closeButton
    />
  )
}

function Layout() {
  const { lang } = useLang()
  const { pathname } = useLocation()
  const isHome = pathname === '/'

  return (
    <>
      <StoreHeader />
      <div className="min-vh-100 d-flex flex-column">
        <main className="flex-grow-1 bg-light overflow-x-visible">
          <Outlet />
        </main>
        <SiteFooter lang={lang} />
        {isHome ? <HomeFloatButtons lang={lang} /> : null}
      </div>
    </>
  )
}

function App() {
  const [booting, setBooting] = useState(true)

  useEffect(() => {
    const id = window.setTimeout(() => setBooting(false), 850)
    return () => window.clearTimeout(id)
  }, [])

  return (
    <BrowserRouter>
      <LoadingScreen visible={booting} />
      <ScrollToTop />
      <LangProvider>
        <AuthProvider>
          <CartProvider>
            <FavoritesProvider>
              <AppToaster />
              <Routes>
                <Route path="admin/login" element={<AdminLoginPage />} />
                <Route
                  path="admin"
                  element={
                    <RequireAdmin>
                      <AdminShell />
                    </RequireAdmin>
                  }
                >
                  <Route index element={<AdminDashboardPage />} />
                  <Route path="main-slides" element={<AdminMainSlidesPage />} />
                  <Route path="category-tiles" element={<AdminCategoryTilesPage />} />
                  <Route path="mid-banners" element={<AdminMidBannersPage />} />
                  <Route path="categories" element={<AdminCategoriesPage />} />
                  <Route path="products" element={<AdminProductsPage />} />
                  <Route path="site-about" element={<AdminSiteAboutPage />} />
                  <Route path="contact-messages" element={<AdminContactMessagesPage />} />
                </Route>
                <Route element={<Layout />}>
                  <Route index element={<HomePage />} />
                  <Route path="login" element={<LoginPage />} />
                  <Route path="register" element={<RegisterPage />} />
                  <Route path="forgot-password" element={<ForgotPasswordPage />} />
                  <Route path="reset-password" element={<ResetPasswordPage />} />
                  <Route
                    path="account"
                    element={
                      <RequireAuth>
                        <AccountPage />
                      </RequireAuth>
                    }
                  />
                  <Route
                    path="wishlist"
                    element={
                      <RequireAuth>
                        <WishlistPage />
                      </RequireAuth>
                    }
                  />
                  <Route
                    path="cart"
                    element={
                      <RequireAuth>
                        <CartPage />
                      </RequireAuth>
                    }
                  />
                  <Route
                    path="checkout/result"
                    element={
                      <RequireAuth>
                        <CheckoutResultPage />
                      </RequireAuth>
                    }
                  />
                  <Route
                    path="checkout/paymob-sandbox"
                    element={
                      <RequireAuth>
                        <PaymobSandboxPage />
                      </RequireAuth>
                    }
                  />
                  <Route path="search" element={<SearchPage />} />
                  <Route path="products/:slug" element={<ProductDetailPage />} />
                  <Route path="c/:slug" element={<CategoryPage />} />
                  <Route path="about" element={<AboutPage />} />
                  <Route path="contact" element={<ContactPage />} />
                </Route>
              </Routes>
            </FavoritesProvider>
          </CartProvider>
        </AuthProvider>
      </LangProvider>
    </BrowserRouter>
  )
}

export default App
