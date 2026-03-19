import { useState } from 'react'
import { useQuery } from '@tanstack/react-query'
import { buchungApi } from '@/api'
import { Button, Card, CardContent } from '@/components/common'
import { formatCurrency, formatDate } from '@/utils'
import { FileText, Check, AlertCircle } from 'lucide-react'

export function Buchungen() {
  const [page, setPage] = useState(0)

  const { data, isLoading } = useQuery({
    queryKey: ['buchungen', page],
    queryFn: () => buchungApi.getAll(page, 20),
  })

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-3xl font-bold">Buchungen</h1>
          <p className="text-muted-foreground">Journal aller Buchungssätze</p>
        </div>
      </div>

      <Card>
        <CardContent className="p-0">
          {isLoading ? (
            <div className="p-8 text-center">Laden...</div>
          ) : (
            <div className="overflow-x-auto">
              <table className="w-full">
                <thead className="bg-gray-50 border-b">
                  <tr>
                    <th className="px-4 py-3 text-left text-sm font-medium">Beleg-Nr.</th>
                    <th className="px-4 py-3 text-left text-sm font-medium">Datum</th>
                    <th className="px-4 py-3 text-left text-sm font-medium">Beschreibung</th>
                    <th className="px-4 py-3 text-right text-sm font-medium">Soll</th>
                    <th className="px-4 py-3 text-right text-sm font-medium">Haben</th>
                    <th className="px-4 py-3 text-center text-sm font-medium">Status</th>
                    <th className="px-4 py-3 text-left text-sm font-medium">Erstellt von</th>
                  </tr>
                </thead>
                <tbody className="divide-y">
                  {data?.content.map((buchung) => (
                    <tr key={buchung.id} className="hover:bg-gray-50">
                      <td className="px-4 py-3">
                        <div className="flex items-center gap-2">
                          <FileText className="h-4 w-4 text-gray-400" />
                          <span className="font-mono text-sm">{buchung.belegNummer}</span>
                        </div>
                      </td>
                      <td className="px-4 py-3 text-sm">{formatDate(buchung.buchungsDatum)}</td>
                      <td className="px-4 py-3">
                        <p className="font-medium">{buchung.beschreibung}</p>
                        <div className="text-xs text-gray-500 mt-1">
                          {buchung.buchungszeilen.map((z, i) => (
                            <span key={z.id}>
                              {i > 0 && ' / '}
                              {z.kontoNummer} {z.kontoName}
                            </span>
                          ))}
                        </div>
                      </td>
                      <td className="px-4 py-3 text-right font-mono">
                        {formatCurrency(buchung.summeSoll)}
                      </td>
                      <td className="px-4 py-3 text-right font-mono">
                        {formatCurrency(buchung.summeHaben)}
                      </td>
                      <td className="px-4 py-3 text-center">
                        <div className="flex items-center justify-center gap-1">
                          {buchung.ausgeglichen ? (
                            <Check className="h-4 w-4 text-green-500" />
                          ) : (
                            <AlertCircle className="h-4 w-4 text-red-500" />
                          )}
                          <span className={`px-2 py-1 rounded-full text-xs ${
                            buchung.status === 'GEBUCHT' ? 'bg-green-100 text-green-700' :
                            buchung.status === 'STORNIERT' ? 'bg-red-100 text-red-700' :
                            'bg-yellow-100 text-yellow-700'
                          }`}>
                            {buchung.status}
                          </span>
                        </div>
                      </td>
                      <td className="px-4 py-3 text-sm text-gray-600">{buchung.erstelltVon}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}

          {/* Pagination */}
          {data && data.totalPages > 1 && (
            <div className="flex items-center justify-between px-4 py-3 border-t">
              <span className="text-sm text-gray-600">
                Seite {data.number + 1} von {data.totalPages} ({data.totalElements} Einträge)
              </span>
              <div className="flex gap-2">
                <Button variant="outline" size="sm" disabled={data.first} onClick={() => setPage(p => p - 1)}>
                  Zurück
                </Button>
                <Button variant="outline" size="sm" disabled={data.last} onClick={() => setPage(p => p + 1)}>
                  Weiter
                </Button>
              </div>
            </div>
          )}
        </CardContent>
      </Card>
    </div>
  )
}
