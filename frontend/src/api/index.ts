import api from './client';
import type {
  Spender, SpenderRequest, Spende, SpendeRequest,
  Kind, KindRequest, ExcelImportResult, Patenschaft, PatenschaftRequest,
  Projekt, ProjektRequest, Konto, KontoRequest,
  Buchung, BuchungRequest, Bilanz, Guv, Page
} from '@/types';

// Spender API
export const spenderApi = {
  getAll: async (page = 0, size = 20, suche?: string): Promise<Page<Spender>> => {
    const params = new URLSearchParams({ page: String(page), size: String(size) });
    if (suche) params.append('suche', suche);
    const response = await api.get<Page<Spender>>(`/spender?${params}`);
    return response.data;
  },

  getById: async (id: number): Promise<Spender> => {
    const response = await api.get<Spender>(`/spender/${id}`);
    return response.data;
  },

  create: async (data: SpenderRequest): Promise<Spender> => {
    const response = await api.post<Spender>('/spender', data);
    return response.data;
  },

  update: async (id: number, data: SpenderRequest): Promise<Spender> => {
    const response = await api.put<Spender>(`/spender/${id}`, data);
    return response.data;
  },

  delete: async (id: number): Promise<void> => {
    await api.delete(`/spender/${id}`);
  },
};

// Spende API
export const spendeApi = {
  getAll: async (page = 0, size = 20, spenderId?: number): Promise<Page<Spende>> => {
    const params = new URLSearchParams({ page: String(page), size: String(size) });
    if (spenderId) params.append('spenderId', String(spenderId));
    const response = await api.get<Page<Spende>>(`/spenden?${params}`);
    return response.data;
  },

  getById: async (id: number): Promise<Spende> => {
    const response = await api.get<Spende>(`/spenden/${id}`);
    return response.data;
  },

  create: async (data: SpendeRequest): Promise<Spende> => {
    const response = await api.post<Spende>('/spenden', data);
    return response.data;
  },

  update: async (id: number, data: SpendeRequest): Promise<Spende> => {
    const response = await api.put<Spende>(`/spenden/${id}`, data);
    return response.data;
  },

  delete: async (id: number): Promise<void> => {
    await api.delete(`/spenden/${id}`);
  },

  getJahresstatistik: async (jahr: number): Promise<{ jahr: number; summe: number; anzahl: number }> => {
    const response = await api.get(`/spenden/statistik/jahr/${jahr}`);
    return response.data;
  },
};

// Kind API
export const kindApi = {
  getAll: async (page = 0, size = 20, suche?: string, status?: string): Promise<Page<Kind>> => {
    const params = new URLSearchParams({ page: String(page), size: String(size) });
    if (suche) params.append('suche', suche);
    if (status) params.append('status', status);
    const response = await api.get<Page<Kind>>(`/kinder?${params}`);
    return response.data;
  },

  getById: async (id: number): Promise<Kind> => {
    const response = await api.get<Kind>(`/kinder/${id}`);
    return response.data;
  },

  create: async (data: KindRequest): Promise<Kind> => {
    const response = await api.post<Kind>('/kinder', data);
    return response.data;
  },

  update: async (id: number, data: KindRequest): Promise<Kind> => {
    const response = await api.put<Kind>(`/kinder/${id}`, data);
    return response.data;
  },

  delete: async (id: number): Promise<void> => {
    await api.delete(`/kinder/${id}`);
  },

  getOhnePatenschaft: async (): Promise<Kind[]> => {
    const response = await api.get<Kind[]>('/kinder/ohne-patenschaft');
    return response.data;
  },

  getStatistik: async (): Promise<{ anzahlAktiv: number; anzahlAbgeschlossen: number; anzahlAusgeschieden: number }> => {
    const response = await api.get('/kinder/statistik');
    return response.data;
  },

  importExcel: async (file: File): Promise<ExcelImportResult> => {
    const formData = new FormData();
    formData.append('file', file);
    const response = await api.post<ExcelImportResult>('/kinder/import', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    });
    return response.data;
  },
};

// Patenschaft API
export const patenschaftApi = {
  getAll: async (page = 0, size = 20, status?: string): Promise<Page<Patenschaft>> => {
    const params = new URLSearchParams({ page: String(page), size: String(size) });
    if (status) params.append('status', status);
    const response = await api.get<Page<Patenschaft>>(`/patenschaften?${params}`);
    return response.data;
  },

  getById: async (id: number): Promise<Patenschaft> => {
    const response = await api.get<Patenschaft>(`/patenschaften/${id}`);
    return response.data;
  },

  create: async (data: PatenschaftRequest): Promise<Patenschaft> => {
    const response = await api.post<Patenschaft>('/patenschaften', data);
    return response.data;
  },

  update: async (id: number, data: PatenschaftRequest): Promise<Patenschaft> => {
    const response = await api.put<Patenschaft>(`/patenschaften/${id}`, data);
    return response.data;
  },

  beenden: async (id: number): Promise<void> => {
    await api.post(`/patenschaften/${id}/beenden`);
  },

  getStatistik: async (): Promise<{ anzahlAktiv: number; anzahlPausiert: number; anzahlBeendet: number; summeMonatlich: number }> => {
    const response = await api.get('/patenschaften/statistik');
    return response.data;
  },
};

// Projekt API
export const projektApi = {
  getAll: async (page = 0, size = 20, status?: string): Promise<Page<Projekt>> => {
    const params = new URLSearchParams({ page: String(page), size: String(size) });
    if (status) params.append('status', status);
    const response = await api.get<Page<Projekt>>(`/projekte?${params}`);
    return response.data;
  },

  getById: async (id: number): Promise<Projekt> => {
    const response = await api.get<Projekt>(`/projekte/${id}`);
    return response.data;
  },

  getAktive: async (): Promise<Projekt[]> => {
    const response = await api.get<Projekt[]>('/projekte/aktiv');
    return response.data;
  },

  create: async (data: ProjektRequest): Promise<Projekt> => {
    const response = await api.post<Projekt>('/projekte', data);
    return response.data;
  },

  update: async (id: number, data: ProjektRequest): Promise<Projekt> => {
    const response = await api.put<Projekt>(`/projekte/${id}`, data);
    return response.data;
  },

  delete: async (id: number): Promise<void> => {
    await api.delete(`/projekte/${id}`);
  },
};

// Konto API
export const kontoApi = {
  getAll: async (): Promise<Konto[]> => {
    const response = await api.get<Konto[]>('/buchhaltung/konten');
    return response.data;
  },

  getBebuchbar: async (): Promise<Konto[]> => {
    const response = await api.get<Konto[]>('/buchhaltung/konten/bebuchbar');
    return response.data;
  },

  getById: async (id: number): Promise<Konto> => {
    const response = await api.get<Konto>(`/buchhaltung/konten/${id}`);
    return response.data;
  },

  create: async (data: KontoRequest): Promise<Konto> => {
    const response = await api.post<Konto>('/buchhaltung/konten', data);
    return response.data;
  },

  update: async (id: number, data: KontoRequest): Promise<Konto> => {
    const response = await api.put<Konto>(`/buchhaltung/konten/${id}`, data);
    return response.data;
  },
};

// Buchung API
export const buchungApi = {
  getAll: async (page = 0, size = 20): Promise<Page<Buchung>> => {
    const params = new URLSearchParams({ page: String(page), size: String(size) });
    const response = await api.get<Page<Buchung>>(`/buchhaltung/buchungen?${params}`);
    return response.data;
  },

  getById: async (id: number): Promise<Buchung> => {
    const response = await api.get<Buchung>(`/buchhaltung/buchungen/${id}`);
    return response.data;
  },

  create: async (data: BuchungRequest): Promise<Buchung> => {
    const response = await api.post<Buchung>('/buchhaltung/buchungen', data);
    return response.data;
  },

  buchen: async (id: number): Promise<Buchung> => {
    const response = await api.post<Buchung>(`/buchhaltung/buchungen/${id}/buchen`);
    return response.data;
  },

  stornieren: async (id: number): Promise<Buchung> => {
    const response = await api.post<Buchung>(`/buchhaltung/buchungen/${id}/stornieren`);
    return response.data;
  },
};

// Bericht API
export const berichtApi = {
  getBilanz: async (stichtag: string): Promise<Bilanz> => {
    const response = await api.get<Bilanz>(`/berichte/bilanz?stichtag=${stichtag}`);
    return response.data;
  },

  getGuv: async (von: string, bis: string): Promise<Guv> => {
    const response = await api.get<Guv>(`/berichte/guv?von=${von}&bis=${bis}`);
    return response.data;
  },
};
