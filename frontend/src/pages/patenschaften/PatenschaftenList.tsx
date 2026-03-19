import { useState } from 'react'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { z } from 'zod'
import { Plus, Heart, Pause, Play, X } from 'lucide-react'
import { patenschaftApi, spenderApi, kindApi } from '@/api'
import { Button, Input, Card, CardHeader, CardTitle, CardContent } from '@/components/common'
import { formatCurrency, formatDate } from '@/utils'
import type { Patenschaft, PatenschaftRequest } from '@/types'

const patenschaftSchema = z.object({
  spenderId: z.number({ required_error: 'Spender ist erforderlich' }),
  kindId: z.number({ required_error: 'Kind ist erforderlich' }),
  monatlichBetrag: z.number().positive('Betrag muss positiv sein'),
  startDatum: z.string().optional(),
  zahlungsrhythmus: z.string().optional(),
  bemerkungen: z.string().optional(),
})

type PatenschaftForm = z.infer<typeof patenschaftSchema>

export function PatenschaftenList() {
  const [page, setPage] = useState(0)
  const [statusFilter, setStatusFilter] = useState<string>('')
  const [showForm, setShowForm] = useState(false)
  const queryClient = useQueryClient()

  const { data, isLoading } = useQuery({
    queryKey: ['patenschaften', page, statusFilter],
    queryFn: () => patenschaftApi.getAll(page, 20, statusFilter || undefined),
  })

  const { data: spenderData } = useQuery({
    queryKey: ['spenderAll'],
    queryFn: () => spenderApi.getAll(0, 1000),
  })

  const { data: kinderOhnePatenschaft } = useQuery({
    queryKey: ['kinderOhnePatenschaft'],
    queryFn: kindApi.getOhnePatenschaft,
  })

  const createMutation = useMutation({
    mutationFn: patenschaftApi.create,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['patenschaften'] })
      queryClient.invalidateQueries({ queryKey: ['kinderOhnePatenschaft'] })
      setShowForm(false)
      reset()
    },
  })

  const beendenMutation = useMutation({
    mutationFn: patenschaftApi.beenden,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['patenschaften'] })
    },
  })

  const {
    register,
    handleSubmit,
    reset,
    formState: { errors },
  } = useForm<PatenschaftForm>({
    resolver: zodResolver(patenschaftSchema),
    defaultValues: {
      zahlungsrhythmus: 'MONATLICH',
      monatlichBetrag: 30,
    },
  })

  const onSubmit = (formData: PatenschaftForm) => {
    const data: PatenschaftRequest = {
      ...formData,
    }
    createMutation.mutate(data)
  }

  const handleBeenden = (id: number) => {
    if (confirm('Patenschaft wirklich beenden?')) {
      beendenMutation.mutate(id)
    }
  }

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-3xl font-bold">Patenschaften</h1>
          <p className="text-muted-foreground">Verwalten Sie Kinderpatenschaften</p>
        </div>
        <Button onClick={() => { setShowForm(true); reset(); }}>
          <Plus className="mr-2 h-4 w-4" />
          Neue Patenschaft
        </Button>
      </div>

      {/* Filter */}
      <Card>
        <CardContent className="pt-6">
          <div className="flex gap-4">
            <select
              value={statusFilter}
              onChange={(e) => setStatusFilter(e.target.value)}
              className="h-10 rounded-md border px-3"
            >
              <option value="">Alle Status</option>
              <option value="AKTIV">Aktiv</option>
              <option value="PAUSIERT">Pausiert</option>
              <option value="BEENDET">Beendet</option>
            </select>
          </div>
        </CardContent>
      </Card>

      {/* Form */}
      {showForm && (
        <Card>
          <CardHeader>
            <CardTitle>Neue Patenschaft anlegen</CardTitle>
          </CardHeader>
          <CardContent>
            <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
              <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                <div>
                  <label className="text-sm font-medium">Spender (Pate) *</label>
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
                  <label className="text-sm font-medium">Kind *</label>
                  <select
                    {...register('kindId', { valueAsNumber: true })}
                    className="w-full mt-1 h-10 rounded-md border px-3"
                  >
                    <option value="">Bitte wählen...</option>
                    {kinderOhnePatenschaft?.map((k) => (
                      <option key={k.id} value={k.id}>
                        {k.vorname} {k.nachname} ({k.alter ? `${k.alter} Jahre` : 'Alter unbekannt'})
                      </option>
                    ))}
                  </select>
                  {errors.kindId && <p className="text-sm text-red-600">{errors.kindId.message}</p>}
                  {kinderOhnePatenschaft?.length === 0 && (
                    <p className="text-sm text-yellow-600 mt-1">Alle Kinder haben bereits eine Patenschaft</p>
                  )}
                </div>
              </div>

              <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
                <div>
                  <label className="text-sm font-medium">Monatlicher Betrag (EUR) *</label>
                  <Input
                    type="number"
                    step="0.01"
                    {...register('monatlichBetrag', { valueAsNumber: true })}
                    className="mt-1"
                  />
                  {errors.monatlichBetrag && <p className="text-sm text-red-600">{errors.monatlichBetrag.message}</p>}
                </div>
                <div>
                  <label className="text-sm font-medium">Startdatum</label>
                  <Input type="date" {...register('startDatum')} className="mt-1" />
                </div>
                <div>
                  <label className="text-sm font-medium">Zahlungsrhythmus</label>
                  <select {...register('zahlungsrhythmus')} className="w-full mt-1 h-10 rounded-md border px-3">
                    <option value="MONATLICH">Monatlich</option>
                    <option value="QUARTALSWEISE">Quartalsweise</option>
                    <option value="HALBJAEHRLICH">Halbjährlich</option>
                    <option value="JAEHRLICH">Jährlich</option>
                  </select>
                </div>
              </div>

              <div>
                <label className="text-sm font-medium">Bemerkungen</label>
                <textarea
                  {...register('bemerkungen')}
                  className="w-full mt-1 rounded-md border px-3 py-2 min-h-[80px]"
                />
              </div>

              <div className="flex gap-2">
                <Button type="submit" disabled={createMutation.isPending}>
                  Patenschaft anlegen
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
                    <th className="px-4 py-3 text-left text-sm font-medium">Kind</th>
                    <th className="px-4 py-3 text-left text-sm font-medium">Pate</th>
                    <th className="px-4 py-3 text-right text-sm font-medium">Betrag/Monat</th>
                    <th className="px-4 py-3 text-left text-sm font-medium">Rhythmus</th>
                    <th className="px-4 py-3 text-left text-sm font-medium">Start</th>
                    <th className="px-4 py-3 text-center text-sm font-medium">Status</th>
                    <th className="px-4 py-3 text-right text-sm font-medium">Aktionen</th>
                  </tr>
                </thead>
                <tbody className="divide-y">
                  {data?.content.map((p) => (
                    <tr key={p.id} className="hover:bg-gray-50">
                      <td className="px-4 py-3">
                        <div className="flex items-center gap-2">
                          <Heart className="h-4 w-4 text-red-500" />
                          <span className="font-medium">{p.kindName}</span>
                        </div>
                      </td>
                      <td className="px-4 py-3">{p.spenderName}</td>
                      <td className="px-4 py-3 text-right font-semibold">
                        {formatCurrency(p.monatlichBetrag)}
                      </td>
                      <td className="px-4 py-3 text-sm">{p.zahlungsrhythmus}</td>
                      <td className="px-4 py-3 text-sm">{formatDate(p.startDatum)}</td>
                      <td className="px-4 py-3 text-center">
                        <span className={`inline-flex items-center px-2 py-1 rounded-full text-xs ${
                          p.status === 'AKTIV' ? 'bg-green-100 text-green-700' :
                          p.status === 'PAUSIERT' ? 'bg-yellow-100 text-yellow-700' :
                          'bg-gray-100 text-gray-700'
                        }`}>
                          {p.status}
                        </span>
                      </td>
                      <td className="px-4 py-3 text-right">
                        {p.status === 'AKTIV' && (
                          <Button
                            size="sm"
                            variant="ghost"
                            onClick={() => handleBeenden(p.id)}
                            className="text-red-500"
                          >
                            <X className="h-4 w-4 mr-1" />
                            Beenden
                          </Button>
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
