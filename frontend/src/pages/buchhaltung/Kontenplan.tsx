import { useQuery } from '@tanstack/react-query'
import { kontoApi } from '@/api'
import { Card, CardHeader, CardTitle, CardContent } from '@/components/common'

export function Kontenplan() {
  const { data: konten, isLoading } = useQuery({
    queryKey: ['konten'],
    queryFn: kontoApi.getAll,
  })

  const kontoTypen = [
    { typ: 'AKTIV', label: 'Aktivkonten (Vermögen)', color: 'bg-blue-100 text-blue-700' },
    { typ: 'PASSIV', label: 'Passivkonten (Schulden/Kapital)', color: 'bg-purple-100 text-purple-700' },
    { typ: 'ERTRAG', label: 'Ertragskonten (Einnahmen)', color: 'bg-green-100 text-green-700' },
    { typ: 'AUFWAND', label: 'Aufwandskonten (Ausgaben)', color: 'bg-red-100 text-red-700' },
  ]

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-3xl font-bold">Kontenplan</h1>
        <p className="text-muted-foreground">Übersicht aller Buchhaltungskonten</p>
      </div>

      {isLoading ? (
        <div className="text-center py-8">Laden...</div>
      ) : (
        <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
          {kontoTypen.map(({ typ, label, color }) => {
            const kontenOfTyp = konten?.filter(k => k.kontoTyp === typ) || []
            return (
              <Card key={typ}>
                <CardHeader>
                  <CardTitle className="flex items-center gap-2">
                    <span className={`px-2 py-1 rounded text-xs ${color}`}>{typ}</span>
                    {label}
                  </CardTitle>
                </CardHeader>
                <CardContent>
                  <div className="space-y-1">
                    {kontenOfTyp.length === 0 ? (
                      <p className="text-sm text-gray-500">Keine Konten</p>
                    ) : (
                      kontenOfTyp.map(konto => (
                        <div
                          key={konto.id}
                          className={`flex items-center justify-between p-2 rounded hover:bg-gray-50 ${
                            konto.oberkontoId ? 'ml-6 text-sm' : 'font-medium'
                          }`}
                        >
                          <div className="flex items-center gap-2">
                            <span className="text-gray-500 font-mono">{konto.kontoNummer}</span>
                            <span>{konto.name}</span>
                          </div>
                          {!konto.bebuchbar && (
                            <span className="text-xs text-gray-400">Sammelkonto</span>
                          )}
                        </div>
                      ))
                    )}
                  </div>
                </CardContent>
              </Card>
            )
          })}
        </div>
      )}
    </div>
  )
}
