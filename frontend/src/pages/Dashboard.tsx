import { useQuery } from '@tanstack/react-query'
import { Users, Gift, Heart, Briefcase, TrendingUp, Calendar } from 'lucide-react'
import { Card, CardHeader, CardTitle, CardContent } from '@/components/common'
import { spendeApi, kindApi, patenschaftApi, projektApi } from '@/api'
import { formatCurrency } from '@/utils'

export function Dashboard() {
  const currentYear = new Date().getFullYear()

  const { data: spendenStats } = useQuery({
    queryKey: ['spendenStatistik', currentYear],
    queryFn: () => spendeApi.getJahresstatistik(currentYear),
  })

  const { data: kinderStats } = useQuery({
    queryKey: ['kinderStatistik'],
    queryFn: kindApi.getStatistik,
  })

  const { data: patenschaftenStats } = useQuery({
    queryKey: ['patenschaftenStatistik'],
    queryFn: patenschaftApi.getStatistik,
  })

  const { data: aktiveProjekte } = useQuery({
    queryKey: ['aktiveProjekte'],
    queryFn: projektApi.getAktive,
  })

  const stats = [
    {
      title: 'Spenden ' + currentYear,
      value: formatCurrency(spendenStats?.summe ?? 0),
      subtitle: `${spendenStats?.anzahl ?? 0} Spenden`,
      icon: Gift,
      color: 'bg-green-500',
    },
    {
      title: 'Aktive Kinder',
      value: kinderStats?.anzahlAktiv ?? 0,
      subtitle: 'in Betreuung',
      icon: Heart,
      color: 'bg-red-500',
    },
    {
      title: 'Aktive Patenschaften',
      value: patenschaftenStats?.anzahlAktiv ?? 0,
      subtitle: formatCurrency(patenschaftenStats?.summeMonatlich ?? 0) + '/Monat',
      icon: Users,
      color: 'bg-blue-500',
    },
    {
      title: 'Laufende Projekte',
      value: aktiveProjekte?.filter(p => p.status === 'LAUFEND').length ?? 0,
      subtitle: `${aktiveProjekte?.filter(p => p.status === 'GEPLANT').length ?? 0} geplant`,
      icon: Briefcase,
      color: 'bg-purple-500',
    },
  ]

  return (
    <div className="space-y-8">
      <div>
        <h1 className="text-3xl font-bold">Dashboard</h1>
        <p className="text-muted-foreground mt-1">
          Willkommen bei der Uganda Kinderhilfe Verwaltung
        </p>
      </div>

      {/* Stats Grid */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
        {stats.map((stat) => {
          const Icon = stat.icon
          return (
            <Card key={stat.title}>
              <CardContent className="pt-6">
                <div className="flex items-center gap-4">
                  <div className={`p-3 rounded-lg ${stat.color}`}>
                    <Icon className="h-6 w-6 text-white" />
                  </div>
                  <div>
                    <p className="text-sm text-muted-foreground">{stat.title}</p>
                    <p className="text-2xl font-bold">{stat.value}</p>
                    <p className="text-xs text-muted-foreground">{stat.subtitle}</p>
                  </div>
                </div>
              </CardContent>
            </Card>
          )
        })}
      </div>

      {/* Recent Activity & Projects */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        {/* Active Projects */}
        <Card>
          <CardHeader>
            <CardTitle className="flex items-center gap-2">
              <Briefcase className="h-5 w-5" />
              Aktive Projekte
            </CardTitle>
          </CardHeader>
          <CardContent>
            <div className="space-y-4">
              {aktiveProjekte?.slice(0, 5).map((projekt) => (
                <div key={projekt.id} className="flex items-center justify-between">
                  <div>
                    <p className="font-medium">{projekt.name}</p>
                    <p className="text-sm text-muted-foreground">{projekt.ort}</p>
                  </div>
                  <div className="text-right">
                    <p className="text-sm font-medium">
                      {projekt.fortschrittProzent.toFixed(0)}%
                    </p>
                    <div className="w-24 h-2 bg-gray-200 rounded-full overflow-hidden">
                      <div
                        className="h-full bg-primary rounded-full"
                        style={{ width: `${Math.min(projekt.fortschrittProzent, 100)}%` }}
                      />
                    </div>
                  </div>
                </div>
              ))}
              {(!aktiveProjekte || aktiveProjekte.length === 0) && (
                <p className="text-sm text-muted-foreground text-center py-4">
                  Keine aktiven Projekte
                </p>
              )}
            </div>
          </CardContent>
        </Card>

        {/* Quick Stats */}
        <Card>
          <CardHeader>
            <CardTitle className="flex items-center gap-2">
              <TrendingUp className="h-5 w-5" />
              Übersicht
            </CardTitle>
          </CardHeader>
          <CardContent>
            <div className="space-y-4">
              <div className="flex items-center justify-between p-3 bg-gray-50 rounded-lg">
                <div className="flex items-center gap-3">
                  <Calendar className="h-5 w-5 text-gray-500" />
                  <span>Monatliche Patenschaftseinnahmen</span>
                </div>
                <span className="font-semibold">
                  {formatCurrency(patenschaftenStats?.summeMonatlich ?? 0)}
                </span>
              </div>
              <div className="flex items-center justify-between p-3 bg-gray-50 rounded-lg">
                <div className="flex items-center gap-3">
                  <Heart className="h-5 w-5 text-gray-500" />
                  <span>Kinder ohne Patenschaft</span>
                </div>
                <span className="font-semibold">
                  {(kinderStats?.anzahlAktiv ?? 0) - (patenschaftenStats?.anzahlAktiv ?? 0)}
                </span>
              </div>
              <div className="flex items-center justify-between p-3 bg-gray-50 rounded-lg">
                <div className="flex items-center gap-3">
                  <Gift className="h-5 w-5 text-gray-500" />
                  <span>Durchschnittliche Spende</span>
                </div>
                <span className="font-semibold">
                  {spendenStats?.anzahl
                    ? formatCurrency(spendenStats.summe / spendenStats.anzahl)
                    : '-'}
                </span>
              </div>
            </div>
          </CardContent>
        </Card>
      </div>
    </div>
  )
}
