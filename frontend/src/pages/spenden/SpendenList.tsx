import { useState } from 'react'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { z } from 'zod'
import { Plus, Search } from 'lucide-react'
import { spendeApi, spenderApi, projektApi } from '@/api'
import { Button, Input, Card, CardHeader, CardTitle, CardContent } from '@/components/common'
import { formatCurrency, formatDate } from '@/utils'
import type { SpendeRequest } from '@/types'

const spendeSchema = z.object({
  spenderId: z.number({ required_error: 'Spender ist erforderlich' }),
  betrag: z.number().positive('Betrag muss positiv sein'),
  datum: z.string().optional(),
  zahlungsart: z.string().min(1, 'Zahlungsart ist erforderlich'),
  verwendungszweck: z.string().optional(),
  referenznummer: z.string().optional(),
  projektId: z.number().optional(),
})

type SpendeForm = z.infer<typeof spendeSchema>

export function SpendenList() {
  const [page, setPage] = useState(0)
  const [showForm, setShowForm] = useState(false)
  const queryClient = useQueryClient()

  const { data, isLoading } = useQuery({
    queryKey: ['spenden', page],
    queryFn: () => spendeApi.getAll(page, 20),
  })

  const { data: spenderData } = useQuery({
    queryKey: ['spenderAll'],
    queryFn: () => spenderApi.getAll(0, 1000),
  })

  const { data: projekte } = useQuery({
    queryKey: ['projekteAktiv'],
    queryFn: () => projektApi.getAktive(),
  })

  const createMutation = useMutation({
    mutationFn: spendeApi.create,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['spenden'] })
      setShowForm(false)
      reset()
    },
  })

  const {
    register,
    handleSubmit,
    reset,
    formState: { errors },
  } = useForm<SpendeForm>({
    resolver: zodResolver(spendeSchema),
    defaultValues: {
      zahlungsart: 'UEBERWEISUNG',
    },
  })

  const onSubmit = (formData: SpendeForm) => {
    const data: SpendeRequest = {
      ...formData,
      projektId: formData.projektId || undefined,
    }
    createMutation.mutate(data)
  }

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-3xl font-bold">Spenden</h1>
          <p className="text-muted-foreground">Erfassen und verwalten Sie Spenden</p>
        </div>
        <Button onClick={() => { setShowForm(true); reset(); }}>
          <Plus className="mr-2 h-4 w-4" />
          Neue Spende
        </Button>
      </div>

      {/* Form */}
      {showForm && (
        <Card>
          <CardHeader>
            <CardTitle>Neue Spende erfassen</CardTitle>
          </CardHeader>
          <CardContent>
            <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
              <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                <div>
                  <label className="text-sm font-medium">Spender *</label>
                  <select
                    {...register('spenderId', { valueAsNumber: true })}
                    className="w-full mt-1 h-10 rounded-md border px-3"
                  >
                    <option value="">Bitte wählen...</option>
                    {spenderData?.content.map((s) => (
                      <option key={s.id} value={s.id}>
                        {s.vorname} {s.nachname}
                      </option>
                    ))}
                  </select>
                  {errors.spenderId && <p className="text-sm text-red-600">{errors.spenderId.message}</p>}
                </div>
                <div>
                  <label className="text-sm font-medium">Betrag (EUR) *</label>
                  <Input
                    type="number"
                    step="0.01"
                    {...register('betrag', { valueAsNumber: true })}
                    className="mt-1"
                  />
                  {errors.betrag && <p className="text-sm text-red-600">{errors.betrag.message}</p>}
                </div>
              </div>

              <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
                <div>
                  <label className="text-sm font-medium">Datum</label>
                  <Input type="date" {...register('datum')} className="mt-1" />
                </div>
                <div>
                  <label className="text-sm font-medium">Zahlungsart *</label>
                  <select {...register('zahlungsart')} className="w-full mt-1 h-10 rounded-md border px-3">
                    <option value="UEBERWEISUNG">Überweisung</option>
                    <option value="LASTSCHRIFT">Lastschrift</option>
                    <option value="BAR">Bar</option>
                    <option value="PAYPAL">PayPal</option>
                    <option value="KREDITKARTE">Kreditkarte</option>
                    <option value="SONSTIGE">Sonstige</option>
                  </select>
                </div>
                <div>
                  <label className="text-sm font-medium">Projekt (optional)</label>
                  <select
                    {...register('projektId', { valueAsNumber: true })}
                    className="w-full mt-1 h-10 rounded-md border px-3"
                  >
                    <option value="">Kein Projekt</option>
                    {projekte?.map((p) => (
                      <option key={p.id} value={p.id}>
                        {p.name}
                      </option>
                    ))}
                  </select>
                </div>
              </div>

              <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                <div>
                  <label className="text-sm font-medium">Verwendungszweck</label>
                  <Input {...register('verwendungszweck')} className="mt-1" />
                </div>
                <div>
                  <label className="text-sm font-medium">Referenznummer</label>
                  <Input {...register('referenznummer')} className="mt-1" />
                </div>
              </div>

              <div className="flex gap-2">
                <Button type="submit" disabled={createMutation.isPending}>
                  Spende erfassen
                </Button>
                <Button type="button" variant="outline" onClick={() => setShowForm(false)}>
                  Abbrechen
                </Button>
              </div>
            </form>
          </CardContent>
        </Card>
      )}

      {/* Table */}
      <Card>
        <CardContent className="p-0">
          {isLoading ? (
            <div className="p-8 text-center">Laden...</div>
          ) : (
            <div className="overflow-x-auto">
              <table className="w-full">
                <thead className="bg-gray-50 border-b">
                  <tr>
                    <th className="px-4 py-3 text-left text-sm font-medium">Datum</th>
                    <th className="px-4 py-3 text-left text-sm font-medium">Spender</th>
                    <th className="px-4 py-3 text-right text-sm font-medium">Betrag</th>
                    <th className="px-4 py-3 text-left text-sm font-medium">Zahlungsart</th>
                    <th className="px-4 py-3 text-left text-sm font-medium">Projekt</th>
                    <th className="px-4 py-3 text-left text-sm font-medium">Verwendungszweck</th>
                    <th className="px-4 py-3 text-center text-sm font-medium">Gebucht</th>
                  </tr>
                </thead>
                <tbody className="divide-y">
                  {data?.content.map((spende) => (
                    <tr key={spende.id} className="hover:bg-gray-50">
                      <td className="px-4 py-3 text-sm">{formatDate(spende.datum)}</td>
                      <td className="px-4 py-3 font-medium">{spende.spenderName}</td>
                      <td className="px-4 py-3 text-right font-semibold text-green-600">
                        {formatCurrency(spende.betrag)}
                      </td>
                      <td className="px-4 py-3 text-sm">{spende.zahlungsart}</td>
                      <td className="px-4 py-3 text-sm">{spende.projektName || '-'}</td>
                      <td className="px-4 py-3 text-sm text-gray-600 max-w-xs truncate">
                        {spende.verwendungszweck || '-'}
                      </td>
                      <td className="px-4 py-3 text-center">
                        {spende.buchungId ? (
                          <span className="inline-flex items-center px-2 py-1 rounded-full text-xs bg-green-100 text-green-700">
                            Ja
                          </span>
                        ) : (
                          <span className="inline-flex items-center px-2 py-1 rounded-full text-xs bg-yellow-100 text-yellow-700">
                            Nein
                          </span>
                        )}
                      </td>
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
