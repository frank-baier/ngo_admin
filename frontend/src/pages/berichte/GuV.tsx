import { useState } from 'react'
import { useQuery } from '@tanstack/react-query'
import { berichtApi } from '@/api'
import { Button, Input, Card, CardHeader, CardTitle, CardContent } from '@/components/common'
import { formatCurrency } from '@/utils'
import { TrendingUp, TrendingDown } from 'lucide-react'

export function GuV() {
  const currentYear = new Date().getFullYear()
  const [von, setVon] = useState(`${currentYear}-01-01`)
  const [bis, setBis] = useState(`${currentYear}-12-31`)
  const [loadGuv, setLoadGuv] = useState(false)

  const { data: guv, isLoading } = useQuery({
    queryKey: ['guv', von, bis],
    queryFn: () => berichtApi.getGuv(von, bis),
    enabled: loadGuv,
  })

  const renderPositionen = (positionen: typeof guv.ertraege, level = 0) => {
    return positionen.map((pos) => (
      <div key={pos.kontoNummer}>
        <div
          className={`flex justify-between py-2 ${
            level === 0 ? 'font-medium' : 'text-sm text-gray-600'
          }`}
          style={{ paddingLeft: `${level * 16}px` }}
        >
          <span>
            <span className="text-gray-400 font-mono mr-2">{pos.kontoNummer}</span>
            {pos.kontoName}
          </span>
          <span className="font-mono">{formatCurrency(pos.betrag)}</span>
        </div>
        {pos.unterPositionen && renderPositionen(pos.unterPositionen, level + 1)}
      </div>
    ))
  }

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-3xl font-bold">Gewinn- und Verlustrechnung</h1>
        <p className="text-muted-foreground">Erträge und Aufwendungen im Zeitraum</p>
      </div>

      <Card>
        <CardContent className="pt-6">
          <div className="flex gap-4 items-end flex-wrap">
            <div>
              <label className="text-sm font-medium">Von</label>
              <Input
                type="date"
                value={von}
                onChange={(e) => setVon(e.target.value)}
                className="mt-1"
              />
            </div>
            <div>
              <label className="text-sm font-medium">Bis</label>
              <Input
                type="date"
                value={bis}
                onChange={(e) => setBis(e.target.value)}
                className="mt-1"
              />
            </div>
            <Button onClick={() => setLoadGuv(true)}>
              GuV erstellen
            </Button>
          </div>
        </CardContent>
      </Card>

      {isLoading && <div className="text-center py-8">GuV wird erstellt...</div>}

      {guv && (
        <>
          {/* Ergebnis */}
          <Card className={guv.gewinn ? 'border-green-200 bg-green-50' : 'border-red-200 bg-red-50'}>
            <CardContent className="pt-6">
              <div className="flex items-center justify-between">
                <div className="flex items-center gap-3">
                  {guv.gewinn ? (
                    <TrendingUp className="h-8 w-8 text-green-500" />
                  ) : (
                    <TrendingDown className="h-8 w-8 text-red-500" />
                  )}
                  <div>
                    <p className="text-sm text-gray-600">Jahresergebnis</p>
                    <p className={`text-2xl font-bold ${guv.gewinn ? 'text-green-700' : 'text-red-700'}`}>
                      {formatCurrency(guv.jahresergebnis)}
                    </p>
                  </div>
                </div>
                <span className={`px-3 py-1 rounded-full text-sm font-medium ${
                  guv.gewinn ? 'bg-green-100 text-green-700' : 'bg-red-100 text-red-700'
                }`}>
                  {guv.gewinn ? 'Überschuss' : 'Fehlbetrag'}
                </span>
              </div>
            </CardContent>
          </Card>

          <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
            {/* Erträge */}
            <Card>
              <CardHeader className="bg-green-50">
                <CardTitle className="text-green-700 flex items-center gap-2">
                  <TrendingUp className="h-5 w-5" />
                  Erträge (Einnahmen)
                </CardTitle>
              </CardHeader>
              <CardContent className="divide-y">
                {guv.ertraege.length === 0 ? (
                  <p className="py-4 text-gray-500">Keine Erträge</p>
                ) : (
                  renderPositionen(guv.ertraege)
                )}
                <div className="flex justify-between py-3 font-bold text-lg border-t-2 text-green-700">
                  <span>Summe Erträge</span>
                  <span className="font-mono">{formatCurrency(guv.summeErtraege)}</span>
                </div>
              </CardContent>
            </Card>

            {/* Aufwendungen */}
            <Card>
              <CardHeader className="bg-red-50">
                <CardTitle className="text-red-700 flex items-center gap-2">
                  <TrendingDown className="h-5 w-5" />
                  Aufwendungen (Ausgaben)
                </CardTitle>
              </CardHeader>
              <CardContent className="divide-y">
                {guv.aufwendungen.length === 0 ? (
                  <p className="py-4 text-gray-500">Keine Aufwendungen</p>
                ) : (
                  renderPositionen(guv.aufwendungen)
                )}
                <div className="flex justify-between py-3 font-bold text-lg border-t-2 text-red-700">
                  <span>Summe Aufwendungen</span>
                  <span className="font-mono">{formatCurrency(guv.summeAufwendungen)}</span>
                </div>
              </CardContent>
            </Card>
          </div>
        </>
      )}
    </div>
  )
}
