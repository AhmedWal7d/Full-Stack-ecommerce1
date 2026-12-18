import { useMemo } from 'react'
import {
  ArcElement,
  BarElement,
  CategoryScale,
  Chart as ChartJS,
  Legend,
  LinearScale,
  Title,
  Tooltip,
  type ChartOptions,
} from 'chart.js'
import { Bar, Doughnut } from 'react-chartjs-2'
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome'
import { faBox, faChartPie, faChartSimple, faEnvelope, faFolderOpen } from '@fortawesome/free-solid-svg-icons'
import type { Lang } from '../../types/home'

ChartJS.register(CategoryScale, LinearScale, BarElement, ArcElement, Title, Tooltip, Legend)

export type DashboardKpis = {
  products: number
  categories: number
  mainSlides: number
  categoryTiles: number
  midBanners: number
  contactMessages: number
  contactUnread: number
}

type Props = {
  lang: Lang
  kpis: DashboardKpis
  categoryBarLabels: string[]
  categoryBarCounts: number[]
  uncategorizedCount: number
  contentMixLabels: string[]
  contentMixCounts: number[]
  /** i18n */
  t: {
    kpiProducts: string
    kpiCategories: string
    kpiContactInbox: string
    kpiUnread: string
    chartProductsByCategory: string
    chartCategoriesHint: string
    chartSiteContentHint: string
    chartEmptyTitle: string
    chartEmptyBody: string
    chartSiteContent: string
    uncategorized: string
  }
}

const MIX_COLORS = ['#1e5a8a', '#3d7ab8', '#5a9fd4', '#22a094', '#c27803', '#b45309']

export function AdminDashboardCharts({
  lang,
  kpis,
  categoryBarLabels,
  categoryBarCounts,
  uncategorizedCount,
  contentMixLabels,
  contentMixCounts,
  t,
}: Props) {
  const rtl = lang === 'ar'

  const barData = useMemo(() => {
    const labels = [...categoryBarLabels]
    const data = [...categoryBarCounts]
    if (uncategorizedCount > 0) {
      labels.push(t.uncategorized)
      data.push(uncategorizedCount)
    }
    return {
      labels,
      datasets: [
        {
          label: t.kpiProducts,
          data,
          backgroundColor: labels.map((lab) =>
            lab === t.uncategorized ? 'rgba(180, 83, 9, 0.78)' : 'rgba(30, 90, 138, 0.88)',
          ),
          borderRadius: 6,
          maxBarThickness: 28,
        },
      ],
    }
  }, [categoryBarLabels, categoryBarCounts, uncategorizedCount, t])

  const doughnutData = useMemo(
    () => ({
      labels: contentMixLabels,
      datasets: [
        {
          data: contentMixCounts,
          backgroundColor: contentMixCounts.map((_, i) => MIX_COLORS[i % MIX_COLORS.length]),
          borderWidth: 2,
          borderColor: '#ffffff',
          hoverOffset: 6,
        },
      ],
    }),
    [contentMixLabels, contentMixCounts],
  )

  const barOptions: ChartOptions<'bar'> = useMemo(
    () => ({
      responsive: true,
      maintainAspectRatio: false,
      indexAxis: 'y',
      plugins: {
        legend: { display: false },
        title: {
          display: true,
          text: t.chartProductsByCategory,
          align: 'start',
          font: { size: 14, weight: 600 },
          color: '#1a2b3d',
          padding: { bottom: 12 },
        },
        tooltip: {
          rtl,
          callbacks: {
            label: (ctx) => ` ${ctx.parsed.x ?? ctx.parsed}`,
          },
        },
      },
      scales: {
        x: {
          beginAtZero: true,
          ticks: { precision: 0 },
          grid: { color: 'rgba(15, 31, 56, 0.06)' },
        },
        y: {
          grid: { display: false },
          ticks: {
            autoSkip: true,
            maxTicksLimit: 14,
          },
        },
      },
    }),
    [rtl, t.chartProductsByCategory],
  )

  const doughnutOptions: ChartOptions<'doughnut'> = useMemo(
    () => ({
      responsive: true,
      maintainAspectRatio: false,
      cutout: '58%',
      plugins: {
        legend: {
          position: 'bottom',
          rtl,
          labels: {
            padding: 14,
            usePointStyle: true,
            font: { size: 11 },
          },
        },
        title: {
          display: true,
          text: t.chartSiteContent,
          align: 'start',
          font: { size: 14, weight: 600 },
          color: '#1a2b3d',
          padding: { bottom: 8 },
        },
        tooltip: {
          rtl,
          callbacks: {
            label: (ctx) => {
              const total = (ctx.dataset.data as number[]).reduce((a, b) => a + b, 0)
              const v = Number(ctx.raw)
              const pct = total ? Math.round((v / total) * 100) : 0
              return ` ${v} (${pct}%)`
            },
          },
        },
      },
    }),
    [rtl, t.chartSiteContent],
  )

  const hasBarData = categoryBarCounts.length > 0 || uncategorizedCount > 0
  const hasDoughnutData = contentMixCounts.some((n) => n > 0)

  return (
    <div className="mb-4">
      <div className="admin-kpis">
        <article className="admin-kpi">
          <span className="admin-kpi__icon">
            <FontAwesomeIcon icon={faBox} />
          </span>
          <div>
            <p className="admin-kpi__label">{t.kpiProducts}</p>
            <p className="admin-kpi__value">{kpis.products.toLocaleString(rtl ? 'ar-EG' : 'en-US')}</p>
            <p className="admin-kpi__sub">
              {lang === 'ar'
                ? `${kpis.categories} تصنيف · ${kpis.categoryTiles} بطاقة تصنيف`
                : `${kpis.categories} categories · ${kpis.categoryTiles} tiles`}
            </p>
          </div>
        </article>
        <article className="admin-kpi">
          <span className="admin-kpi__icon admin-kpi__icon--amber">
            <FontAwesomeIcon icon={faFolderOpen} />
          </span>
          <div>
            <p className="admin-kpi__label">{t.kpiCategories}</p>
            <p className="admin-kpi__value">{kpis.categories.toLocaleString(rtl ? 'ar-EG' : 'en-US')}</p>
            <p className="admin-kpi__sub">
              {lang === 'ar' ? `${kpis.mainSlides} شريحة رئيسية` : `${kpis.mainSlides} hero slides`}
            </p>
          </div>
        </article>
        <article className="admin-kpi">
          <span className="admin-kpi__icon admin-kpi__icon--teal">
            <FontAwesomeIcon icon={faEnvelope} />
          </span>
          <div>
            <p className="admin-kpi__label">{t.kpiContactInbox}</p>
            <p className="admin-kpi__value">{kpis.contactMessages.toLocaleString(rtl ? 'ar-EG' : 'en-US')}</p>
            <p className="admin-kpi__sub">
              {lang === 'ar' ? `${kpis.midBanners} بانر وسط الصفحة` : `${kpis.midBanners} mid banners`}
            </p>
          </div>
        </article>
        <article className="admin-kpi">
          <span className={`admin-kpi__icon ${kpis.contactUnread > 0 ? 'admin-kpi__icon--red' : 'admin-kpi__icon--green'}`}>
            <FontAwesomeIcon icon={faEnvelope} />
          </span>
          <div>
            <p className="admin-kpi__label">{t.kpiUnread}</p>
            <p className="admin-kpi__value">{kpis.contactUnread.toLocaleString(rtl ? 'ar-EG' : 'en-US')}</p>
            <p className="admin-kpi__sub">
              {kpis.contactUnread > 0
                ? lang === 'ar'
                  ? 'محتاجة رد'
                  : 'needs a reply'
                : lang === 'ar'
                  ? 'كل الرسائل مقروءة'
                  : 'all caught up'}
            </p>
          </div>
        </article>
      </div>

      <div className="row g-3 align-items-stretch">
        <div className="col-lg-7">
          <div className="card border-0 shadow-sm admin-content-card rounded-3 h-100 admin-chart-card">
            <div className="card-body" dir={rtl ? 'rtl' : 'ltr'}>
              <div className="admin-chart-card__head">
                <h2 className="admin-chart-card__title">{t.chartProductsByCategory}</h2>
                <p className="admin-chart-card__hint">{t.chartCategoriesHint}</p>
              </div>
              <div style={{ height: Math.max(240, barData.labels.length * 36) }}>
                {hasBarData ? (
                  <Bar data={barData} options={barOptions} />
                ) : (
                  <div className="admin-chart-empty">
                    <FontAwesomeIcon icon={faChartSimple} />
                    <strong>{t.chartEmptyTitle}</strong>
                    <span>{t.chartEmptyBody}</span>
                  </div>
                )}
              </div>
            </div>
          </div>
        </div>
        <div className="col-lg-5">
          <div className="card border-0 shadow-sm admin-content-card rounded-3 h-100 admin-chart-card">
            <div className="card-body" dir={rtl ? 'rtl' : 'ltr'}>
              <div className="admin-chart-card__head">
                <h2 className="admin-chart-card__title">{t.chartSiteContent}</h2>
                <p className="admin-chart-card__hint">{t.chartSiteContentHint}</p>
              </div>
              <div style={{ height: 300 }}>
                {hasDoughnutData ? (
                  <Doughnut data={doughnutData} options={doughnutOptions} />
                ) : (
                  <div className="admin-chart-empty">
                    <FontAwesomeIcon icon={faChartPie} />
                    <strong>{t.chartEmptyTitle}</strong>
                    <span>{t.chartEmptyBody}</span>
                  </div>
                )}
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  )
}
