import { useState } from 'react'
import { useQuery } from '@tanstack/react-query'
import { berichtApi } from '@/api'
import { Button, Input, Card, CardHeader, CardTitle, CardContent } from '@/components/common'
import { formatCurrency } from '@/utils'
import { CheckCircle, AlertCircle } from 'lucide-react'

export function Bilanz() {
  const [stichtag, setStichtag] = useState(new Date().toISOString().split('T')[0])
  const [loadBilanz, setLoadBilanz] = useState(false)

  const { data: bilanz, isLoading } = useQuery({
    queryKey: ['bilanz', stichtag],
    queryFn: () => berichtApi.getBilanz(stichtag),
    enabled: loadBilanz,
  })

  const renderPositionen = (positionen: typeof bilanz.aktiva, level = 0) => {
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
          <span className="font-mono">{formatCurrency(pos.saldo)}</span>
        </div>
        {pos.unterPositionen && renderPositionen(pos.unterPositionen, level + 1)}
      </div>
    ))
  }

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-3xl font-bold">Bilanz</h1>
        <p className="text-muted-foreground">Vermögensübersicht zum Stichtag</p>
      </div>

      <Card>
        <CardContent className="pt-6">
          <div className="flex gap-4 items-end">
            <div>
              <label className="text-sm font-medium">Stichtag</label>
              <Input
                type="date"
                value={stichtag}
                onChange={(e) => setStichtag(e.target.value)}
                className="mt-1"
              />
            </div>
            <Button onClick={() => setLoadBilanz(true)}>
              Bilanz erstellen
            </Button>
          </div>
        </CardContent>
      </Card>

      {isLoading && <div className="text-center py-8">Bilanz wird erstellt...</div>}

      {bilanz && (
        <>
          {/* Status */}
          <Card>
            <CardContent className="pt-6">
              <div className="flex items-center justify-between">
                <div className="flex items-center gap-2">
                  {bilanz.ausgeglichen ? (
                    <CheckCircle className="h-5 w-5 text-green-500" />
                  ) : (
                    <AlertCircle className="h-5 w-5 text-red-500" />
                  )}
                  <span className={bilanz.ausgeglichen ? 'text-green-700' : 'text-red-700'}>
                    {bilanz.ausgeglichen ? 'Bilanz ist ausgeglichen' : 'Bilanz ist nicht ausgeglichen'}
                  </span>
                </div>
                {!bilanz.ausgeglichen && (
                  <span className="text-red-600 font-medium">
                    Differenz: {formatCurrency(bilanz.differenz)}
                  </span>
                )}
              </div>
            </CardContent>
          </Card>

          <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
            {/* Aktiva */}
            <Card>
              <CardHeader className="bg-blue-50">
                <CardTitle className="text-blue-700">Aktiva (Vermögen)</CardTitle>
              </CardHeader>
              <CardContent className="divide-y">
                {bilanz.aktiva.length === 0 ? (
                  <p className="py-4 text-gray-500">Keine Positionen</p>
                ) : (
                  renderPositionen(bilanz.aktiva)
                )}
                <div className="flex justify-between py-3 font-bold text-lg border-t-2">
                  <span>Summe Aktiva</span>
                  <span className="font-mono">{formatCurrency(bilanz.summeAktiva)}</span>
                </div>
              </CardContent>
            </Card>

            {/* Passiva */}
            <Card>
              <CardHeader className="bg-purple-50">
                <CardTitle className="text-purple-700">Passiva (Kapital & Schulden)</CardTitle>
              </CardHeader>
              <CardContent className="divide-y">
                {bilanz.passiva.length === 0 ? (
                  <p className="py-4 text-gray-500">Keine Positionen</p>
                ) : (
                  renderPositionen(bilanz.passiva)
                )}
                <div className="flex justify-between py-3 font-bold text-lg border-t-2">
                  <span>Summe Passiva</span>
                  <span className="font-mono">{formatCurrency(bilanz.summePassiva)}</span>
                </div>
              </CardContent>
            </Card>
          </div>
        </>
      )}
    </div>
  )
}
