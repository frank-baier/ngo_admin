import { useState, useRef } from 'react'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { z } from 'zod'
import { Plus, Search, Edit, Heart, User, Upload, X } from 'lucide-react'
import { kindApi } from '@/api'
import { Button, Input, Card, CardHeader, CardTitle, CardContent } from '@/components/common'
import { formatDate } from '@/utils'
import type { Kind, KindRequest, ExcelImportResult } from '@/types'

const kindSchema = z.object({
  vorname: z.string().min(1, 'Vorname ist erforderlich'),
  nachname: z.string().min(1, 'Nachname ist erforderlich'),
  geburtsdatum: z.string().optional(),
  geschlecht: z.string().optional(),
  dorf: z.string().optional(),
  schule: z.string().optional(),
  klasse: z.string().optional(),
  beschreibung: z.string().optional(),
  gesundheitszustand: z.string().optional(),
})

type KindForm = z.infer<typeof kindSchema>

export function KinderList() {
  const [page, setPage] = useState(0)
  const [search, setSearch] = useState('')
  const [statusFilter, setStatusFilter] = useState<string>('')
  const [showForm, setShowForm] = useState(false)
  const [editingKind, setEditingKind] = useState<Kind | null>(null)
  const [importResult, setImportResult] = useState<ExcelImportResult | null>(null)
  const fileInputRef = useRef<HTMLInputElement>(null)
  const queryClient = useQueryClient()

  const { data, isLoading } = useQuery({
    queryKey: ['kinder', page, search, statusFilter],
    queryFn: () => kindApi.getAll(page, 20, search || undefined, statusFilter || undefined),
  })

  const createMutation = useMutation({
    mutationFn: kindApi.create,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['kinder'] })
      setShowForm(false)
      reset()
    },
  })

  const updateMutation = useMutation({
    mutationFn: ({ id, data }: { id: number; data: KindRequest }) =>
      kindApi.update(id, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['kinder'] })
      setShowForm(false)
      setEditingKind(null)
      reset()
    },
  })

  const importMutation = useMutation({
    mutationFn: kindApi.importExcel,
    onSuccess: (result) => {
      queryClient.invalidateQueries({ queryKey: ['kinder'] })
      setImportResult(result)
    },
  })

  const {
    register,
    handleSubmit,
    reset,
    formState: { errors },
  } = useForm<KindForm>({
    resolver: zodResolver(kindSchema),
  })

  const onSubmit = (formData: KindForm) => {
    const data: KindRequest = {
      ...formData,
    }

    if (editingKind) {
      updateMutation.mutate({ id: editingKind.id, data })
    } else {
      createMutation.mutate(data)
    }
  }

  const handleEdit = (kind: Kind) => {
    setEditingKind(kind)
    reset({
      vorname: kind.vorname,
      nachname: kind.nachname,
      geburtsdatum: kind.geburtsdatum || '',
      geschlecht: kind.geschlecht || '',
      dorf: kind.dorf || '',
      schule: kind.schule || '',
      klasse: kind.klasse || '',
      beschreibung: kind.beschreibung || '',
      gesundheitszustand: kind.gesundheitszustand || '',
    })
    setShowForm(true)
  }

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-3xl font-bold">Kinder</h1>
          <p className="text-muted-foreground">Verwalten Sie die betreuten Kinder</p>
        </div>
        <div className="flex gap-2">
          <input
            ref={fileInputRef}
            type="file"
            accept=".xlsx,.xls"
            className="hidden"
            onChange={(e) => {
              const file = e.target.files?.[0]
              if (file) {
                setImportResult(null)
                importMutation.mutate(file)
              }
              e.target.value = ''
            }}
          />
          <Button
            variant="outline"
            onClick={() => fileInputRef.current?.click()}
            disabled={importMutation.isPending}
          >
            <Upload className="mr-2 h-4 w-4" />
            {importMutation.isPending ? 'Importiere...' : 'Excel importieren'}
          </Button>
          <Button onClick={() => { setShowForm(true); setEditingKind(null); reset(); }}>
            <Plus className="mr-2 h-4 w-4" />
            Neues Kind
          </Button>
        </div>
      </div>

      {/* Search & Filter */}
      <Card>
        <CardContent className="pt-6">
          <div className="flex gap-4">
            <div className="relative flex-1">
              <Search className="absolute left-3 top-1/2 transform -translate-y-1/2 h-4 w-4 text-gray-400" />
              <Input
                placeholder="Suchen nach Name oder Dorf..."
                value={search}
                onChange={(e) => setSearch(e.target.value)}
                className="pl-10"
              />
            </div>
            <select
              value={statusFilter}
              onChange={(e) => setStatusFilter(e.target.value)}
              className="h-10 rounded-md border px-3"
            >
              <option value="">Alle Status</option>
              <option value="AKTIV">Aktiv</option>
              <option value="ABGESCHLOSSEN">Abgeschlossen</option>
              <option value="AUSGESCHIEDEN">Ausgeschieden</option>
            </select>
          </div>
        </CardContent>
      </Card>

      {/* Import result */}
      {importResult && (
        <div className={`rounded-md border p-4 ${importResult.fehler > 0 ? 'bg-yellow-50 border-yellow-300' : 'bg-green-50 border-green-300'}`}>
          <div className="flex items-start justify-between">
            <div className="space-y-1">
              <p className="font-medium">
                Import abgeschlossen: {importResult.importiert} Kind{importResult.importiert !== 1 ? 'er' : ''} importiert
                {importResult.fehler > 0 && `, ${importResult.fehler} Fehler`}
              </p>
              {importResult.fehlermeldungen.length > 0 && (
                <ul className="text-sm text-yellow-800 list-disc list-inside space-y-0.5">
                  {importResult.fehlermeldungen.map((msg, i) => (
                    <li key={i}>{msg}</li>
                  ))}
                </ul>
              )}
            </div>
            <button onClick={() => setImportResult(null)} className="text-gray-500 hover:text-gray-700">
              <X className="h-4 w-4" />
            </button>
          </div>
        </div>
      )}

      {/* Form */}
      {showForm && (
        <Card>
          <CardHeader>
            <CardTitle>
              {editingKind ? 'Kind bearbeiten' : 'Neues Kind anlegen'}
            </CardTitle>
          </CardHeader>
          <CardContent>
            <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
              <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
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
                <div>
                  <label className="text-sm font-medium">Geschlecht</label>
                  <select {...register('geschlecht')} className="w-full mt-1 h-10 rounded-md border px-3">
                    <option value="">-</option>
                    <option value="MAENNLICH">Männlich</option>
                    <option value="WEIBLICH">Weiblich</option>
                  </select>
                </div>
              </div>

              <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
                <div>
                  <label className="text-sm font-medium">Geburtsdatum</label>
                  <Input type="date" {...register('geburtsdatum')} className="mt-1" />
                </div>
                <div>
                  <label className="text-sm font-medium">Dorf</label>
                  <Input {...register('dorf')} className="mt-1" />
                </div>
                <div>
                  <label className="text-sm font-medium">Schule</label>
                  <Input {...register('schule')} className="mt-1" />
                </div>
              </div>

              <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                <div>
                  <label className="text-sm font-medium">Klasse</label>
                  <Input {...register('klasse')} className="mt-1" />
                </div>
                <div>
                  <label className="text-sm font-medium">Gesundheitszustand</label>
                  <Input {...register('gesundheitszustand')} className="mt-1" />
                </div>
              </div>

              <div>
                <label className="text-sm font-medium">Beschreibung</label>
                <textarea
                  {...register('beschreibung')}
                  className="w-full mt-1 rounded-md border px-3 py-2 min-h-[80px]"
                />
              </div>

              <div className="flex gap-2">
                <Button type="submit" disabled={createMutation.isPending || updateMutation.isPending}>
                  {editingKind ? 'Speichern' : 'Anlegen'}
                </Button>
                <Button type="button" variant="outline" onClick={() => { setShowForm(false); setEditingKind(null); }}>
                  Abbrechen
                </Button>
              </div>
            </form>
          </CardContent>
        </Card>
      )}

      {/* Cards Grid */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
        {isLoading ? (
          <div className="col-span-full text-center py-8">Laden...</div>
        ) : (
          data?.content.map((kind) => (
            <Card key={kind.id} className="overflow-hidden">
              <div className="h-32 bg-gradient-to-r from-green-400 to-green-600 flex items-center justify-center">
                <User className="h-16 w-16 text-white/80" />
              </div>
              <CardContent className="pt-4">
                <div className="flex items-start justify-between">
                  <div>
                    <h3 className="font-semibold text-lg">{kind.vorname} {kind.nachname}</h3>
                    <p className="text-sm text-gray-500">
                      {kind.alter ? `${kind.alter} Jahre` : 'Alter unbekannt'}
                      {kind.geschlecht && ` · ${kind.geschlecht === 'MAENNLICH' ? 'M' : 'W'}`}
                    </p>
                  </div>
                  <span className={`px-2 py-1 rounded-full text-xs ${
                    kind.status === 'AKTIV' ? 'bg-green-100 text-green-700' :
                    kind.status === 'ABGESCHLOSSEN' ? 'bg-blue-100 text-blue-700' :
                    'bg-gray-100 text-gray-700'
                  }`}>
                    {kind.status}
                  </span>
                </div>

                <div className="mt-4 space-y-2 text-sm">
                  {kind.dorf && (
                    <p className="text-gray-600">Dorf: {kind.dorf}</p>
                  )}
                  {kind.schule && (
                    <p className="text-gray-600">Schule: {kind.schule} {kind.klasse && `(${kind.klasse})`}</p>
                  )}
                </div>

                <div className="mt-4 pt-4 border-t flex items-center justify-between">
                  {kind.hatPatenschaft ? (
                    <div className="flex items-center gap-2 text-green-600">
                      <Heart className="h-4 w-4 fill-current" />
                      <span className="text-sm">Pate: {kind.patenName}</span>
                    </div>
                  ) : (
                    <span className="text-sm text-gray-400">Keine Patenschaft</span>
                  )}
                  <Button size="sm" variant="ghost" onClick={() => handleEdit(kind)}>
                    <Edit className="h-4 w-4" />
                  </Button>
                </div>
              </CardContent>
            </Card>
          ))
        )}
      </div>

      {/* Pagination */}
      {data && data.totalPages > 1 && (
        <div className="flex items-center justify-center gap-2">
          <Button variant="outline" disabled={data.first} onClick={() => setPage(p => p - 1)}>
            Zurück
          </Button>
          <span className="text-sm text-gray-600">
            Seite {data.number + 1} von {data.totalPages}
          </span>
          <Button variant="outline" disabled={data.last} onClick={() => setPage(p => p + 1)}>
            Weiter
          </Button>
        </div>
      )}
    </div>
  )
}
