import { useState } from 'react'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { z } from 'zod'
import { Plus, Search, Edit, Trash2 } from 'lucide-react'
import { spenderApi } from '@/api'
import { Button, Input, Card, CardHeader, CardTitle, CardContent } from '@/components/common'
import { formatCurrency, formatDate } from '@/utils'
import type { Spender, SpenderRequest } from '@/types'

const spenderSchema = z.object({
  anrede: z.string().optional(),
  vorname: z.string().min(1, 'Vorname ist erforderlich'),
  nachname: z.string().min(1, 'Nachname ist erforderlich'),
  email: z.string().email('Ungültige E-Mail').optional().or(z.literal('')),
  telefon: z.string().optional(),
  strasse: z.string().optional(),
  hausnummer: z.string().optional(),
  plz: z.string().optional(),
  ort: z.string().optional(),
  land: z.string().optional(),
  bemerkungen: z.string().optional(),
})

type SpenderForm = z.infer<typeof spenderSchema>

export function SpenderList() {
  const [page, setPage] = useState(0)
  const [search, setSearch] = useState('')
  const [showForm, setShowForm] = useState(false)
  const [editingSpender, setEditingSpender] = useState<Spender | null>(null)
  const queryClient = useQueryClient()

  const { data, isLoading } = useQuery({
    queryKey: ['spender', page, search],
    queryFn: () => spenderApi.getAll(page, 20, search || undefined),
  })

  const createMutation = useMutation({
    mutationFn: spenderApi.create,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['spender'] })
      setShowForm(false)
      reset()
    },
  })

  const updateMutation = useMutation({
    mutationFn: ({ id, data }: { id: number; data: SpenderRequest }) =>
      spenderApi.update(id, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['spender'] })
      setShowForm(false)
      setEditingSpender(null)
      reset()
    },
  })

  const deleteMutation = useMutation({
    mutationFn: spenderApi.delete,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['spender'] })
    },
  })

  const {
    register,
    handleSubmit,
    reset,
    formState: { errors },
  } = useForm<SpenderForm>({
    resolver: zodResolver(spenderSchema),
  })

  const onSubmit = (formData: SpenderForm) => {
    const data: SpenderRequest = {
      ...formData,
      email: formData.email || undefined,
    }

    if (editingSpender) {
      updateMutation.mutate({ id: editingSpender.id, data })
    } else {
      createMutation.mutate(data)
    }
  }

  const handleEdit = (spender: Spender) => {
    setEditingSpender(spender)
    reset({
      anrede: spender.anrede || '',
      vorname: spender.vorname,
      nachname: spender.nachname,
      email: spender.email || '',
      telefon: spender.telefon || '',
      strasse: spender.strasse || '',
      hausnummer: spender.hausnummer || '',
      plz: spender.plz || '',
      ort: spender.ort || '',
      land: spender.land || '',
      bemerkungen: spender.bemerkungen || '',
    })
    setShowForm(true)
  }

  const handleDelete = (id: number) => {
    if (confirm('Spender wirklich deaktivieren?')) {
      deleteMutation.mutate(id)
    }
  }

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-3xl font-bold">Spender</h1>
          <p className="text-muted-foreground">Verwalten Sie Ihre Spender</p>
        </div>
        <Button onClick={() => { setShowForm(true); setEditingSpender(null); reset(); }}>
          <Plus className="mr-2 h-4 w-4" />
          Neuer Spender
        </Button>
      </div>

      {/* Search */}
      <Card>
        <CardContent className="pt-6">
          <div className="relative">
            <Search className="absolute left-3 top-1/2 transform -translate-y-1/2 h-4 w-4 text-gray-400" />
            <Input
              placeholder="Suchen nach Name oder E-Mail..."
              value={search}
              onChange={(e) => setSearch(e.target.value)}
              className="pl-10"
            />
          </div>
        </CardContent>
      </Card>

      {/* Form Modal */}
      {showForm && (
        <Card>
          <CardHeader>
            <CardTitle>
              {editingSpender ? 'Spender bearbeiten' : 'Neuer Spender'}
            </CardTitle>
          </CardHeader>
          <CardContent>
            <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
              <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
                <div>
                  <label className="text-sm font-medium">Anrede</label>
                  <select {...register('anrede')} className="w-full mt-1 h-10 rounded-md border px-3">
                    <option value="">-</option>
                    <option value="HERR">Herr</option>
                    <option value="FRAU">Frau</option>
                    <option value="FIRMA">Firma</option>
                    <option value="FAMILIE">Familie</option>
                  </select>
                </div>
                <div>
                  <label className="text-sm font-medium">Vorname *</label>
                  <Input {...register('vorname')} className="mt-1" />
                  {errors.vorname && <p className="text-sm text-red-600">{errors.vorname.message}</p>}
                </div>
                <div>
                  <label className="text-sm font-medium">Nachname *</label>
                  <Input {...register('nachname')} className="mt-1" />
                  {errors.nachname && <p className="text-sm text-red-600">{errors.nachname.message}</p>}
                </div>
              </div>

              <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                <div>
                  <label className="text-sm font-medium">E-Mail</label>
                  <Input type="email" {...register('email')} className="mt-1" />
                  {errors.email && <p className="text-sm text-red-600">{errors.email.message}</p>}
                </div>
                <div>
                  <label className="text-sm font-medium">Telefon</label>
                  <Input {...register('telefon')} className="mt-1" />
                </div>
              </div>

              <div className="grid grid-cols-1 md:grid-cols-4 gap-4">
                <div className="md:col-span-2">
                  <label className="text-sm font-medium">Straße</label>
                  <Input {...register('strasse')} className="mt-1" />
                </div>
                <div>
                  <label className="text-sm font-medium">Hausnummer</label>
                  <Input {...register('hausnummer')} className="mt-1" />
                </div>
                <div>
                  <label className="text-sm font-medium">Land</label>
                  <Input {...register('land')} placeholder="DE" className="mt-1" />
                </div>
              </div>

              <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                <div>
                  <label className="text-sm font-medium">PLZ</label>
                  <Input {...register('plz')} className="mt-1" />
                </div>
                <div>
                  <label className="text-sm font-medium">Ort</label>
                  <Input {...register('ort')} className="mt-1" />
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
                <Button type="submit" disabled={createMutation.isPending || updateMutation.isPending}>
                  {editingSpender ? 'Speichern' : 'Anlegen'}
                </Button>
                <Button type="button" variant="outline" onClick={() => { setShowForm(false); setEditingSpender(null); }}>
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
                    <th className="px-4 py-3 text-left text-sm font-medium">Name</th>
                    <th className="px-4 py-3 text-left text-sm font-medium">E-Mail</th>
                    <th className="px-4 py-3 text-left text-sm font-medium">Ort</th>
                    <th className="px-4 py-3 text-right text-sm font-medium">Spenden</th>
                    <th className="px-4 py-3 text-right text-sm font-medium">Gesamt</th>
                    <th className="px-4 py-3 text-left text-sm font-medium">Erstellt</th>
                    <th className="px-4 py-3 text-right text-sm font-medium">Aktionen</th>
                  </tr>
                </thead>
                <tbody className="divide-y">
                  {data?.content.map((spender) => (
                    <tr key={spender.id} className="hover:bg-gray-50">
                      <td className="px-4 py-3">
                        <span className="font-medium">{spender.vorname} {spender.nachname}</span>
                        {!spender.aktiv && (
                          <span className="ml-2 text-xs text-red-500">(inaktiv)</span>
                        )}
                      </td>
                      <td className="px-4 py-3 text-sm text-gray-600">{spender.email || '-'}</td>
                      <td className="px-4 py-3 text-sm text-gray-600">{spender.ort || '-'}</td>
                      <td className="px-4 py-3 text-sm text-right">{spender.anzahlSpenden}</td>
                      <td className="px-4 py-3 text-sm text-right font-medium">
                        {formatCurrency(spender.gesamtspendensumme)}
                      </td>
                      <td className="px-4 py-3 text-sm text-gray-600">
                        {formatDate(spender.erstelltAm)}
                      </td>
                      <td className="px-4 py-3 text-right">
                        <div className="flex justify-end gap-2">
                          <Button size="icon" variant="ghost" onClick={() => handleEdit(spender)}>
                            <Edit className="h-4 w-4" />
                          </Button>
                          <Button size="icon" variant="ghost" onClick={() => handleDelete(spender.id)}>
                            <Trash2 className="h-4 w-4 text-red-500" />
                          </Button>
                        </div>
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
                <Button
                  variant="outline"
                  size="sm"
                  disabled={data.first}
                  onClick={() => setPage(p => p - 1)}
                >
                  Zurück
                </Button>
                <Button
                  variant="outline"
                  size="sm"
                  disabled={data.last}
                  onClick={() => setPage(p => p + 1)}
                >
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
